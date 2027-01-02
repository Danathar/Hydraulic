# Contributing

This is [Danathar's personal fork](README.md#about-this-fork) of Hydraulic. Issues and pull requests about this fork belong in [Danathar/Hydraulic](https://github.com/Danathar/Hydraulic/issues), not with GeyserMC.

## Setup

You need a Java 25 JDK. See [Project Setup](README.md#project-setup).

## Build and test

- `./gradlew build` compiles the jars and runs the tests.
- `./gradlew :fabric:runServer` runs a server with Hydraulic. Put Geyser in its `mods` folder.
- `./gradlew test:build` builds the [test mod](test/README.md).

## Submit a change

1. Branch from `master`.
2. Open a pull request against `Danathar/Hydraulic` `master`. GitHub may preselect the upstream repository for a fork, so check the target. With the GitHub CLI: `gh pr create --repo Danathar/Hydraulic --base master`.
3. The `build` check must pass, and the branch must be up to date with `master`.

A passing build shows that the code builds and its tests pass. It does not show that something looks or moves correctly on a Bedrock device, so say what you checked in game.

## Action updates

[Renovate](renovate.json) updates the GitHub Actions the workflows use. It does not update the Gradle dependencies, which come from GeyserMC.

- Routine updates arrive in one pull request a week, after a 3-day wait. It carries the `hive-review` label, and Hive may merge it after checks and review.
- A major update has no label and waits for a person. This includes a new `GeyserMC/actions` release such as `master-49`.
- A digest update, where a tag already in use now points at a different commit, also has no label and waits for a person. The 3-day wait does not delay it.

## Related

- [Review rubric](docs/review-rubric.md)
- [Change risk tiers](docs/risk-tiers.md)
- [AI contributions](SECURITY-AI.md)
