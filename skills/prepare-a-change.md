# Prepare a change

Use when making a change to this repository.

1. Work on a branch from `master`.
2. Put loader-independent code in `shared/`, loader-specific code in `fabric/` or `neoforge/`.
3. Where the change can be unit tested, add a test under `shared/src/test/java/`.
4. Check with `./gradlew build` (Java 25), or rely on the `build` check on the pull request.
5. Open the pull request with `gh pr create --repo Danathar/Hydraulic --base master`.
6. State what was and was not checked from a Bedrock device.
