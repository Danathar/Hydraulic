# AI contributions

This describes how AI-generated changes are handled in this fork today. It grants no permissions, and it is not a vulnerability reporting policy.

## What agents do

As described in the [README](README.md#maintained-with-hive-acmm-l6), [Hive](https://github.com/hivecommons/hive) runs AI agents that file issues and open pull requests here. Hive does not manage upstream `GeyserMC/Hydraulic`.

## Limits

- The ruleset on `master` requires a pull request and a passing `build` check, and blocks force pushes and deletion of the branch.
- No rule limits which files a pull request may change, including workflows and build scripts.

## Human review

- Outreach pull requests are held for a human.
- Other pull requests auto-merge once the required checks pass. No approving review is required, so a merged change may not have been read by a person.
- A passing build does not mean a change was tested in the game.

Review changes before you use them, and keep backups of your worlds.
