# Flux Pylons 1.3.4 · Power delivery and scripts

[Overview](Engineering-overview.md) · [World data](Storage.md) · [Validation](Validation.md)

## Tick ordering

`blockentity/QuantumPylonBlockEntity.java:92–175` drives the server tick. All intervals are game ticks. An overloaded server can stretch the same count over a longer real duration.

1. Sample redstone output, remember the state and queue synchronization on change. The first sample establishes a baseline. Recalculate storage if nominal capacity differs from the upgraded limit.
2. Every 60 ticks reconcile membership with the dimension manager. Every 20 ticks validate receiver links.
3. On a distribution tick, an unassigned or unrecognized member spends locally. A recognized member enters the shared path on a distribution tick or a multiple of five. `claimNetworkWork` grants the first valid caller per UUID and game tick. Later members still perform their own local state and telemetry work.
4. The coordinator distributes when due, then balances on multiples of five. On multiples of 60 a separate dimension-wide validation claim prevents repeated stale-node scans. Both claim records are transient (`QuantumFluxNetworkManager.java:279–301`).
5. Update the active state on both halves. Every 20 ticks snapshot delivered energy, divide by 20.0, update peak, reset the accumulator and roll each connection. A queued full update replaces the telemetry-only send.
6. Emit script activity after iteration and accounting. This lets listeners change links without invalidating the traversal in progress. A positive completed delivery window or a sampled output transition can trigger dispatch.

## One pool, two allocation levels

The loaded sibling list requires the same network UUID and a live block entity. It is sorted by position. Every sibling contributes its available storage. Only enabled pylons with links receive an output budget. The per-cycle limit is the effective per-tick limit times `tickInterval`, capped at `Integer.MAX_VALUE`. This is a ceiling on delivery attempts, not new energy.

`distributeNetworkEnergy` sends the pool and per-member limits to `FairEnergyDistributor.distribute`. A callback offers a share to one pylon's links. Only the returned delivery amount is debited, walking donors in sorted order and advancing past depleted storage. The manager advances its distribution cursor only on positive transfer. `balanceNetworkEnergy` separately uses `ProportionalEnergyAllocator` and the current storage capacities. Balancing alone does not record a machine transfer (`QuantumPylonBlockEntity.java:214–305`).

**Example.** A donor with 600 FE and no links shares with an empty output pylon. If that pylon's only receiver accepts 125 FE, the pool retains 475 FE before balancing, assuming no concurrent input. The delivery contributes 6.25 FE/t to a 20-tick window with no other deliveries. A paused donor can still contribute its buffer.

| Local policy | Candidate ordering and accounting |
| --- | --- |
| EQUAL | The shared equal distributor uses the active connection count and rotating index. Each callback reports the amount sent. The result supplies the next index. |
| ROUND_ROBIN | Start at the rotating index modulo the active count. Offer the remaining budget to successive links, at most one pass. Advance on rejection too. |
| NEAREST_FIRST | The cached order reflects the active prefix and its connection identities. Visit by distance while energy remains. |

The active prefix is bounded by the effective connection limit. The nearest-order cache also needs invalidation on reload even if the number of links is unchanged. See `QuantumPylonBlockEntity.java:309–388,633–645`.

### Equal shares and refusal

In the inspected ZeroMods Core source, `FairEnergyDistributor.java:22–74` starts in cursor order with `floorMod(cursor, count)`. Each round splits remaining FE into an integer quotient plus one extra unit for the earliest remainder positions. It subtracts the bounded amount sent. Only receivers taking their entire offer remain in the active group for another split. A zero offer can therefore leave a receiver eligible. A rejected or partly accepted share is available to the next round. A round with no progress and no reduction in the active group stops.

A final pass from the original start offers the pooled remainder once per receiver, including earlier refusers. This accommodates inputs that require a whole native unit. With an even successful split the next start advances one position. A positive send in a remainder position, or on that final pass, moves it past that recipient. If nobody accepts any FE in equal mode the original cursor is returned unchanged. With no recipients or a nonpositive budget it returns immediately.

For example, with 9 FE and three receivers, one refusing and two accepting their full share, the first pass delivers 0, 3 and 3. The two remaining receivers split the last 3 as 2 and 1. Final delivery is 0, 5 and 4, with the next cursor after the recipient of the extra unit. This describes the inspected dependency source. The build range permits other core versions.

## Machine input

`pushEnergyToBlock` checks range and receiver eligibility, then looks up external faces. It skips a missing input or the immediately preceding equal storage. A positive return ends the face scan, even if partial. Returned amounts are clamped to the offer (391–404). `util/EnergyHelper.java:18–40` consults the standard capability first. Its absence allows the optional machine lookup. A present storage that cannot receive fails the receive check.

`integration/MachinePower.java:28–58` registers available providers in Modern Industrialization, GregTech and Voltaic order. The first non-null input wins. A linkage error removes that provider and permits later providers. Tiered Modern Industrialization insertion pushes a scoped transfer context even for a full idle machine (`TieredMachinePower.java:16–30`).

**Accounting caveat.** `ElectrodynamicsPower.java:27–34` uses the receiver voltage, substituting 120 for ANY_VOLTAGE. It simulates, calls the real receive for a positive result when requested, and returns the simulated count. A smaller real acceptance is invisible to the caller. A discrepancy between buffer debit and machine gain needs a receiver-side measurement.

## Server scripting

The mod can operate without KubeJS. The optional integration exposes measurements and mutation through `PylonHandle`. A previously acquired handle checks that its target still exists in the same loaded level position and has not been replaced. Stale use throws `IllegalStateException`. The `FluxPylons` binding exists for server scripts. `find` returns null when no base is loaded and also tries the block below a loaded top half. `get` throws on absence. Off-thread lookup throws before scanning. The transfer listener runs before the output-change listener. Removal in the transfer callback suppresses the second event (`PylonScriptApi.java:9–36`, `PylonKubePlugin.java:13–31`). A script must reacquire the current object after unload or replacement. A script link calls the block entity's admission method directly. The player's held-item path is separate (`integration/PylonHandle.java:26–39,82–108`).

The `transferred` event reports the completed amount for one pylon. A zero window does not itself signal a transfer. `outputChanged` reports an output transition. Filtering on display name alone can combine distinct networks. Per-network accounting needs dimension and UUID. See `integration/PylonActivity.java:17–30` and `docs/wiki/KubeJS.md` in the source revision.
