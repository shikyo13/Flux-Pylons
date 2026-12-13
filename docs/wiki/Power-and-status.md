# Power and status readings

Hold an active gadget and look at either half of a pylon to see its current state. An empty pylon can still be supplying machines if they use everything that arrives.

| Pylon status | Meaning |
| --- | --- |
| Transferring | Energy reached linked machines during the latest one-second window. |
| Waiting for power | Machines are linked, but the network has no available power or recent delivery. |
| No linked machines | Add machine links with the gadget. |
| Standby | Power is available, but no recent delivery was observed. Inspect the machine rows. |
| Network buffer | The pylon shares stored energy with the network and has no local machine links. |
| Paused by redstone | The pylon's current redstone rule disables its machine outputs. |

## Inspect a machine

Hold the active Flux Gadget and aim at a linked machine. You can check it without clicking or interrupting its work. The readout lists up to three nearby pylon connections in coordinate order. The total includes all inputs the gadget can see, even when more than three are linked.

| Gadget screen | What it tells you |
| --- | --- |
| Battery bars while aiming at a pylon | How full that pylon’s own buffer is. Read the exact amount beside the meter. |
| Lightning bolt | At least one pylon is delivering energy. Check each row to see which ones are supplying it. |
| Pause bars | Redstone has paused all visible inputs. |
| Full battery while aiming at a machine | The machine reports full storage. Leave it linked and delivery will resume when space opens. |
| Three dots | The connection is waiting for a transfer. |
| Exclamation point | Check the individual rows for a connection problem or different input states. |

For example, two pylons delivering 125 FE/t each supply 250 FE/t together. Pause one and the other can keep running. The pause indicator follows the redstone state immediately. The input reading covers the last 20 game ticks, so it can briefly include energy delivered before the pause.

With the gadget overlay enabled, aiming at a machine or pylon dims unrelated beams. Look away to return them to normal brightness. Pulse and particle effects travel toward the receiving machine during delivery.

## Machine rows

Point at a machine row for its explanation and suggested next step.

| Machine status | What to do |
| --- | --- |
| Full | The exposed receiving storage is full. Run the machine or wait for demand. |
| Input not accepting | The machine has room but rejected energy. Inspect its mode, recipe and side settings. |
| Input unavailable | Enable an external energy input face. |
| Unloaded | Load the machine's chunk through normal play or your pack's chunk-loading system. |
| Out of range | Move the machine closer or restore enough range upgrades. |

Links to unloaded or out-of-range machines remain configured. They resume when the condition clears. Broken target blocks are removed during validation.

## Output and history

FE/t readings average the last 20 ticks. A delivery of one FE during that second appears as **0.05 FE/t**. After pausing output, the reading can briefly include earlier delivery.

The Overview graph retains up to one minute of observed output while a network is selected with an active gadget. The time scale expands as readings arrive. Before the first transfer, the panel explains what to check. Its peak is the highest reading in the past minute. Missing readings leave gaps. Hover over the graph, or focus it with Tab and use Left and Right, to inspect samples.

Network totals include loaded pylons. The loaded/total count also tells you how many registered pylons are currently unavailable.

Bright connection beams indicate recent delivery. Faint beams show powered idle links. Beam visibility can be adjusted in the gadget.

