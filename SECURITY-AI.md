# AI contributions

This describes how AI-generated changes are handled in this fork today. It grants no permissions, and it is not a vulnerability reporting policy.

## What agents do

As described in the [README](README.md#maintained-with-hive-acmm-l6), [Hive](https://github.com/hivecommons/hive) runs AI agents that file issues and open pull requests here. Hive does not manage upstream `GeyserMC/Hydraulic`.

## Limits

- The ruleset on `master` requires a pull request and a passing `build` check, and blocks force pushes and deletion of the branch.
- Hive does not auto-merge a pull request that changes `.github/rulesets/**`, `.github/CODEOWNERS` or `LICENSE*`; a person merges it. This restriction does not cover workflows or build scripts.

## Human review

- Outreach pull requests are held for a human.
- A person merges pull requests that change the paths listed above.
- [Major and moved-tag action updates](CONTRIBUTING.md#action-updates) from Renovate wait for a person.
- Other pull requests auto-merge once the required checks pass. No approving review is required, so a merged change may not have been read by a person.
- A passing build does not mean a change was tested in the game.

Review changes before you use them, and keep backups of your worlds.
