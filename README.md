[![Build](https://github.com/Danathar/Hydraulic/actions/workflows/build.yml/badge.svg?branch=master)](https://github.com/Danathar/Hydraulic/actions/workflows/build.yml)
[![Ask DeepWiki](https://img.shields.io/badge/Ask-DeepWiki-1f6feb)](https://deepwiki.com/Danathar/Hydraulic)
[![Maintenance assisted by Hivecommons Hive](https://img.shields.io/badge/maintenance%20assisted%20by-Hivecommons%20Hive-1f6feb)](https://github.com/hivecommons/hive)
[![ACMM L6 Autonomous](https://img.shields.io/badge/ACMM-L6%20Autonomous-2da44e)](#maintained-with-hive-acmm-l6)
[![AI assisted](https://img.shields.io/badge/AI-assisted-d29922)](#about-this-project)

> [!IMPORTANT]
> This is a personal fork of [`GeyserMC/Hydraulic`](https://github.com/GeyserMC/Hydraulic), tailored for its owner, [Danathar](https://github.com/Danathar). It is not intended to replace upstream Hydraulic. For the official project and its downloads, see [upstream](https://github.com/GeyserMC/Hydraulic). Issues about this fork belong [here](https://github.com/Danathar/Hydraulic/issues), not with GeyserMC. See [About this fork](#about-this-fork) for what it is for, and [Thanks](#thanks) for credit where it belongs.

# Hydraulic

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
[![Discord](https://img.shields.io/discord/613163671870242838.svg?color=%237289da&label=discord)](https://discord.gg/geysermc)

Hydraulic is a companion to Geyser which allows for Bedrock players to join modded Minecraft: Java Edition servers. 

Hydraulic is an open collaboration project by [CubeCraft Games](https://cubecraft.net).

## What is Hydraulic?
Hydraulic is a server-side mod, which allows for Bedrock players to join modded Minecraft: Java Edition servers. This project works alongside [Geyser](https://github.com/GeyserMC/Geyser) to make this possible.

### This project is still in very early development and should not be used on production setups! You can get [Hydraulic](https://geysermc.org/download?project=other-projects&hydraulic=expanded) from the GeyserMC website.

## Contributing
Any contributions are appreciated. Please feel free to reach out to us on [Discord](https://discord.gg/geysermc) if
you're interested in helping out with Hydraulic.

### Project Setup
1. Clone the repo to your computer.
2. Navigate to the Hydraulic root directory and run `git submodule update --init --recursive`. This command downloads all the needed submodules for Hydraulic and is a crucial step in this process.
3. If your default JVM/JDK is not Java 25, please set your IDE to use a valid Java 25 JVM. Otherwise, you will run into an error while building Hydraulic. 
4. The project should import into your IDE after the loom setup is complete. For more detailed information, see the [Fabric setup](https://docs.fabricmc.net/develop/getting-started/setting-up).
5. Use `./gradlew build` to compile a jar file, or use `./gradlew :fabric:runServer` to run a server with Hydraulic installed. Make sure you have Geyser in your `mods` folder along with Hydraulic!

## Links:
- Website: https://geysermc.org
- Docs: https://geysermc.org/wiki/other/hydraulic
- Download: https://geysermc.org/download?project=other-projects&hydraulic=expanded
- Discord: https://discord.gg/geysermc
- Donate: https://opencollective.com/geysermc

## About this fork

Upstream is [`GeyserMC/Hydraulic`](https://github.com/GeyserMC/Hydraulic). This fork follows its `master` branch and brings in upstream changes as they land.

It exists to try one thing: letting Bedrock players see animated characters that a Java mod moves live, such as the animatronics in the [Showbiz](https://github.com/FlooferLand/showbiz) mod. Upstream can already convert GeckoLib entities that play ready-made animations. Showbiz instead moves its characters from show data while the game runs, and draws some of them as blocks.

This is an experiment. It may not work, and nothing here is ready for a real server.

### Latest test build

The newest build of this fork's `master` that passed CI is on the [`test-build` prerelease](https://github.com/Danathar/Hydraulic/releases/tag/test-build), and needs no GitHub login to download. It is for testing, not a release.

- [`hydraulic-fabric.jar`](https://github.com/Danathar/Hydraulic/releases/download/test-build/hydraulic-fabric.jar): Hydraulic for Fabric.
- [`hydraulic-test-mod-fabric.jar`](https://github.com/Danathar/Hydraulic/releases/download/test-build/hydraulic-test-mod-fabric.jar): the [test mod](test/README.md).
- [`build.json`](https://github.com/Danathar/Hydraulic/releases/download/test-build/build.json): the commit, the CI run and the SHA-256 of both jars.

The files are replaced as newer builds pass, with `build.json` last. If a checksum does not match, wait and download all three again.

## Maintained with Hive (ACMM L6)

Maintenance is assisted by [Hive](https://github.com/hivecommons/hive), which runs a fleet of AI agents against this repo at ACMM level 6 (Autonomous). Upstream `GeyserMC/Hydraulic` is not managed by Hive.

**What L6 permits:** Agents file issues and open pull requests. Pull requests that are not outreach auto-merge once the required checks pass. Outreach pull requests stay held for a human, and [major and moved-tag action updates](CONTRIBUTING.md#action-updates) wait for a person.

**What the checks do not prove:** They show that the code builds. Whether a character looks and moves correctly can only be judged by joining from a real Bedrock device, so merged does not mean tested in the game.

Learn more: [Hive](https://github.com/hivecommons/hive), [Hive Hub](https://hive.coop/hubs), and the [ACMM levels](https://github.com/hivecommons/hive#acmm-levels).

## Thanks

Hydraulic is the work of [GeyserMC](https://github.com/GeyserMC), [CubeCraft Games](https://cubecraft.net) and their contributors. Everything that lets Bedrock players join a modded Java server here is theirs, and this fork is a small experiment on top of it. If Hydraulic is useful to you, please support [GeyserMC](https://opencollective.com/geysermc).

## About this project

> [!NOTE]
> Work on this fork is done with AI assistance and should be treated cautiously. It comes as-is: review changes before you use them, and keep backups of your worlds.
>
> It is not an official GeyserMC, CubeCraft, Showbiz, Mojang or Microsoft project, and none of them has approved it.

## License

This fork, created on 2027-01-01, is licensed under the [GNU General Public License v3.0](LICENSE).

It incorporates code from [`GeyserMC/Hydraulic`](https://github.com/GeyserMC/Hydraulic), Copyright (c) 2019-2026 GeyserMC, released under the MIT License. That code remains under MIT; its licence text and copyright notice are preserved in [LICENSE.MIT](LICENSE.MIT) as the MIT licence requires. The combined work - upstream code together with this fork's changes - is distributed under GPL-3.0.
