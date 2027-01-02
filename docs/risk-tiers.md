# Change risk tiers

This describes current practice. It does not add or remove any permission, and no tool reads it.

Changes are graded by whether they are outreach and by which files they touch. There are three tiers:

| Tier | What it covers | Before merge |
| --- | --- | --- |
| Standard | Every pull request not in a tier below, except [major and moved-tag action updates](../CONTRIBUTING.md#action-updates), which wait for a person | Pull request, passing `build` check, branch up to date with `master`. Hive auto-merges once the required checks pass. |
| Protected paths | Pull requests that change `.github/rulesets/**`, `.github/CODEOWNERS` or `LICENSE*` | The same checks. Hive does not auto-merge; a person merges. |
| Outreach | Outreach pull requests | The same checks, and the pull request is held for a human. |

The ruleset on `master` requires zero approving reviews. See [Maintained with Hive](../README.md#maintained-with-hive-acmm-l6).

## Limits of the check

`build` runs `./gradlew build`. It does not show how anything looks or behaves on a Bedrock device.
