# Flux Pylons 1.3.4 · Build and dependencies

[Overview](Engineering-overview.md) · [Changes](History.md) · [Validation](Validation.md)

## Version matrix

| Item | Source contract |
| --- | --- |
| Source revision | `85f3145`, NeoForge build of Flux Pylons 1.3.4 |
| Minecraft | 1.21.1 with declared range `[1.21.1,1.21.2)` |
| Loader | NeoForge 21.1.206 with declared range `[21.1.206,21.2)` |
| Compiler and build | Java 21 toolchain, Gradle wrapper 8.12, NeoForge ModDev 2.0.141 |
| Mappings | Parchment 1.21.1, 2024.11.17 |
| Resource namespace | `quantumflux` |
| License files | Project `LICENSE` (Flux Pylons License 1.1) and separate `TEMPLATE_LICENSE.txt` |

The build scope is the selected NeoForge tree. Other loader packages have different manifests and are outside this matrix. The displayed name alone cannot establish loader or save compatibility. Sources are `gradle.properties:10–39`, `gradle/wrapper/gradle-wrapper.properties:3–4` and `build.gradle:1–60`.

## Build inputs

From the checkout root, `./gradlew build` invokes the Gradle build on POSIX. Windows uses `gradlew.bat build`. The development runs named client, server and data are declared in `build.gradle:36–58`. The server passes `--nogui`. The data run writes into `src/generated/resources/` with `src/main/resources/` as existing input. It can change tracked material. `generateModMetadata` supplies an additional resource directory (77–99).

| Dependency boundary | Declaration and consequence |
| --- | --- |
| ZeroMods Core | `jarJar(implementation(...))` requests `com.zeromods:zeromods-core-neoforge-1.21.1`, strictly `[0.1.6,0.2.0)`, preferring 0.1.6. The preferred version is not an exact lock. The selected artifact supplies network and distribution primitives. |
| Server scripting | KubeJS and Rhino are compile-only references. A development compile does not install them on a game server. |
| Machine adapters | Modern Industrialization, GrandPower, MI Energy Tiers, GregTech and Voltaic declarations are compile-only with transitive resolution disabled. Installed mod detection controls provider discovery. |
| Platform | NeoForge owns registry events, the block energy capability, payload registration and client/server configuration. |

The exact coordinates and repository filters are in `build.gradle:131–152`. `QuantumFlux.java:25–53` registers the block, item, block entity, creative tab, data components, sounds and menus. The same constructor installs capability and networking listeners, the gadget event handler and the two configuration specifications. A namespace change affects resource and registry identity as well as code.

## Release checks

The output archive needs its metadata, assets, generated data and resolved core dependency. A clean client and a dedicated server exercise different class-loading paths. Packaged behavior needs checks with optional providers absent and with each supported provider present. A successful compile cannot establish energy conversion, save compatibility or matching network payloads.
