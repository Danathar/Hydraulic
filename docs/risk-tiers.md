# Change risk tiers

This describes current practice. It does not add or remove any permission, and no tool reads it.

The project does not grade changes by which files they touch. There are two tiers:

| Tier | What it covers | Before merge |
| --- | --- | --- |
| Standard | Every pull request that is not outreach | Pull request, passing `build` check, branch up to date with `master`. Hive auto-merges once the required checks pass. |
| Outreach | Outreach pull requests | The same checks, and the pull request is held for a human. |

The ruleset on `master` requires zero approving reviews. See [Maintained with Hive](../README.md#maintained-with-hive-acmm-l6).

## Limits of the check

`build` runs `./gradlew build`. It does not show how anything looks or behaves on a Bedrock device.
