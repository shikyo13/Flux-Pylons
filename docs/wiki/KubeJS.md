# KubeJS

Flux Pylons works without KubeJS. Recipe and tag edits use the standard KubeJS recipe and tag events. For live pylon controls, install the matching KubeJS build and its dependencies on the server and clients. The bindings below are available in `kubejs/server_scripts/` on NeoForge 1.21.1 and on Forge and Fabric 1.20.1.

## Measure energy delivered to machines

Save this example as `kubejs/server_scripts/workshop.js`. Change `Workshop` to your network name. Connect one machine, give the pylon energy and watch the server log while the machine fills.

```js
FluxPylonEvents.transferred(event => {
  const pylon = event.pylon
  if (pylon.networkName != 'Workshop') return
  console.info(pylon.position + ' delivered ' + event.amount + ' FE')
})
```

The event reports the total FE that receivers accepted from **one pylon** during its last 20-tick measurement window. A pylon that delivered nothing skips the event. Energy shared between network members is excluded. If two networks share a name, filter by `networkId` and dimension.

## Configure a receiver when output turns on

In this example, set the pylon at (12, 64, 8) in the Overworld to require redstone. Put a machine that accepts power at (13, 64, 12). Switch on the signal to give the closest receiver priority and try to link the machine. Turning off the signal pauses local delivery while keeping the link.

```js
FluxPylonEvents.outputChanged(event => {
  if (!event.outputEnabled) return
  const pylon = event.pylon
  const pos = pylon.position
  if (String(pylon.level.dimension) != 'minecraft:overworld') return
  if (pos.x != 12 || pos.y != 64 || pos.z != 8) return
  pylon.setPriority('NEAREST_FIRST')
  pylon.link(13, 64, 12)
})
```

`outputChanged` fires when the redstone rule changes whether this pylon can deliver power. The first tick establishes a baseline. A full machine or an empty buffer does not change the redstone rule. Use `transferred` to measure delivery.

## Look up a pylon

Use a server level and coordinates in that dimension. Either half of a pylon resolves to its base.

```js
function configureWorkshop(level) {
  const p = FluxPylons.find(level, 12, 64, 8)
  if (p == null) return
  p.setRedstoneMode('WHEN_POWERED')
  p.setPriority('NEAREST_FIRST')
}
```

Call this function from a server event when the chunk is loaded. `find` returns null if the pylon is absent or the chunk is unloaded. `FluxPylons.get(level, x, y, z)` throws in those cases. Neither call loads a chunk. Look up a fresh handle after a chunk unload, block replacement or world change.

Scripts run with server authority. They can change other players’ pylons, so check permissions before using player input. Changes made through the setters and link methods save with the pylon and appear in the gadget. Removing a script leaves the saved settings in place.

| Property or method | Meaning |
|---|---|
| `position`, `level` | Base position and server level |
| `energy`, `capacity` | Local stored FE and configured buffer capacity including upgrades |
| `availableEnergy` | FE available from loaded network members, including this pylon. Read it once per network to avoid double counting. |
| `networkId`, `networkName` | Network UUID as a string and display name. Both are empty for an unassigned pylon. |
| `loadedPylons` | Snapshot of loaded members in this dimension, including this pylon. An unassigned pylon returns only itself. |
| `throughput`, `transferLimit` | Last 20-tick average and local transfer limit in FE/t |
| `outputEnabled` | Whether redstone permits output |
| `priority`, `setPriority(value)` | `EQUAL`, `ROUND_ROBIN` or `NEAREST_FIRST` |
| `redstoneMode`, `setRedstoneMode(value)` | `IGNORE`, `WHEN_POWERED` or `WHEN_UNPOWERED` |
| `range`, `connectionLimit`, `connectionCount` | Effective range in blocks, link limit and current link count |
| `receivers` | Snapshot of linked block positions in link order |
| `receiverStatus(x, y, z)` | Server status such as `TRANSFERRING`, `FULL`, `PAUSED` or `UNLOADED`. An unlinked position returns `UNAVAILABLE`. |
| `link(x, y, z)` | True only for a new link to a loaded receiver that passes the normal pylon checks |
| `unlink(x, y, z)` | True only when an existing link was removed |

Mode names are case insensitive. An unknown mode throws and leaves the previous setting intact. Power remains subject to the normal transfer limits and receiver capacity.

## Java integrations

All five Flux Pylons builds expose the same pylon controls to server-side Java integrations. On the server thread, use `new com.zerotheabsolute.quantumflux.integration.PylonScriptApi().find(level, x, y, z)`. Check for a null result before using the returned `PylonHandle`. For example, `handle.getAvailableEnergy()` reads the loaded network total and `handle.getReceivers()` lists links on that pylon. These calls work without KubeJS.
