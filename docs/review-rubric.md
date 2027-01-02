# Pull request review rubric

Questions for reviewing a pull request. This is a guide, not an extra merge requirement; what is required is listed in [risk-tiers.md](risk-tiers.md).

- Does the pull request target `Danathar/Hydraulic` `master`?
- Does the `build` check pass?
- Does it change `.github/rulesets/**`, `.github/CODEOWNERS` or `LICENSE*`? If so, a person merges it; Hive does not auto-merge it.
- Does the change do what its description says, without unrelated edits?
- Is there a test in `shared/src/test/` for behaviour that can be unit tested?
- Is loader-independent code in `shared/`, and do both Fabric and NeoForge still work with it?
- If it changes what Bedrock players see, does it say whether that was checked from a Bedrock device?
- If it touches `.github/workflows/` or the Gradle build, is the change to what CI runs or what gets built intended?
- Are `LICENSE` and `LICENSE.MIT` still present and still packaged in the jars?
