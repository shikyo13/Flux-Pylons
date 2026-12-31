# Flux Pylons 1.3.4

Flux Pylons moves energy from externally supplied pylons to nearby machines. A **network** shares energy between loaded pylons in one dimension. A **link** selects a machine for one pylon. A pylon with no links can still supply the network. An empty local buffer can still power machines. No generator or chunk loader is included.

The reference here is NeoForge 1.21.1 source `85f3145`. The [build matrix](Build.md) gives its exact runtime and dependency boundaries. Hosted main `7c2c1e6` describes release 1.3.3. The display name changed, but `quantumflux` remains the registry and settings namespace. Changing that ID would break existing references.

## First delivery

1. Matching game, loader and mod builds belong on the client and server. The NeoForge build bundles ZeroMods Core and prefers version 0.1.6.
2. A pylon occupies two vertical blocks. Energy enters through the base. A full buffer confirms supply. A lit pylon can also indicate recent output.
3. Sneak-right-click in air activates the Flux Gadget. Right-click in air opens Networks. Creation or selection establishes a network and dimension on the gadget.
4. Right-click on the pylon assigns it. Sneak-right-click on the pylon starts linking. Right-click on a nearby machine with a compatible external input adds a link. Another machine can follow. Right-click in air ends the session and leaves the links intact.
5. The active gadget over a receiver shows the total and up to three source rows. Delivery of one unit in twenty game ticks reads 0.05 per tick. The displayed rate is a recent measurement. A current pause can coexist with a positive reading.

Source anchors are `QuantumPylonBlock.java:76-135,192-218`, `QuantumGadgetItem.java:40-135,142-235,320-418`, `QuantumPylonBlockEntity.java:92-174` and `PylonReadout.java:88-135`. This build reports FE.

## Runtime ownership

The server owns block entities, network membership and accepted energy. The gadget holds selection and an optional linking session. The client owns bounded caches, charts and visuals. Scripts installed by the server can persist changes without a player's gadget. ZeroMods Core owns graph operations, allocation primitives, the shared theme and tutorial host. The mod owns placement, permission events, machine discovery, allocation budgets, persistence and packet formats.

A machine that appears full may still receive power every tick. A redstone pause suppresses local output but leaves the buffer and membership intact. Hiding a beam changes presentation only. Two faults deserve attention before migration of valuable worlds. A stale or duplicate network position can interrupt repair. The Voltaic adapter can report the simulation as actual delivery.

## Reading order

1. [Controls, settings and recovery](Operation.md) for placement, membership, upgrades and common symptoms.
2. [Delivery and scripts](Power.md) for tick order, pooled budgets, conversion and receiver status.
3. [World data](Storage.md) and [protocol](Protocol.md) for durable identity, authority, commands and replies.
4. [Client](Client.md) for displayed history, teaching scenes, rendering and audio.
5. [Build](Build.md), [version history](History.md) and [validation](Validation.md) for compatible checkouts and change impact.

The [document index](Navigation.md) maps engineering questions to source paths and maintenance references. These are source observations. No build, migration, client session or server trial establishes runtime compatibility here.
