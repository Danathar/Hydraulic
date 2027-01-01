# Instructions for AI agents

Hydraulic is a server-side mod that works with Geyser so Bedrock players can join modded Java Edition servers. This repository is Danathar's personal fork; see [README.md](README.md).

## Repository

- File issues and open pull requests in `Danathar/Hydraulic` only, never in `GeyserMC/Hydraulic`. Pass `--repo Danathar/Hydraulic` to `gh`.
- The default branch is `master`.
- Hive does not auto-merge pull requests that change `.github/rulesets/**`, `.github/CODEOWNERS` or `LICENSE*`; a person merges them.

## Layout

- `shared/`: code common to both loaders, and the unit tests in `shared/src/test/`.
- `fabric/`, `neoforge/`: loader-specific code.
- `test/`: a test mod used to exercise conversions.
- `build-logic/`: Gradle convention plugins.

## Build and test

Java 25 is required.

- `./gradlew build` (what CI runs, tests included)
- `./gradlew test:build` (test mod only)

## Conventions

- See [CONTRIBUTING.md](CONTRIBUTING.md) and the [review rubric](docs/review-rubric.md).
- Match the style of the surrounding code; basic settings are in `.editorconfig`.
- Keep `LICENSE` and `LICENSE.MIT`: the fork is GPL-3.0 and includes upstream code under MIT.
- A passing build does not prove in-game behaviour. Do not claim something was tested in the game unless it was.
