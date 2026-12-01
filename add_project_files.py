#!/usr/bin/env python3
"""Distribute a project payload to existing team repositories.

Usage:
    python3 add_project_files.py TEAMS.csv ORGANIZATION project-2-files --dry-run
    python3 add_project_files.py TEAMS.csv ORGANIZATION project-3-files --test
    python3 add_project_files.py TEAMS.csv ORGANIZATION project-4-files

Pass a directory path relative to the current working directory or an absolute
path. Put Java sources, tests, and Markdown test plans under src/ at the paths
they should have in the target repository.

The CSV must have these headers (order does not matter):
    Team,Username 1,Username 2,Username 3,Username 4

Repositories are named Fall26-Connect4-<Team>. --test targets only
Fall26-Connect4-TeamInstructors. --dry-run lists paths and targets without
contacting GitHub. By default, changes are committed and pushed to main.
Use --branch for another existing branch. The script asks for confirmation
unless --yes is supplied.

Identical files are skipped. If an existing file differs, the whole repo is
skipped unless --forced is supplied. A build.gradle at the root of the source
directory is the exception. When supplied, it is committed separately if
missing or different in the target repo. --forced does not force-push.

Requires Git and the GitHub CLI (gh). An actual distribution also requires
an authenticated gh login with write access and a configured Git identity.
"""

import argparse
import csv
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path


REPO_PREFIX = "Fall26-Connect4"
CSV_HEADERS = {"Team", "Username 1", "Username 2", "Username 3", "Username 4"}
BUILD_FILE = Path("build.gradle")


def source_files(source_dir):
    """Return a mapping from destination paths to source files."""
    if not source_dir.is_dir():
        raise ValueError(f"Source directory not found: {source_dir}")

    if any(source_dir.glob("*.java")):
        raise ValueError(f"Move top-level Java files to their destination paths under {source_dir / 'src'}")

    return {
        path.relative_to(source_dir): path
        for path in sorted((source_dir / "src").rglob("*"))
        if path.suffix in {".java", ".md"}
    }


def read_source(path):
    """Read a regular payload file using a path without symlinks."""
    if path.is_symlink() or any(parent.is_symlink() for parent in path.parents):
        raise ValueError(f"Source path uses a symlink: {path}")
    if not path.is_file():
        raise ValueError(f"Expected a regular source file: {path}")
    return path.read_bytes()



def read_teams(csv_path):
    """Read and validate the team CSV using manage_team_repos.py's format."""
    teams = []
    seen = set()
    with csv_path.open(newline="", encoding="utf-8-sig") as handle:
        reader = csv.DictReader(handle)
        if not reader.fieldnames or len(reader.fieldnames) != 5 or set(reader.fieldnames) != CSV_HEADERS:
            raise ValueError("CSV headers must be: Team,Username 1,Username 2,Username 3,Username 4")

        for row in reader:
            if None in row:  # Too many columns on this line.
                raise ValueError("A CSV row has more fields than the header.")
            team = (row["Team"] or "").strip()
            if not re.fullmatch(r"[A-Za-z0-9_.-]+", team):
                raise ValueError(f"Invalid team name: {team!r}")
            if team.lower() in seen:
                raise ValueError(f"Duplicate team name: {team}")
            if not any((row[f"Username {n}"] or "").strip() for n in range(1, 5)):
                raise ValueError(f"No usernames found for team {team}.")
            seen.add(team.lower())
            teams.append(team)

    if not teams:
        raise ValueError("No teams found in the CSV.")
    return teams


def git(*arguments, cwd=None):
    """Run git without a password prompt; report its error if it fails."""
    environment = dict(os.environ, GIT_TERMINAL_PROMPT="0")
    result = subprocess.run(
        ["git", *arguments], cwd=cwd, env=environment,
        capture_output=True, text=True,
    )
    if result.returncode:
        raise RuntimeError(result.stderr.strip() or result.stdout.strip() or "Git failed.")
    return result.stdout.strip()


def add_to_repo(repo, branch, contents, forced=False, build_contents=None):
    """Return (status, detail) after checking and possibly pushing one repo."""
    remote = f"https://github.com/{repo}.git"

    try:
        with tempfile.TemporaryDirectory(prefix="project-files-") as temporary:
            checkout = Path(temporary) / "repo"
            git(
                "clone", "--quiet", "--single-branch", f"--branch={branch}",
                remote, str(checkout)
            )

            missing = []
            replaced = []
            conflicts = []

            for relative, data in contents.items():
                target = checkout / relative

                # Never follow a repository symlink when reading or writing.
                if target.is_symlink() or any(
                    parent.is_symlink()
                    for parent in target.parents
                    if parent != checkout
                ):
                    conflicts.append(str(relative))
                elif target.exists():
                    if not target.is_file():
                        conflicts.append(str(relative))
                    elif target.read_bytes() != data:
                        if forced:
                            replaced.append(relative)
                        else:
                            conflicts.append(str(relative))
                else:
                    missing.append(relative)

            build_target = checkout / BUILD_FILE
            if build_contents is not None and (
                build_target.is_symlink() or (build_target.exists() and not build_target.is_file())
            ):
                conflicts.append(str(BUILD_FILE))

            if conflicts:
                return "conflict", "existing files differ or are unsafe: " + ", ".join(conflicts)

            build_changed = build_contents is not None and (
                not build_target.exists() or build_target.read_bytes() != build_contents
            )
            changed = missing + replaced
            if not changed and not build_changed:
                return "unchanged", "all files are already present and identical"

            if build_changed:
                build_target.write_bytes(build_contents)
                git("add", "--", str(BUILD_FILE), cwd=checkout)
                git("commit", "-m", "Update build.gradle", cwd=checkout)

            if changed:
                for relative in changed:
                    target = checkout / relative
                    target.parent.mkdir(parents=True, exist_ok=True)
                    target.write_bytes(contents[relative])
                git("add", "--", *(str(path) for path in changed), cwd=checkout)
                git("commit", "-m", "Add project distribution files", cwd=checkout)

            git("push", "origin", f"HEAD:refs/heads/{branch}", cwd=checkout)

            detail = f"added {len(missing)} and replaced {len(replaced)} payload files"
            if build_changed:
                detail += ", updated build.gradle"
            return "added", detail

    except (RuntimeError, OSError) as error:
        return "failed", str(error)


def main():
    parser = argparse.ArgumentParser(
        description="Distribute a project folder to existing team repositories.",
        epilog=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    parser.add_argument("csv_file", type=Path, help="team CSV used by manage_team_repos.py")
    parser.add_argument("organization", help="GitHub organization owning the repos")
    parser.add_argument("source_dir", type=Path, help="directory containing the project files to send")
    parser.add_argument("--test", action="store_true", help="update only TeamInstructors (even if absent from the CSV)")
    parser.add_argument("--dry-run", action="store_true", help="list targets without accessing or changing repos")
    parser.add_argument("--branch", default="main", help="existing branch to update (default: main)")
    parser.add_argument("--forced", action="store_true", help="overwrite differing regular payload files (no force-push)")
    parser.add_argument("--yes", action="store_true", help="skip the confirmation prompt")
    args = parser.parse_args()

    if not re.fullmatch(r"[A-Za-z0-9-]+", args.organization):
        parser.error("organization must contain only letters, numbers, or hyphens")
    if not args.csv_file.is_file():
        parser.error(f"CSV file not found: {args.csv_file}")
    try:
        teams = read_teams(args.csv_file)
    except (OSError, UnicodeError, csv.Error, ValueError) as error:
        parser.error(str(error))

    source_dir = args.source_dir.absolute()
    build_source = source_dir / BUILD_FILE
    try:
        files = source_files(source_dir)
        contents = {destination: read_source(path) for destination, path in files.items()}
        build_contents = (
            read_source(build_source) if build_source.exists() or build_source.is_symlink() else None
        )
    except (OSError, ValueError) as error:
        parser.error(str(error))
    if not contents and build_contents is None:
        parser.error(f"No project files found in {source_dir}")

    if not shutil.which("git"):
        parser.error("git is not installed or is not on PATH")
    if subprocess.run(["git", "check-ref-format", "--branch", args.branch],
                      stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL).returncode:
        parser.error(f"Invalid branch name: {args.branch!r}")

    if args.test:
        teams = ["TeamInstructors"]
    repos = [f"{args.organization}/{REPO_PREFIX}-{team}" for team in teams]
    print(f"Target branch: {args.branch}")
    print(f"Overwrite differing payload files: {'yes' if args.forced else 'no'}")
    print("Source files and destinations:")
    for destination, path in files.items():
        print(f"  {path} -> {destination}")
    if build_contents is not None:
        print(f"  {build_source} -> {BUILD_FILE} (replaces a differing build file)")
    print(f"Repositories ({len(repos)}):")
    for repo in repos:
        print(f"  {repo}")

    if args.dry_run:
        print("Preview complete; no repositories were contacted or changed.")
        return 0

    if not shutil.which("gh"):
        parser.error("gh is not installed or is not on PATH")
    if subprocess.run(["gh", "auth", "status"], stdout=subprocess.DEVNULL,
                      stderr=subprocess.DEVNULL).returncode:
        parser.error("GitHub CLI is not logged in. Run: gh auth login")
    try:
        git("var", "GIT_AUTHOR_IDENT")
        git("var", "GIT_COMMITTER_IDENT")
    except RuntimeError:
        parser.error("Configure Git user.name and user.email before updating repositories")

    if not args.yes:
        try:
            answer = input(f"Update {len(repos)} repositor{'y' if len(repos) == 1 else 'ies'}? [y/N]: ")
        except EOFError:
            answer = ""
        if answer.strip().lower() not in ("y", "yes"):
            print("Cancelled; no repositories were changed.")
            return 0

    # gh configures Git's HTTPS credential helper, as in manage_team_repos.py.
    if subprocess.run(["gh", "auth", "setup-git"], stdout=subprocess.DEVNULL,
                      stderr=subprocess.DEVNULL).returncode:
        parser.error("Could not configure Git to use the GitHub CLI login")

    counts = {"added": 0, "unchanged": 0, "conflict": 0, "failed": 0}
    for repo in repos:
        status, detail = add_to_repo(
            repo, args.branch, contents, forced=args.forced, build_contents=build_contents
        )
        counts[status] += 1
        print(f"{repo}: {status} - {detail}")

    print("Summary: " + ", ".join(f"{count} {status}" for status, count in counts.items()))
    return 1 if counts["conflict"] or counts["failed"] else 0


if __name__ == "__main__":
    sys.exit(main())
