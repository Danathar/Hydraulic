# Strategy

This page gathers the direction of the fork as stated in the [README](../README.md). The README is the source; if the two differ, follow the README.

## Goal

Let Bedrock players see animated characters that a Java mod moves live, such as the animatronics in the [Showbiz](https://github.com/FlooferLand/showbiz) mod.

Upstream Hydraulic can already convert GeckoLib entities that play ready-made animations. Showbiz instead moves its characters from show data while the game runs, and draws some of them as blocks.

## Approach

- Follow the `master` branch of [`GeyserMC/Hydraulic`](https://github.com/GeyserMC/Hydraulic) and bring in upstream changes as they land.
- Treat the work as an experiment. It may not work, and nothing here is ready for a real server.
- Judge results on a real Bedrock device. A passing build does not show that a character looks or moves correctly.

## Out of scope

This fork is not intended to replace upstream Hydraulic. Official releases and downloads come from upstream.

## Current work

See the [open issues](https://github.com/Danathar/Hydraulic/issues) and [open pull requests](https://github.com/Danathar/Hydraulic/pulls).
