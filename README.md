# Course Repository Distribution Tools

These Python scripts create and manage private GitHub repositories for students and teams, and distribute project files to existing team repositories.

| Script | Use it to |
| --- | --- |
| `add_project_files.py` | Send files from `project-2-files/`, `project-3-files/`, `project-4-files/`, or another local payload folder. |
| `manage_student_repos.py` | Create individual repositories, grant student access, or delete individual repositories. |
| `manage_team_repos.py` | Create team repositories, apply selected starter commits, or delete team repositories. |

Run the commands below from this directory. Install Python 3, Git, and GitHub CLI (`gh`). Run `gh auth login` and use an account with permission for the operation in your organization. Configure Git's author name and email before distributing files or applying commits. Replace `YOUR_ORG` with the organization name and the example roster paths with your private CSV paths. Use `py -3` in place of `python` if that is how you launch Python 3 on Windows.

## Distribute project files

```sh
python add_project_files.py ../teams.csv YOUR_ORG project-2-files --dry-run
python add_project_files.py ../teams.csv YOUR_ORG project-3-files --test
python add_project_files.py ../teams.csv YOUR_ORG project-4-files
```

Use the same command for any project by changing the third argument. Place Java and Markdown files under the payload's `src/` tree at their intended destination paths. For example, `project-4-files/src/test/java/ExampleTest.java` is copied to `src/test/java/ExampleTest.java`. A payload can contain only tests. If it supplies a root-level `build.gradle`, the script adds or updates that file in its own commit. The Project 3 build file sets a 45% minimum for JaCoCo line coverage.

- `--dry-run` lists target repositories and file paths without contacting GitHub.
- `--test` targets only `Fall26-Connect4-TeamInstructors`. Add `--dry-run` to preview that target or run `--test` alone to apply the update there.
- `--branch BRANCH` selects an existing branch. The default is `main`. The script targets repositories named `Fall26-Connect4-<Team>`.
- The script skips identical files and skips a team repository if a regular payload file differs at the destination. Use `--forced` only when you intend to replace those files. Normal runs ask for confirmation. `--yes` skips that prompt.

## Manage individual student repositories

```sh
python manage_student_repos.py make Fall26_B1-Redo 001 ../students.csv YOUR_ORG
python manage_student_repos.py assign Fall26_B1-Redo 001 ../students.csv YOUR_ORG
python manage_student_repos.py delete Fall26_B1-Redo 001 ../students.csv YOUR_ORG
```

- `make` creates one private repo per matching student and pushes all committed local branches from the starter Git repository. It leaves student access for the separate `assign` step. Use `--default-branch BRANCH` with `make` to choose the default branch.
- `assign` checks that all target repos exist and that students are active organization members, then grants write access.
- `delete` lists the repos and requires typing `DELETE` to confirm. For `assign` and `delete`, the starter directory name is used as the repository prefix.

Use [exampleIndividualStudent.csv](exampleIndividualStudent.csv) for the roster format. The lowercase headers `name`, `section`, and `username` are required. Pass the section number as it appears in the roster. For example, `001` matches a section field containing `-001-`. Repo names use the starter directory name followed by a hyphen and the username.

## Manage team repositories

```sh
python manage_team_repos.py Fall26_Connect4 ../teams.csv YOUR_ORG
python manage_team_repos.py Fall26_Connect4 ../teams.csv YOUR_ORG --modify
python manage_team_repos.py Fall26_Connect4 ../teams.csv YOUR_ORG --modify --target-branch project-4
python manage_team_repos.py Fall26_Connect4 ../teams.csv YOUR_ORG --delete
```

- The first command creates a private repo per team, pushes the starter's committed local branches, and grants teammates write access. Use `--default-branch BRANCH` to set the default at creation. Teammates must already be active organization members.
- `--modify` lists eligible non-merge commits from the local starter's current `HEAD`. Select the commits to apply, including any prerequisites, and confirm. The script applies them oldest first to `main` by default. Use `--target-branch` to update a different existing branch. A cherry-pick conflict skips the update for that team.
- `--delete` lists the repos and requires typing `DELETE` to confirm.

Use [exampleProjectTeams.csv](exampleProjectTeams.csv) for both team scripts. It uses the headers `Team`, `Username 1`, `Username 2`, `Username 3`, and `Username 4`. Leave unused username cells blank. The team manager turns underscores in the starter directory name into hyphens, so `Fall26_Connect4` produces repos named `Fall26-Connect4-<Team>`.

## Check what goes into the public repository

Keep real rosters and private starter repos outside the public repository. The two root-level example CSVs should contain fictional data. If you're using the earlier `.gitignore` allowlist, replace the three old distributor entries with the combined script entry below. Replace the old `!/example.csv` exception with the two current sample exceptions, after the CSV ignore rule.

```gitignore
!/add_project_files.py
!/exampleIndividualStudent.csv
!/exampleProjectTeams.csv
```

Review the index, staged changes, and CSV paths in local branch and tag history before publishing. The first and last commands should produce no paths. Git's ignore rules apply to untracked files. [Git ignore rules](https://git-scm.com/docs/gitignore)

```sh
git ls-files --cached --ignored --exclude-from=.gitignore
git diff --cached --name-only
git log --all --full-history --format= --name-only -- ':(top,icase,glob)**/*.csv' ':(top,exclude,literal)exampleIndividualStudent.csv' ':(top,exclude,literal)exampleProjectTeams.csv'
```

If a private file is tracked, `git rm --cached -- PATH` removes it from the index and keeps the local copy. If it was committed, keep the repo private until the history you plan to publish is clean. [GitHub guide to removing sensitive data](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/removing-sensitive-data-from-a-repository)
