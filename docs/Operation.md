# Flux Pylons 1.3.4 · Operation

[Overview](../README.md) · [Power delivery](Power.md) · [Client behavior](Client.md)

## First connection

Two relationships are independent. A pylon can belong to a dimension-local network, and it can have outgoing machine links. Membership makes its buffer available to loaded siblings. An outgoing link authorizes a delivery attempt to one block position. A standalone pylon can spend its own buffer locally.

| Input | Starting state | Result |
| --- | --- | --- |
| Sneak and use in air | Either gadget state | The toggle runs before the inactive and linking checks. |
| Use in air | Inactive | The item passes the interaction through. |
| Use in air | Active with a linking session | The server removes `LINKING_DATA`. Existing receiver links remain. |
| Use in air | Active without a linking session | The client opens the management screen. |
| Sneak and use a pylon | Active and authorized | A linking session identifies the source position and dimension. |
| Use a machine during linking | Source is available and configurable | Ordinary use attempts to add a receiver. Sneaking attempts to remove it. |

The item owns these decisions in `item/QuantumGadgetItem.java:40–135,142–242,320–441`. Ordinary pylon use requires a selected network in the current dimension, a loaded base within reach and permission to configure both current and destination networks. If the assignment already matches, a server player can open the controller immediately. A successful reassignment copies the network color, style and visibility, queues a list broadcast and opens the controller (`QuantumGadgetItem.java:144–192`). The top half resolves to the base. Placement, survival, destruction and block entity ownership are in `block/QuantumPylonBlock.java:107–218`.

### Link admission

The server checks the linking dimension, availability of the source and target chunks, and reach to the clicked block. The reach calculation uses the block center, requires a living nonspectator and permits squared distance at most 64. That eight-block interaction radius is distinct from the pylon's transfer range. The manager checks agreement between the source's network UUID and its position index before delegating configuration rights (`QuantumFluxNetworkManager.java:308–313`).

`QuantumPylonBlockEntity.tryLink` rejects a missing level, either half of the same pylon, exhausted connection capacity, an out-of-range target, an ineligible receiver, absent input or a duplicate position. Success captures position and display name, marks the block changed and queues synchronization (lines 411–427). Validation every 20 ticks skips unloaded targets and removes loaded air. A temporarily unavailable input or reduced range can leave a saved link inactive (181–207).

## Configuration and upgrades

| Server setting | Default | Allowed range | At four upgrades with defaults |
| --- | ---: | ---: | ---: |
| `defaultRange` | 16 | 1–256 | 32 blocks |
| `maxConnections` | 20 | 1–128 | 28 receivers |
| `maxTransferPerTick` | 10,000 | 100–2,147,483,647 | 30,000 FE/t |
| `pylonBufferSize` | 100,000 | 1,000–2,147,483,647 | 1,600,000 FE |
| `tickInterval` | 1 | 1–20 | No upgrade multiplier |

`QFConfig.java:23–38` supplies the base values. `item/UpgradeType.java:8–17` adds four range units or two links per level, scales transfer by `(2 + level) / 2` with integer arithmetic, and shifts the base buffer left by the level. Range saturates at 256 and receiver count at 128. Multiplication precedes integer division for throughput. The throughput and buffer limits saturate at 2,147,483,647. Buffer-upgrade removal requires stored energy at or below the base capacity, even if a smaller remaining upgrade could otherwise hold more (`QuantumPylonBlockEntity.java:749–766`).

## Diagnosis

| Symptom | First distinction | Next check |
| --- | --- | --- |
| Lit with an empty buffer | Current or previous output can keep both halves active. | Compare received FE with the previous 20-tick rate. |
| Machine full but marked transferring | Recent nonzero delivery outranks the instantaneous simulation result. | Inspect the next completed window. |
| Output paused | Unless the mode is IGNORE, signals at either half feed the redstone rule. | Check the rule and both halves before changing links. |
| Missing beam while power flows | Visibility, range and frame budget affect selection. | Compare server throughput with [client selection](Client.md). |
| Link survives a range reduction | Validation retains the link. | Restore range or move and relink the target. |

Source paths for these distinctions are `QuantumPylonBlockEntity.java:135–166,545–572,742–747` and `client/renderer/BeamRenderFrameBudget.java:50–149`.
