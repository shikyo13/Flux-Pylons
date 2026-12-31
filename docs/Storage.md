# Flux Pylons 1.3.4 · World state and compatibility

[Power accounting](Power.md) · [Client protocol](Protocol.md) · [Migration checks](Validation.md)

## Three kinds of identity

| Record | Durable fields | Authority |
| --- | --- | --- |
| Dimension data | `quantumflux_networks`, `networks`, `nextNumericId`, `overflowMigrationVersion` | `QuantumFluxNetworkManager.get`, `save` and `load` select level storage and reconstruct the position index. |
| Network | UUID, numeric ID, owner, members, presentation, access settings and pylon positions | `QFNetwork` wraps the shared core graph. The UUID keeps identity independent of a display name. |
| Pylon base | Energy, upgrades, optional network ID, beam settings, priority, redstone, peak, rotating index and connection records | `QuantumPylonBlockEntity.saveAdditional` and `loadAdditional` own block state. Receiver positions are separate from network membership. |

The manager admits at most 32 networks per owner and 256 per dimension on creation, with 64 members and 256 pylons per network. The position-to-network index, tick claims, next distribution cursor and validation tick live in memory. The pylon's own rotation index is durable. See `network/data/QuantumFluxNetworkManager.java:28–87,441–508` and `network/data/QFNetwork.java:28–52,78–121`.

## Reload order

1. The manager initializes the next numeric ID to at least one. It skips records that throw during network decoding and drops duplicate UUIDs or numeric IDs. The next ID advances past the highest usable ID where representable.
2. Position ownership is reconstructed in persisted order. A repeated position attempts removal from the later network. There is a compatibility risk described below.
3. A pre-version-1 overflow save with more than 256 networks sorts by numeric ID and makes the overflow private. The networks remain present. The manager marks the change dirty.
4. A pylon restores upgrades before constructing storage. It reads `Energy` and recomputes effective nominal capacity instead of trusting the saved `MaxEnergy` field. Storage can temporarily hold more than its nominal limit. While at or above that limit it accepts zero new FE. External extraction returns zero. Internal consumption can still drain the balance (`energy/PylonEnergyStorage.java:27–74`).
5. The block sanitizes beam color, style, glow and pulse values, priority and redstone modes. Nonfinite peak becomes zero. A zero UUID becomes absent. Link reload resets nearest ordering, skips the base and top positions and duplicate targets, and caps retained connections at 128. The effective active limit can be lower (`QuantumPylonBlockEntity.java:580–646`, `network/PylonSyncPayload.java:46`).
6. Every 60 ticks the manager's reverse lookup corrects local membership. An uninitialized legacy network can acquire presentation from a pylon. Network color, style and beam visibility then apply locally (`QuantumPylonBlockEntity.java:809–821`).

## Repair boundary

`QuantumFluxNetworkManager.validatePylons` skips unloaded positions. When a loaded position lacks a pylon it calls `Iterator.remove`. The duplicate-owner branch of `load` does the same. `QFNetwork.getPylonPositions` delegates to `ManagedNetwork.nodes()`. The core source at `ce0d36d` exposes an unmodifiable set through that method (`ManagedNetwork.java:22,35`). With that implementation, iterator removal can throw before the intended repair finishes. The guarded network decode does not enclose the later duplicate-removal loop. See manager lines 320–336 and 462–482.

Migration checks therefore need a disposable world copy, the exact resolved core artifact, and independent cases for an unloaded chunk, a loaded missing pylon and a position repeated in two networks. A successful load with clean data does not exercise the repair branches.
