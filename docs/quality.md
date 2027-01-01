# Quality signals

Where to look today to judge the state of this fork.

| Signal | Where | What it tells you |
| --- | --- | --- |
| Build on push | [Build workflow](https://github.com/Danathar/Hydraulic/actions/workflows/build.yml) | Whether a pushed commit builds and its unit tests pass |
| Build on pull request | [Build Pull Request workflow](https://github.com/Danathar/Hydraulic/actions/workflows/pullrequest.yml) | The same, for a proposed change |
| Nightly build | [Nightly build workflow](https://github.com/Danathar/Hydraulic/actions/workflows/nightly.yml) | Whether `master` still builds when nothing in it has changed, for example after a dependency moves |
| Unit tests | [`shared/src/test`](../shared/src/test) | Run by `./gradlew build` in the workflows above |
| Open bugs | [Issues labelled `bug`](https://github.com/Danathar/Hydraulic/issues?q=is%3Aissue+is%3Aopen+label%3Abug) | Reported problems that carry the label |
| All open issues | [Issues](https://github.com/Danathar/Hydraulic/issues) | Everything reported, labelled or not |

## What is not measured

- Test coverage is not collected, so there is no coverage figure or coverage gate.
- No automated check joins a server from a Bedrock client. Whether a character looks and moves correctly can only be judged in the game.
