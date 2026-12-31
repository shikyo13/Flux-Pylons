# Flux Pylons 1.3.4 · Client and server protocol

[Overview](Engineering-overview.md) · [Operation](Operation.md) · [World state](Storage.md)

## Message boundary

`network/QFNetworking.java:72–96` registers protocol version `3`. The two server-bound messages are commands. The six client-bound messages distinguish authoritative state from a reply to one request.

| Message | Direction | Responsibility |
| --- | --- | --- |
| `GadgetActionPayload` | Client to server | Priority, one or all unlinks, upgrade menu and redstone mode on a pylon. |
| `NetworkActionC2SPayload` | Client to server | Network creation, deletion, presentation, membership, selection and pylon assignment. |
| `ActionResultS2CPayload` | Server to client | Only a positive request ID produces a result packet. Even an error is silent for a nonpositive ID (`QFNetworking.java:708–711`). |
| `OpenPylonPayload` | Server to client | Opens the pylon controller. |
| `PylonSyncPayload` | Server to client | Full pylon state and link details. |
| `PylonTelemetryPayload` | Server to client | Periodic measurements when a full update is unnecessary. |
| `NetworkListSyncS2CPayload` | Server to client | List filtered and ordered for this player. |
| `NetworkTelemetryPayload` | Server to client | Measurements associated with the selected network. |

The network command encodes the action ordinal as a VarInt, UUID, UTF string bounded at 64, 32-bit color, block position and request ID as a VarInt. Decoding uses the same order. An ordinal outside the action table maps to INVALID. The string's meaning depends on the action. It can carry a join credential. It must stay out of ordinary request logs. The transport field size is separate from the 32-character network name limit (`NetworkActionC2SPayload.java:16–45,99–126`, `QuantumFluxNetworkManager.java:31`).

## Decision order

1. The handler schedules work and requires a server player. The player must be alive and outside spectator mode. The general action window is checked before looking for an active gadget. Rejected gadget attempts can therefore consume general admission capacity (`QFNetworking.java:114–138,189–209,619–621`).
2. For a local target, `validateLocalPosition` rejects a missing position, world height or border violation, unloaded chunk, distance greater than eight blocks from center, missing build or interaction rights, or a veto by the right-click hook. These checks do not load a missing chunk (572–595).
3. The manager compares the block entity's network UUID and reverse index. Unassigned matching null values allow configuration at this layer. World interaction checks still apply. Network permissions distinguish discovery, use, configuration and ownership (`network/data/QFNetwork.java:78–86`).
4. Reassignment checks the destination, access to the existing network and the destination's pylon cap before removing the previous membership. The new position and reverse index update together in the successful path. The manager marks its saved data dirty (`QuantumFluxNetworkManager.java:208–228`).
5. Results distinguish applied, no change, not found, not allowed and limit reached. A reply is separate from the next list refresh. List preparation reconciles the held selection, sorts configurable networks first, then numeric ID, and applies the wire limit. Opening a controller can send the list immediately (182–187). The client reorders the transmitted subset by owner status then numeric ID (`ClientNetworkCache.java:67–74`). Pending broadcasts coalesce by dimension. The flush defers intervals shorter than five forward ticks (`QFNetworking.java:527–535,708–729,769–789`).

### Network discovery and order

The list is per player. The owner and members can configure a network. Public networks permit use, and password networks are discoverable even before the player joins. A private network outside the player's ownership and membership is omitted. These properties map to `QFNetwork.java:58–61,80–83`, `QuantumFluxNetworkManager.java:397–401` and the inspected core's `ManagedNetwork.java:44–48`.

The server sorts configurable networks first, then ascending numeric ID, then truncates to at most 256 rows. The limit is `NetworkListSyncS2CPayload.MAX_SYNCED_NETWORKS`, bound to the dimension cap (`NetworkListSyncS2CPayload.java:21,45,72`, `QuantumFluxNetworkManager.java:33`, `QFNetworking.java:715–723`). This can exclude lower-priority rows from an oversized legacy save. The client reorders only the received subset. It cannot restore a row the server omitted.

## Time windows

`QFNetworking.java:45–52,650–705` defines a general allowance of 40 in 20 ticks and a password allowance of five in 200 ticks. Deletion, renaming, recoloring, beam-style changes, visibility toggles and access-mode changes apply two four-in-20 limits, first to the player/network pair and then to the network. Local gadget edits and pylon assignment or unassignment do not use this shared guard (138–172,228–322,401,420–477). The pair counter increments before the network check. A network-level refusal can therefore consume a per-player slot. Each window resets on elapsed interval or backwards game time. The rate maps bound retained keys at 2,048.

## Compatibility checks

A new action changes both codec and dispatcher. Reordering ordinal values can change the meaning of an existing number. A new delivery metric also involves the telemetry packet, client cache, readout and history chart. `EnergyRateCodec.java:6–17` clamps finite rates to the nonnegative integer range, maps nonfinite inputs to zero and rounds rate times 20 into a VarLong. Readback clamps the sample and divides by 20.0. The smallest positive encoded step is 0.05 FE/t.
