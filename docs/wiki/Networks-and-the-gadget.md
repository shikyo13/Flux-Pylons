# Networks and the gadget

Switch the gadget on with sneak-right-click in the air. Right-click the air to open it.

| Tab | What it does |
| --- | --- |
| Networks | Create or select a network and check your access and its pylon count. |
| Overview | See loaded storage, output and recent output history. |
| Pylons | Inspect registered pylons, including remote or unloaded positions. |
| Members | Let the owner manage who can configure the network. |
| Settings | Set the name, color, beam appearance and access options. |

## Shared power

Loaded pylons on a network share their stored FE within one dimension. A pylon beside your generator can supply the network without having local machine links. Other pylons draw from that shared pool to feed their linked machines.

Each pylon keeps its own output limit and delivery priority. Pylons do not generate energy or keep chunks loaded. Power stored in an unloaded pylon becomes available again when its chunk loads.

## Reading the beams

Open **Settings → Beams** to compare the three styles in the network color. The examples show an active transfer. Choose a style to apply it to the network, or hide the beams while keeping delivery active.

In Pulse mode, highlights travel from the pylon toward a machine receiving energy. A faint line means the pylon has power and the link is idle. Check output in Overview to see the actual delivery rate. The network can still supply machines when beam rendering is disabled.

## Playing with friends

The owner chooses an access mode under **Settings → Access**.

- **Private** keeps access to the owner and members.
- **Public** lets guests view the network. Only members and the owner can edit pylons.
- **Password** lets players join as members. Enter the password and press **Set** before sharing it.

To grant access to one player, open **Members**, enter their Minecraft name and choose **Add**. Removing them revokes membership. If they know a shared password, change it to prevent them from rejoining.

The gadget can show remote pylon information, but changing a pylon or its links still requires you to be nearby and have permission. Spawn protection and claim rules can prevent an action.

## Removing a link

In **Pylons**, select the pylon and then the machine. Check the coordinates on the **Unlink** button before confirming. Choose **Cancel** or press Escape to keep the link. The prompt also closes on its own after eight seconds.

## Delivery priority

- **Equal:** share output among accepting machines.
- **Round-robin:** rotate the delivery order.
- **Nearest-first:** favor nearby targets.

A full machine's unused share can go to other accepting machines. Energy that no machine can accept stays in storage.

## Redstone

Open a nearby pylon's controls and cycle **Redstone** between **Ignored**, **Signal required** and **Signal pauses**. A signal at either half controls that pylon's machine outputs.

Pausing machine outputs still allows FE input and shared storage. Other loaded pylons can continue working.

