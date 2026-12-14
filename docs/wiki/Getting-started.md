# Getting started

You'll need a Flux Pylon, a Flux Gadget, a generator or energy cell from another mod, and a machine that accepts energy.

On Fabric, install [Fabric API](https://modrinth.com/mod/fabric-api) and [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port). Use generators and machines compatible with Team Reborn's Energy API, such as Tech Reborn. The Energy API itself is bundled with Flux Pylons.

1. Place the pylon and supply energy to any face. A short cable from your power source to the pylon works.
2. Hold the gadget and sneak-right-click in the air to switch it on.
3. Right-click in the air to open the gadget. Create a network or select an existing one. Creating a network also selects it.
4. Right-click either half of the pylon with the active gadget to assign it to that network and open its controls.
5. Sneak-right-click the pylon to start linking. Right-click a nearby machine to connect it.
6. Right-click the air to leave linking mode.

The machine needs at least one enabled external energy input. The pylon delivers energy wirelessly and leaves that face available for other connections.

With default settings, each pylon reaches 16 blocks and supports 20 machine links. Add [upgrades](Upgrades.md) when you need more range or capacity.

## Remove a link

Enter linking mode from the pylon, then sneak-right-click the machine. Removing a link leaves the machine in place.

## Add a second pylon

Assign it to the same network and link its nearby machines. Loaded pylons on the same network share stored power within the same dimension. You do not need to link pylons to one another as machines.

## Animated guide

Open the Flux Gadget and press **?**. The guide uses examples. Following a lesson leaves your inventory and network unchanged.

| Where you press **?** | What the guide shows |
| --- | --- |
| Networks | Power a furnace, switch on the gadget and assign your first pylon. |
| Overview | Read past output and tell a missing sample from a zero reading. |
| Pylons | Check a machine's coordinates, cancel an unlink and remove one link without disturbing another. |
| Settings → General or Beams | Change the network color and compare beam styles during delivery and at rest. |
| Settings → Access | Choose who can see or join a network. |
| Members | Grant and revoke permission to edit pylons. |

For the first five chapters, start from **Networks**. Choose **Linking**, **Power**, **Status** or **Upgrades** to skip straight to a topic. Use **Next lesson** after **Upgrades** to reach the five chapters about network controls.

Press **Space** to pause or resume and **R** to replay. Drag the timeline to pause at a step. Left and Right change chapters, or move five seconds when the timeline has keyboard focus. **Done** returns to the gadget.

![A generator powers a pylon, which sends energy wirelessly to a furnace](https://raw.githubusercontent.com/shikyo13/Flux-Pylons/main/docs/images/guide-setup.png)
