# Flux Pylons

## Engineering documentation by source version

[Build version](gradle.properties) and [Core dependency](build.gradle) identify the source in this checkout. Two NeoForge builds report 1.3.4 with different placement rules.

| NeoForge source | Version | Core minimum | Implementation |
| --- | --- | --- | --- |
| `6074ef6` | 1.2.2 | 0.1.3 | Uses the shared Core adapter |
| `7c2c1e6` | 1.3.3 | 0.1.5 | Includes the KubeJS pylon lookup |
| `85f3145` | 1.3.4 | 0.1.6 | Adds direct machine adapters on `feature/machine-power-types` |
| `05db9da` | 1.3.4 | 0.1.6 | Adds suspended pylons on `feature/ceiling-pylons-neo21` |

The [machine adapter guide](docs/Navigation.md) and [architecture diagrams](docs/Architecture.drawio) cover `85f3145`. The ceiling variant at `05db9da` has separate placement, lookup, rendering and removal rules in `docs/Mounting.md` on `feature/ceiling-pylons-neo21`.

<img align="right" src="docs/images/project-logo.png" width="128" height="128" alt="Flux Pylons">

Power nearby machines wirelessly, leaving their faces free for items, fluids and the rest of your setup. One pylon can supply several machines without a cable or receiver block attached to each one.

Feed a pylon from a generator or energy cell, link machines with the handheld Flux Gadget, and add more pylons to cover your base. Inspired by Draconic Evolution's wireless energy crystals and Tesla coils.

[Download](https://www.curseforge.com/minecraft/mc-mods/flux-pylons) · [Wiki](https://github.com/shikyo13/Flux-Pylons/tree/main/docs/wiki) · [Issues](https://github.com/shikyo13/Flux-Pylons/issues) · [Discord](https://discord.gg/P82Rt5xS6e) · [Showcase](https://youtu.be/mfTmxEDXHEw)

![Flux Pylon and Flux Gadget](docs/images/pylon-and-gadget.png)

[Gallery and video guides](docs/gallery/README.md)

## Features

- Wireless delivery to linked machines with an enabled external energy input.
- Shared power between loaded pylons on the same network and dimension.
- Aim the active gadget at a machine to see which pylons are supplying it and which are paused.
- Check stored energy and the last minute of output in the network overview.
- Equal, round-robin and nearest-first delivery priorities.
- Range, connection, transfer and buffer upgrades.
- Redstone controls, network colors and adjustable beams and sound.
- Network ownership, member permissions and optional passwords.
- Open **?** in the Flux Gadget for animated examples. Start in **Networks** for setup, or open help from a tab to see its controls.

## Getting started

1. Place a Flux Pylon and feed energy into it.
2. Hold a Flux Gadget and sneak-right-click in the air to switch it on.
3. Right-click the air to create or select a network.
4. Right-click the pylon to assign it to that network.
5. Sneak-right-click the pylon, then right-click nearby machines to link them.
6. Right-click the air to finish. The links stay saved. Aim at a machine to see how much power it receives.

The [wiki](https://github.com/shikyo13/Flux-Pylons/tree/main/docs/wiki) covers status readings, multiplayer, upgrades and troubleshooting.

## Compatibility

[Optional KubeJS integration](docs/wiki/KubeJS.md) lets pack authors link receivers, set output rules and track delivered FE from server scripts on NeoForge 1.21.1 and Forge or Fabric 1.20.1.

| Minecraft | Loader | Java | Source |
| --- | --- | --- | --- |
| 1.21.1 | NeoForge 21.1.206 or later in the 21.1 series | 21 | [main](https://github.com/shikyo13/Flux-Pylons/tree/main) |
| 1.21.1 | Forge 52.1.0 or later in the 52 series | 21 | [mc/1.21.1-forge](https://github.com/shikyo13/Flux-Pylons/tree/mc/1.21.1-forge) |
| 1.21.1 | Fabric Loader 0.16.14 or later | 21 | [mc/1.21.1-fabric](https://github.com/shikyo13/Flux-Pylons/tree/mc/1.21.1-fabric) |
| 1.20.1 | Forge 47.4.10 or later in the 47 series | 17 | [mc/1.20.1-forge](https://github.com/shikyo13/Flux-Pylons/tree/mc/1.20.1-forge) |
| 1.20.1 | Fabric Loader 0.16.14 or later | 17 | [mc/1.20.1-fabric](https://github.com/shikyo13/Flux-Pylons/tree/mc/1.20.1-fabric) |

Install the matching file on both the server and clients. Each build includes ZeroMods Core 0.1.5. You can install Flux Pylons without a separate Core download. Compatible ZeroMods bundles share one loader-selected Core instance. Supply power from another mod and keep the chunks containing your pylons and machines loaded.

The Fabric builds use [Fabric API](https://modrinth.com/mod/fabric-api) and [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port). Team Reborn's Energy API is bundled. Fabric shows energy in E. Forge and NeoForge use FE.

Use the file's version and loader tags when downloading. See the [roadmap](ROADMAP.md) for planned ports.

See [Core integration](docs/CORE_INTEGRATION.md) for shared-code ownership and bundling details.

## Build

Use JDK 21 and the included Gradle wrapper. Check out [ZeroMods Core](https://github.com/shikyo13/ZeroMods-Core) version `0.1.5` in a sibling directory named `ZeroMods-Core` before building:

```sh
./gradlew build
```

The JAR is written to `build/libs/`. The 1.20.1 branches use JDK 17. [Release 1.3.3](https://github.com/shikyo13/Flux-Pylons/releases/tag/v1.3.3) includes all five builds.

## Contributing and license

Bug reports, translations and contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) and the [Flux Pylons license](LICENSE).

You may play, research, contribute, redistribute unmodified official releases and include them in modpacks without asking. Retain the license and credit. Separately released modified builds, ports and feature variants require permission.

Support me through [Buy Me a Coffee](https://buymeacoffee.com/zerotheabsolute) or [Patreon](https://www.patreon.com/cw/ZeroTheAbsolute/membership).

