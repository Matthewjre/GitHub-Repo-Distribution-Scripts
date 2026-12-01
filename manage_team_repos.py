#!/usr/bin/env python3
"""Create, update, or delete one private GitHub repository per team.

Usage:
    python3 manage_team_repos.py STARTER_DIR TEAMS.csv ORGANIZATION
    python3 manage_team_repos.py STARTER_DIR TEAMS.csv ORGANIZATION --delete
    python3 manage_team_repos.py STARTER_DIR TEAMS.csv ORGANIZATION --default-branch develop
    python3 manage_team_repos.py STARTER_DIR TEAMS.csv ORGANIZATION --modify
    python3 manage_team_repos.py STARTER_DIR TEAMS.csv ORGANIZATION --modify --target-branch project-1

CSV format:
    Team,Username 1,Username 2,Username 3,Username 4
    TeamInstructors,Matthewjre,kseg8,juliaHolzbach,

Each repository is named STARTER_DIR-TEAM. Underscores in the starter directory
name become hyphens, matching Fall26_Connect4 -> Fall26-Connect4-TeamInstructors.
Blank username cells are skipped. Each listed user gets write access and must
already be an active organization member, as in the original script.

Requires Git and an authenticated GitHub CLI (gh), with permission to create,
push to, manage collaborators on, and delete the organization's repositories.
Only committed contents of local branches are copied; origin is not consulted.
Create mode skips existing repositories. --delete requires typing DELETE to confirm.
The default branch is main, or the first local branch if main does not exist.

--modify uses committed changes reachable from the starter's current HEAD.
It lists non-merge commits missing from at least one team's target branch.
Select numbers (1,3-5), all, or Enter to cancel, then confirm the selection.
Selected commits are cherry-picked oldest first, then pushed once per team.
Already-present commits or equivalent patches are skipped. Select prerequisite
commits too if a fix depends on them. Merge commits are not offered.

Updates use a temporary clone; the starter's branches and working files are not
changed. A conflict cancels that team's entire batch before anything is pushed.
Pushes never use force: protected branches or concurrent pushes can reject an
update and are reported as failures. Fix the cause and rerun to retry failures.
--target-branch defaults to main and updates ONLY that branch; use project-1 to
update that working branch directly. Missing repositories/branches are reported,
not created. --default-branch applies only to create mode.
"""

import argparse
import csv
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

# ---------------------------------------------------------------------------
# Helper functions
# ---------------------------------------------------------------------------

def run(*command):
    """Run a command quietly and return whether it succeeded."""
    return subprocess.run(
        command, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
    ).returncode == 0


def output(*command):
    """Return trimmed stdout on success, or None on failure."""
    result = subprocess.run(
        command, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True
    )
    return result.stdout.strip() if result.returncode == 0 else None


def git(directory, *arguments):
    """Run Git with error details available to the caller."""
    result = subprocess.run(
        ("git", "-C", str(directory), *arguments), check=True,
        stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True,
    )
    return result.stdout.strip()


def select_commits(commits):
    """Select numbered commits, keeping their original oldest-first order."""
    while True:
        answer = input("Commit numbers (e.g. 1,3-5), all, or Enter to cancel: ").strip()
        if not answer:
            return []
        if answer.lower() == "all":
            return commits
        try:
            indices = set()
            for item in re.split(r"[,\s]+", answer):
                ends = item.split("-")
                if len(ends) == 1:
                    first = last = int(ends[0])
                else:
                    first, last = map(int, ends)
                if not 1 <= first <= last <= len(commits):
                    raise ValueError
                indices.update(range(first - 1, last))
            return [commit for i, commit in enumerate(commits) if i in indices]
        except ValueError:
            print(f"Enter numbers or ranges between 1 and {len(commits)}.")


def modify_repositories(starter, repos, target_branch):
    """Discover missing fixes, select them once, and update each existing repo."""
    if not (starter / ".git").exists():
        sys.exit("STARTER_DIR must be a Git repository containing .git.")
    if not run("git", "check-ref-format", f"refs/heads/{target_branch}"):
        sys.exit(f"Invalid target branch: {target_branch!r}")
    source_head = output("git", "-C", str(starter), "rev-parse", "--verify", "HEAD")
    if not source_head:
        sys.exit("The starter must have at least one commit.")
    identity = {
        key: output("git", "-C", str(starter), "config", "--get", key)
        for key in ("user.name", "user.email")
    }
    if not all(identity.values()):
        sys.exit("Configure Git user.name and user.email in the starter before updating.")
    if not run("gh", "auth", "setup-git"):
        sys.exit("Could not configure Git to use the GitHub CLI login.")

    failed = []
    ready = []
    candidates = set()
    print(f"Source: local HEAD {source_head[:12]} (uncommitted edits are ignored)")
    print(f"Target branch: {target_branch}; other branches will not be updated.")

    with tempfile.TemporaryDirectory(prefix="team-repo-updates-") as temporary:
        work = Path(temporary) / "repo"
        try:
            git(starter, "clone", "--quiet", "--no-checkout", "--no-hardlinks",
                str(starter), str(work))
            for key, value in identity.items():
                git(work, "config", key, value)
            # Preserve the exact HEAD chosen even if the local branch moves later.
            git(work, "fetch", "--quiet", "--no-tags", str(starter), source_head)
            history = git(work, "log", "--reverse", "--topo-order", "--no-merges",
                          "--format=%H%x09%s", source_head)
        except subprocess.CalledProcessError as error:
            sys.exit(f"Could not prepare local commits: {error.stderr.strip()}")

        # Compare every team, so a successful update to one team cannot hide a
        # still-needed update to another when this script is rerun.
        for index, (team, _, repo) in enumerate(repos):
            ref = f"refs/remotes/teams/{index}"
            print(f"Checking {repo}:{target_branch} ...")
            try:
                git(work, "fetch", "--quiet", "--no-tags",
                    f"https://github.com/{repo}.git",
                    f"refs/heads/{target_branch}:{ref}")
                git(work, "merge-base", ref, source_head)
                # git cherry recognizes earlier cherry-picks by patch equivalence.
                # https://git-scm.com/docs/git-cherry
                missing = {
                    line.split()[1]
                    for line in git(work, "cherry", ref, source_head).splitlines()
                    if line.startswith("+ ")
                }
            except subprocess.CalledProcessError as error:
                detail = error.stderr.strip() or "No shared Git history with the starter."
                print(f"  Cannot compare this repository: {detail}")
                failed.append(team)
                continue
            ready.append((team, repo, ref, missing))
            candidates.update(missing)

        commits = [line.split("\t", 1) for line in history.splitlines()
                   if line.split("\t", 1)[0] in candidates]
        if not commits:
            print("No new non-merge commits found for the repositories compared.")
            return failed

        print("\nNew local commits (oldest first; merge commits excluded):")
        for number, (sha, subject) in enumerate(commits, 1):
            count = sum(sha in missing for _, _, _, missing in ready)
            print(f"  {number}. {sha[:12]} {subject} [needed by {count} team(s)]")
        print("Select prerequisite commits too if one fix depends on another.")
        selected = select_commits(commits)
        if not selected:
            print("Update cancelled.")
            return failed

        print("\nSelected commits:")
        for sha, subject in selected:
            print(f"  {sha[:12]} {subject}")
        affected = sum(any(sha in missing for sha, _ in selected)
                       for _, _, _, missing in ready)
        answer = input(f"Apply to '{target_branch}' in {affected} team repo(s)? [y/N]: ")
        if answer.strip().lower() not in ("y", "yes"):
            print("Update cancelled.")
            return failed

        for team, repo, ref, missing in ready:
            pending = [sha for sha, _ in selected if sha in missing]
            if not pending:
                print(f"{repo}: selected commits already present; skipped")
                continue
            try:
                git(work, "checkout", "--quiet", "--detach", ref)
                for sha in pending:
                    try:
                        git(work, "cherry-pick", "-x", sha)
                    except subprocess.CalledProcessError:
                        # A fix may already be included in a larger/squashed change.
                        # Skip only an empty pick, never unresolved conflicts.
                        empty = (
                            output("git", "-C", str(work), "rev-parse", "--verify",
                                   "CHERRY_PICK_HEAD") == sha
                            and not git(work, "ls-files", "--unmerged")
                            and run("git", "-C", str(work), "diff", "--quiet")
                            and run("git", "-C", str(work), "diff", "--cached", "--quiet")
                        )
                        if not empty:
                            raise
                        git(work, "cherry-pick", "--skip")
                        print(f"{repo}: {sha[:12]} makes no change; skipped")
            except subprocess.CalledProcessError as error:
                run("git", "-C", str(work), "cherry-pick", "--abort")
                # Discard this team's partial batch only in the temporary clone.
                run("git", "-C", str(work), "reset", "--hard", ref)
                print(f"{repo}: update failed; nothing pushed for this team.\n"
                      f"{(error.stdout + error.stderr).strip()}")
                failed.append(team)
                continue

            if git(work, "rev-parse", "HEAD") == git(work, "rev-parse", ref):
                print(f"{repo}: selected changes already present; skipped")
                continue
            try:
                # One ordinary push per team: concurrent changes or branch rules
                # can reject it, but student commits are never force-overwritten.
                git(work, "push", f"https://github.com/{repo}.git",
                    f"HEAD:refs/heads/{target_branch}")
                print(f"{repo}: updated {target_branch} successfully")
            except subprocess.CalledProcessError as error:
                print(f"{repo}: push failed; resolve the cause and rerun.\n"
                      f"{error.stderr.strip()}")
                failed.append(team)
    return failed


# ---------------------------------------------------------------------------
# Argument parsing
# ---------------------------------------------------------------------------

parser = argparse.ArgumentParser(
    description="Create, update, or delete one private repository per team."
)
parser.add_argument("starter_dir", type=Path)
parser.add_argument("csv_file", type=Path)
parser.add_argument("organization")
mode = parser.add_mutually_exclusive_group()
mode.add_argument("--delete", action="store_true", help="delete instead of create")
mode.add_argument(
    "--modify", action="store_true",
    help="select local HEAD commits to apply to existing team repositories",
)
parser.add_argument(
    "--target-branch", default=None,
    help="branch to update with --modify (default: main); other branches are untouched",
)
parser.add_argument(
    "--default-branch",
    default=None,
    help="branch to set as the default branch (default: main)",
)
args = parser.parse_args()
if args.target_branch is not None and not args.modify:
    parser.error("--target-branch requires --modify")
if args.modify and args.default_branch is not None:
    parser.error("Use --target-branch with --modify; --default-branch is for creation.")

starter = args.starter_dir.resolve()
csv_file = args.csv_file.resolve()
repo_base = starter.name.replace("_", "-")

# ---------------------------------------------------------------------------
# Pre-flight validation
# ---------------------------------------------------------------------------

# Verify that the starter directory and CSV file exist on disk.
if not starter.is_dir():
    sys.exit(f"Starter directory not found: {starter}")
if not csv_file.is_file():
    sys.exit(f"CSV file not found: {csv_file}")

# GitHub repository names allow only letters, digits, ., -, and _.
# See: https://docs.github.com/en/repositories/creating-and-managing-repositories/about-repositories#naming-conventions
if not re.fullmatch(r"[A-Za-z0-9_.-]+", repo_base):
    sys.exit("The starter directory name may contain only letters, numbers, _, -, and .")

# Ensure both ``gh`` (GitHub CLI) and ``git`` are available on PATH.
# GitHub CLI docs: https://gh.io/docs
for program in ("gh", "git"):
    if not shutil.which(program):
        sys.exit(f"{program} is not installed or is not on PATH.")

# Confirm the user is authenticated with GitHub CLI.
# See: https://gh.io/docs/gh-auth
if not run("gh", "auth", "status"):
    sys.exit("GitHub CLI is not logged in. Run: gh auth login")

# ---------------------------------------------------------------------------
# Parse the team CSV
# ---------------------------------------------------------------------------

teams = []
seen_teams = set()
username_columns = ["Username 1", "Username 2", "Username 3", "Username 4"]
with csv_file.open(newline="", encoding="utf-8-sig") as file:
    reader = csv.DictReader(file)
    if (not reader.fieldnames or len(reader.fieldnames) != 5
            or set(reader.fieldnames) != {"Team", *username_columns}):
        sys.exit("CSV headers must be: Team,Username 1,Username 2,Username 3,Username 4")

    for row in reader:
        team = (row["Team"] or "").strip()
        if not re.fullmatch(r"[A-Za-z0-9_.-]+", team):
            sys.exit(f"Invalid team name: {team!r}")
        if team.lower() in seen_teams:
            sys.exit(f"Duplicate team name in CSV: {team}")
        seen_teams.add(team.lower())

        usernames = []
        seen = set()
        for column in username_columns:
            username = (row[column] or "").strip().lstrip("@")
            if username and username.lower() not in seen:
                usernames.append(username)
                seen.add(username.lower())
        if not usernames:
            sys.exit(f"No usernames found for team {team}.")
        teams.append((team, usernames))

if not teams:
    sys.exit("No teams found in the CSV.")

repos = [(team, usernames, f"{args.organization}/{repo_base}-{team}")
         for team, usernames in teams]
failed = []

# ---------------------------------------------------------------------------
# Delete mode
# ---------------------------------------------------------------------------

if args.delete:
    # Warn the user and require explicit confirmation before deleting repos.
    print(f"This will permanently delete up to {len(repos)} repositories:")
    for _, _, repo in repos:
        print(f"  {repo}")
    if input('Type DELETE to continue: ').strip() != "DELETE":
        sys.exit("Deletion cancelled.")

    # Attempt to delete each repository.
    # ``gh repo delete`` docs: https://gh.io/docs/gh-repo#gh-repo-delete
    for team, usernames, repo in repos:
        if not run("gh", "repo", "view", repo, "--json", "name"):
            print(f"Repo for {team} does not exist; skipped")
        elif run("gh", "repo", "delete", repo, "--yes"):
            print(f"Repo for {team} deleted successfully")
        else:
            print(f"Repo for {team} failed during deletion")
            failed.append(team)

# ---------------------------------------------------------------------------
# Modify mode
# ---------------------------------------------------------------------------

elif args.modify:
    failed.extend(modify_repositories(starter, repos, args.target_branch or "main"))

# ---------------------------------------------------------------------------
# Create mode
# ---------------------------------------------------------------------------

else:
    # The starter directory must be a Git repository so we can push its
    # branches to each new remote.
    if not (starter / ".git").is_dir():
        sys.exit("STARTER_DIR must be a Git repository containing .git.")

    # Discover all local branches in the starter repository so they can be
    # pushed to each team's remote.
    branch_output = output(
        "git", "-C", str(starter), "for-each-ref",
        "--format=%(refname:short)", "refs/heads",
    )
    branches = branch_output.splitlines() if branch_output else []
    if not branches:
        sys.exit("STARTER_DIR must contain at least one local branch.")

    # Determine which branch should be the default on the remote.  If the
    # requested branch is unavailable, use main as the documented fallback.
    if args.default_branch is None:
        default_branch = "main"
        print("No default branch specified; using 'main'.")
    elif args.default_branch in branches:
        default_branch = args.default_branch
    else:
        print(
            f"Requested default branch '{args.default_branch}' was not found; "
            "defaulting to 'main'."
        )
        default_branch = "main"

    # A starter repository without main cannot use the documented fallback.
    # Choose an existing branch so repository setup can still complete.
    if default_branch not in branches:
        default_branch = branches[0]
        print(
            f"Branch 'main' was not found; using '{default_branch}' instead."
        )

    # Configure Git to use the GitHub CLI for authentication so that
    # ``git push`` to the new remotes works without prompting for
    # credentials.
    # See: https://gh.io/docs/gh-auth#gh-auth-setup-git
    if not run("gh", "auth", "setup-git"):
        sys.exit("Could not configure Git to use the GitHub CLI login.")

    # Create and configure each team repository.
    for team, usernames, repo in repos:
        # Step 1: Verify every teammate is an active organization member.
        nonmembers = [
            username for username in usernames
            if not run("gh", "api", "--silent",
                       f"orgs/{args.organization}/members/{username}")
        ]
        if nonmembers:
            print(f"Repo for {team} failed: membership check failed for "
                  + ", ".join(nonmembers))
            failed.append(team)
            continue

        # Step 2: Skip if the repository already exists.
        if run("gh", "repo", "view", repo, "--json", "name"):
            print(f"Repo for {team} already exists; skipped")
            continue

        # Step 3: Create a new private repository in the organization.
        # ``gh repo create`` docs: https://gh.io/docs/gh-repo#gh-repo-create
        if not run("gh", "repo", "create", repo, "--private"):
            print(f"Repo for {team} failed during repository creation")
            failed.append(team)
            continue

        # Step 4: Push all local branches from the starter repo to the new
        # remote.  Refspecs of the form ``refs/heads/X:refs/heads/X`` ensure
        # each branch is pushed by its exact name.
        remote = f"https://github.com/{repo}.git"
        branch_refspecs = [
            f"refs/heads/{branch}:refs/heads/{branch}" for branch in branches
        ]
        pushed = run(
            "git", "-C", str(starter), "push", remote, *branch_refspecs,
        )

        # Step 5: Set the default branch on the remote repository.
        # ``gh repo edit`` docs: https://gh.io/docs/gh-repo#gh-repo-edit
        defaulted = pushed and run(
            "gh", "repo", "edit", repo, "--default-branch", default_branch
        )

        # Step 6: Add every teammate with push (write) access.
        # https://docs.github.com/en/rest/collaborators/collaborators#add-a-repository-collaborator
        permitted = defaulted
        if defaulted:
            for username in usernames:
                if not run(
                    "gh", "api", "--silent", "--method", "PUT",
                    f"repos/{repo}/collaborators/{username}", "-f", "permission=push",
                ):
                    print(f"Could not grant write access to {username} on {repo}")
                    permitted = False

        if permitted:
            print(f"Repo for {team} created successfully")
        else:
            print(f"Repo for {team} failed during branch/permission setup")
            failed.append(team)

# ---------------------------------------------------------------------------
# Final summary
# ---------------------------------------------------------------------------

action = "delete" if args.delete else "modify" if args.modify else "create"
print(f"Teams whose repos failed to {action}:",
      ", ".join(failed) if failed else "none")
if failed:
    sys.exit(1)
