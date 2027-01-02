# Quality signals

Where to look today to judge the state of this fork.

| Signal | Where | What it tells you |
| --- | --- | --- |
| Build on push to `master` | [Build workflow](https://github.com/Danathar/Hydraulic/actions/workflows/build.yml) | Whether a commit on `master` builds and its unit tests pass |
| Build on pull request | [Build Pull Request workflow](https://github.com/Danathar/Hydraulic/actions/workflows/pullrequest.yml) | The same, for a proposed change |
| Nightly build | [Nightly build workflow](https://github.com/Danathar/Hydraulic/actions/workflows/nightly.yml) | Whether `master` still builds when nothing in it has changed, for example after a dependency moves |
| Unit tests | [`shared/src/test`](../shared/src/test) | Run by `./gradlew build` in the workflows above |
| Line coverage | [Coverage workflow](https://github.com/Danathar/Hydraulic/actions/workflows/coverage.yml) | How much of `shared` the unit tests run, and whether it fell below the floor in [`.coverage-thresholds.json`](../.coverage-thresholds.json) or rose more than 2 points above it |
| Open bugs | [Issues labelled `bug`](https://github.com/Danathar/Hydraulic/issues?q=is%3Aissue+is%3Aopen+label%3Abug) | Reported problems that carry the label |
| All open issues | [Issues](https://github.com/Danathar/Hydraulic/issues) | Everything reported, labelled or not |

## What is not measured

- Coverage of `fabric/`, `neoforge/` and `test/` is not collected; the figure above is for `shared/` only.
- No automated check joins a server from a Bedrock client. Whether a character looks and moves correctly can only be judged in the game.
