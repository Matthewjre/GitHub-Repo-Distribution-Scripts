#!/usr/bin/env python3
"""Create, assign, or delete private student repositories.

Usage
-----
::

    python3 manage_student_repos.py make STARTER_DIR SECTION STUDENTS.csv ORGANIZATION
    python3 manage_student_repos.py assign STARTER_DIR SECTION STUDENTS.csv ORGANIZATION
    python3 manage_student_repos.py delete STARTER_DIR SECTION STUDENTS.csv ORGANIZATION

``STARTER_DIR`` is required for ``make`` and its directory name becomes the
repository prefix. For ``assign`` and ``delete``, only its directory name is
used, so the same path or just the prefix can be supplied.

``make`` and ``assign`` process at most five students concurrently. ``delete``
processes repositories one at a time. ``make`` creates and populates
repositories without granting student access. ``assign`` first checks that
every target repository exists and each student is an active organization
member, then grants write access. Organization base permissions or team access
can still give students access before ``assign``.
"""

import argparse
import csv
import re
import shutil
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

WORKER_LIMIT = 5


def run(*command):
    """Run a command with output suppressed and return whether it succeeded."""
    return subprocess.run(
        command, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
    ).returncode == 0


def run_with_error(*command):
    """Run a command and return its status plus any error text."""
    result = subprocess.run(
        command, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True
    )
    detail = (result.stderr or result.stdout).strip()
    return result.returncode == 0, detail


def output(*command):
    """Return trimmed stdout if a command succeeds, otherwise ``None``."""
    result = subprocess.run(
        command, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True
    )
    return result.stdout.strip() if result.returncode == 0 else None


def parse_args():
    """Parse the operation and its arguments."""
    parser = argparse.ArgumentParser(
        description="Create, assign, or delete private student repositories."
    )
    commands = parser.add_subparsers(dest="action", required=True)

    for action in ("make", "assign", "delete"):
        command = commands.add_parser(action)
        command.add_argument(
            "starter_dir",
            type=Path,
            help=(
                "starter Git repository for make; its directory name is the "
                "repo prefix for assign/delete"
            ),
        )
        command.add_argument("section")
        command.add_argument("csv_file", type=Path)
        command.add_argument("organization")

    commands.choices["make"].add_argument(
        "--default-branch",
        default=None,
        help="branch to use as the default (default: main)",
    )
    return parser.parse_args()


def read_usernames(csv_file, section):
    """Return unique usernames from the requested section of the roster."""
    usernames = []
    seen = set()
    with csv_file.open(newline="", encoding="utf-8-sig") as file:
        reader = csv.DictReader(file)
        required = {"name", "section", "username"}
        if not reader.fieldnames or not required.issubset(reader.fieldnames):
            sys.exit("CSV headers must include: name, section, username")

        for row in reader:
            username = (row.get("username") or "").strip().lstrip("@")
            row_section = row.get("section") or ""
            key = username.lower()
            if (
                username
                and f"-{section}-" in row_section
                and key not in seen
            ):
                usernames.append(username)
                seen.add(key)

    if not usernames:
        sys.exit(f"No students found for section {section}.")
    return usernames


def process_with_workers(repos, worker, worker_limit=WORKER_LIMIT):
    """Run one operation per student with a configurable worker cap."""
    results = {}
    with ThreadPoolExecutor(max_workers=worker_limit) as executor:
        futures = {
            executor.submit(worker, username, repo): username
            for username, repo in repos
        }
        for future in as_completed(futures):
            username = futures[future]
            try:
                succeeded, message = future.result()
            except Exception as error:
                # Keep one unexpected failure from stopping the other workers.
                succeeded = False
                message = f"Repo for {username} failed unexpectedly: {error}"
            print(message)
            results[username] = succeeded

    return [username for username, _ in repos if not results[username]]


def make_worker(starter, organization, branches, default_branch):
    """Create a worker that makes one repo without assigning student access."""
    def make_one(username, repo):
        if not run(
            "gh", "api", "--silent", f"orgs/{organization}/members/{username}"
        ):
            return (
                False,
                f"Repo for {username} failed: not an active organization member",
            )

        if run("gh", "repo", "view", repo, "--json", "name"):
            return True, f"Repo for {username} already exists; skipped"

        if not run("gh", "repo", "create", repo, "--private"):
            return False, f"Repo for {username} failed during repository creation"

        remote = f"https://github.com/{repo}.git"
        refspecs = [
            f"refs/heads/{branch}:refs/heads/{branch}" for branch in branches
        ]
        if not run("git", "-C", str(starter), "push", remote, *refspecs):
            return False, f"Repo for {username} failed during branch setup"

        if not run(
            "gh", "repo", "edit", repo, "--default-branch", default_branch
        ):
            return (
                False,
                f"Repo for {username} failed while setting its default branch",
            )

        return True, f"Repo for {username} created successfully"

    return make_one


def assign_preflight_worker(organization):
    """Create a worker that checks membership and repository readiness."""

    def check_one(username, repo):
        if not run(
            "gh", "api", "--silent", f"orgs/{organization}/members/{username}"
        ):
            return (
                False,
                f"Repo for {username} is not ready: "
                "not an active organization member",
            )
        default_branch = output(
            "gh",
            "repo",
            "view",
            repo,
            "--json",
            "defaultBranchRef",
            "--jq",
            ".defaultBranchRef.name",
        )
        if not default_branch or default_branch == "null":
            return (
                False,
                f"Repo for {username} is not ready: "
                "missing repository or default branch",
            )
        return True, f"Repo for {username} is ready to assign"

    return check_one


def assign_worker():
    """Create a worker that grants one student write access to their repo."""

    def assign_one(username, repo):
        if run(
            "gh",
            "api",
            "--silent",
            "--method",
            "PUT",
            f"repos/{repo}/collaborators/{username}", "-f", "permission=push",
        ):
            return True, f"Repo for {username} assigned successfully"
        return False, f"Repo for {username} failed during access assignment"

    return assign_one


def delete_worker():
    """Create a worker that deletes one repo and preserves GitHub's error."""

    def delete_one(username, repo):
        if not run("gh", "repo", "view", repo, "--json", "name"):
            return True, f"Repo for {username} does not exist; skipped"
        succeeded, detail = run_with_error(
            "gh", "repo", "delete", repo, "--yes"
        )
        if succeeded:
            return True, f"Repo for {username} deleted successfully"
        message = f"Repo for {username} failed during deletion"
        if detail:
            message += f": {detail}"
        return False, message

    return delete_one


def validate_common(args):
    """Check common files, command dependencies, and GitHub authentication."""
    csv_file = args.csv_file.resolve()
    if not csv_file.is_file():
        sys.exit(f"CSV file not found: {csv_file}")

    repo_base = args.starter_dir.name
    if not re.fullmatch(r"[A-Za-z0-9_.-]+", repo_base):
        sys.exit(
            "The starter directory name may contain only letters, numbers, "
            "_, -, and ."
        )

    if not shutil.which("gh"):
        sys.exit("gh is not installed or is not on PATH.")
    if args.action == "make" and not shutil.which("git"):
        sys.exit("git is not installed or is not on PATH.")
    if not run("gh", "auth", "status"):
        sys.exit("GitHub CLI is not logged in. Run: gh auth login")

    usernames = read_usernames(csv_file, args.section)
    repos = [
        (username, f"{args.organization}/{repo_base}-{username}")
        for username in usernames
    ]
    return repos


def prepare_make(args):
    """Validate the starter repository and select its branches/default branch."""
    starter = args.starter_dir.resolve()
    if not starter.is_dir():
        sys.exit(f"Starter directory not found: {starter}")
    if not (starter / ".git").is_dir():
        sys.exit("STARTER_DIR must be a Git repository containing .git.")

    branch_output = output(
        "git",
        "-C",
        str(starter),
        "for-each-ref",
        "--format=%(refname:short)",
        "refs/heads",
    )
    branches = branch_output.splitlines() if branch_output else []
    if not branches:
        sys.exit("STARTER_DIR must contain at least one local branch.")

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

    if default_branch not in branches:
        default_branch = branches[0]
        print(f"Branch 'main' was not found; using '{default_branch}' instead.")

    if not run("gh", "auth", "setup-git"):
        sys.exit("Could not configure Git to use the GitHub CLI login.")
    return starter, branches, default_branch


def main():
    args = parse_args()
    repos = validate_common(args)

    if args.action == "make":
        starter, branches, default_branch = prepare_make(args)
        failed = process_with_workers(
            repos,
            make_worker(starter, args.organization, branches, default_branch),
        )
    elif args.action == "assign":
        preflight_failed = process_with_workers(
            repos, assign_preflight_worker(args.organization)
        )
        if preflight_failed:
            print(
                "Assignment cancelled; no students were assigned. "
                "Fix the preflight issues and run assign again."
            )
            failed = preflight_failed
        else:
            failed = process_with_workers(repos, assign_worker())
    else:
        print(f"This will permanently delete up to {len(repos)} repositories:")
        for _, repo in repos:
            print(f"  {repo}")
        if input("Type DELETE to continue: ").strip() != "DELETE":
            sys.exit("Deletion cancelled.")
        failed = process_with_workers(repos, delete_worker(), worker_limit=1)

    print(
        f"Usernames whose repos failed to {args.action}:",
        ", ".join(failed) if failed else "none",
    )
    if failed:
        sys.exit(1)


if __name__ == "__main__":
    main()
