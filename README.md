# EntropyVerse ItemGuard

[简体中文](README-ZH.md) · **0.1.0** · **Minecraft 1.21.11** · Fabric · Java 21

A lightweight client-side Fabric mod that protects BiliCraft's special golden apple from accidental consumption.
Protection is enabled by default and runs independently on your client; no server installation is required.

## Download and install

Download [v0.1.0](https://github.com/EntropyVerse/EntropyVerse-ItemGuard/releases/tag/v0.1.0) from GitHub Releases.
Use Minecraft **1.21.11**, Java **21**, Fabric Loader **0.18.4+**, and Fabric API **0.141.6+1.21.11** or a compatible later 1.21.11 build.
Place `EntropyVerse-ItemGuard-0.1.0.jar` in the instance's `mods/` folder and remove older ItemGuard JARs.
The release includes a SHA-256 checksum file.

## Use

| Local command | Action |
|---|---|
| `/itemguard on` | Enable protection |
| `/itemguard off` | Disable protection; the special apple can then be consumed on the factory server |

The setting is saved locally. New installations default to ON; upgrades retain the saved setting.

On BiliCraft, the special apple is allowed on stable **HY**, blocked on **FC**, and temporarily blocked while switching
or when the server cannot be identified. Both hands and continuous use are covered. Other items, other servers and
singleplayer remain unaffected. Default scope is `bilicraft.com` and its subdomains; raw IP/custom aliases are outside scope.

The safe-use message reflects the client's HY judgment, not confirmation that the server refunded the item.
The mod cannot restore consumed items or retract earlier requests. It does not move inventory or grant effects.

## Privacy and source review

All checks run locally. No telemetry, network statistics or player-data uploads are performed.
This repository contains the complete runtime source, resources and build files for the final version.

With JDK 21 installed, build using `./gradlew build` (Windows: `gradlew.bat build`).
Public dependencies are downloaded on the first build. The output is `build/libs/EntropyVerse-ItemGuard-0.1.0.jar`.

Author: **EntropyVerse**. Licensed under [MIT](LICENSE).
This is an independent third-party mod, not an official BiliCraft project, and is not affiliated with BiliCraft,
Mojang, Fabric or Lunar Client.
