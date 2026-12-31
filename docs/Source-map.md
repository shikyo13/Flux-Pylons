# Flux Pylons 1.3.4 · Java source map

[System map](Architecture.drawio) · [Engineering guide](Navigation.md) · [Change impact](Validation.md)

The 84 Java files in the NeoForge source at `85f3145` share the root `src/main/java/com/zerotheabsolute/quantumflux/`. Each short file reference in the drawing belongs to the corresponding package below. A name without a suffix denotes the matching Java file. The root also contains the mod entry point and configuration.

| Package | Tabs | Responsibility | Types |
| --- | --- | --- | --- |
| `.` | 00, 08 | Mod entry and registration, client and server configuration | `QFConfig`, `QuantumFlux` |
| `block` | 01 | Two-half placement, support and removal | `QuantumPylonBlock` |
| `blockentity` | 02, 03, 04, 06 | Tick order, receiver links, storage and typed upgrades | `ConnectionData`, `PylonUpgradeInventory`, `QuantumPylonBlockEntity` |
| `client` | 04, 07, 09, 12 | Packet consumers, cached readings, inspection and HUD | `ClientDataCache`, `ClientEventHandler`, `ClientNetworkCache`, `ClientPacketHandlers`, `ClientScreenBridge`, `PylonReadout`, `PylonStatus` |
| `client/renderer` | 07, 12 | Frame candidates, endpoint geometry, materials and vertex budget | `BeamBudgetAllocator`, `BeamEndpoints`, `BeamRenderFrameBudget`, `PylonBlockEntityRenderer`, `QFRenderTypes` |
| `client/screen` | 09, 12 | Network selection, link lists, controls, previews and history | `BeamPreview`, `GadgetScreen`, `GadgetScreenModel`, `GadgetScreenRenderer`, `GadgetScreenTheme`, `MaskedEditBox`, `NetworkExample`, `PylonUpgradeScreen`, `ThroughputHistoryWidget` |
| `client/sound` | 07 | Activity and volume envelope | `PylonHumSoundInstance` |
| `client/tutorial` | 09 | Teaching scenes and example assets | `FluxTutorialScenes`, `FluxTutorialScreen`, `GuideEquipment` |
| `data` | 11 | Client assets, server block tags, recipes and loot providers | `QFBlockStateProvider`, `QFBlockTagProvider`, `QFDataGenerator`, `QFItemModelProvider`, `QFLanguageProvider`, `QFLootTableProvider`, `QFRecipeProvider` |
| `energy` | 03, 06 | External intake, internal consumption and excess capacity | `PylonEnergyStorage` |
| `event` | 01, 05 | Interaction and tracking lifecycle, broadcast flush | `GadgetInteractionHandler` |
| `init` | 08, 11 | Registry objects, item components, creative tab, menus and sounds | `QFBlockEntities`, `QFBlocks`, `QFCreativeTab`, `QFDataComponents`, `QFItems`, `QFMenus`, `QFSounds` |
| `integration` | 08, 10 | Machine adapters, server script callbacks and handle validity | `ElectrodynamicsPower`, `GregTechPower`, `MachineInput`, `MachinePower`, `ModernIndustrializationPower`, `PylonActivity`, `PylonHandle`, `PylonKubeEvent`, `PylonKubePlugin`, `PylonScriptApi`, `TieredMachinePower` |
| `item` | 01, 11 | Gadget interactions and upgrade scaling | `QuantumGadgetItem`, `QuantumUpgradeItem`, `UpgradeType` |
| `menu` | 11 | Server menu access and synchronized upgrade readings | `PylonUpgradeMenu` |
| `network` | 05, 07, 09 | Request and reply codecs, dispatch, telemetry and client bridge | `ActionResultS2CPayload`, `ClientPayloadBridge`, `EnergyRateCodec`, `GadgetActionPayload`, `NetworkActionC2SPayload`, `NetworkListSyncS2CPayload`, `NetworkTelemetryPayload`, `OpenPylonPayload`, `PylonSyncPayload`, `PylonTelemetryPayload`, `QFNetworking` |
| `network/data` | 06 | Dimension records, assignment, migration and reverse lookup | `QFNetwork`, `QuantumFluxNetworkManager` |
| `util` | 01, 03, 04, 12 | Face lookup, access utilities, control modes, visual quality and status vocabulary | `BeamRenderQuality`, `BeamStyle`, `ConnectionStatus`, `EnergyHelper`, `GadgetAction`, `PriorityMode`, `QFPasswordUtil`, `QFPasswordVerifier`, `RedstoneMode` |

## Following one change

For an additional redstone mode, the mode definition is in the utilities package. GadgetScreen cycles the enum and sends SET_REDSTONE_MODE (GadgetScreen.java:389–391). PylonHandle accepts a parsed mode separately (PylonHandle.java:102–108). The command path validates the selection, the block entity applies it during the tick and persists it on save, and the client displays the result. The default, saved-value fallback and output-change listener require separate cases. The same change can alter the current pause indicator without changing the previous transfer sample.
