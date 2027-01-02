# Tracing agent tasks

AI agents maintain this fork through [Hive](https://github.com/hivecommons/hive). The record of a task is its issue, its pull request and its commits on GitHub. No separate task log is kept in this directory.

## Following a task

1. **Why:** the [issue](https://github.com/Danathar/Hydraulic/issues?q=is%3Aissue) states what was asked for.
2. **What:** the [pull request](https://github.com/Danathar/Hydraulic/pulls?q=is%3Apr) that resolves it names the issue in its description, for example `Closes #12`.
3. **Result:** the pull request shows its checks, its discussion and whether it was merged.
4. **In history:** `git log` on `master` shows the commits.

## Starting from a line of code

Run `git blame <file>` to find the commit, then open that commit on GitHub to find its pull request. Code that came from [upstream](https://github.com/GeyserMC/Hydraulic) has its history there.
