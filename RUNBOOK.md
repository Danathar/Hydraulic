# Runbook

Where to look when something goes wrong. This fork has no metrics, dashboards or alerting.

## Repository and CI

- [Actions](https://github.com/Danathar/Hydraulic/actions): "Build Pull Request" runs on pull requests, "Build" on manual runs and on pushes to `master` (except pushes that only touch a few files such as the README). Both run `./gradlew build` and archive the Fabric and NeoForge jars.
- The release, publishing and Discord steps in "Build" only run in `GeyserMC/Hydraulic`, so they are skipped here.
- [Pull requests](https://github.com/Danathar/Hydraulic/pulls?q=is%3Apr) and [issues](https://github.com/Danathar/Hydraulic/issues) show what agents and people have changed.
- To undo a merged change, revert it through a new pull request.

## On a server

Hydraulic writes to the server log. Messages that point to conversion problems include:

- `Failed to pre-process mod ...`
- `Failed to convert mod ... to pack`
- `Failed to export pack for mod ...`

Hydraulic's files are in the `hydraulic` folder of the server's config directory:

- `config.yml`: add a mod ID to `ignored-mods` to stop Hydraulic converting that mod.
- `storage/<mod id>/`: the converted pack for each mod.
