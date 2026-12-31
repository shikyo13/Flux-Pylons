# Flux Pylons 1.3.4 · Display and diagnostics

[Protocol](Protocol.md) · [Energy accounting](Power.md) · [Validation](Validation.md)

## From the server to a reading

`client/ClientPacketHandlers.java:20–68` separates full pylon state, network lists, network samples, pylon samples and action results. A response to a command, a new sample and a visible frame can arrive at different times. Each answers a different question.

| Question | Evidence | Limitation |
| --- | --- | --- |
| Is output allowed now? | Server redstone mode and signals at both halves | A past sample can still be positive. |
| Did a receiver accept power? | Per-connection delivery in the completed window | An input capability may misreport acceptance. See [adapter caveat](Power.md). |
| Does the current face accept an offer? | Simulation in `describeConnection` | Simulation does not spend the pylon's buffer. |
| Should the client draw this link? | Visibility, range and selected beam keys | An omitted beam does not stop server delivery. |

## Receiver status precedence

`QuantumPylonBlockEntity.java:545–572` returns at the first decisive condition. This ordering explains why observing a full machine alone is inconclusive.

1. Disabled output wins, followed by the active connection limit, invalid world position, range, chunk availability, air and another pylon.
2. For each external input, record whether its capacity is known and full. Simulate a cycle-sized offer. INPUT_UNAVAILABLE means no face supplied an input. An input that accepts zero in simulation still counts as an input for the remaining checks (`QuantumPylonBlockEntity.java:556–572`).
3. A positive last transfer now wins, even when every input is currently full.
4. With no accepting input, report FULL only when all known inputs are full with positive capacity. Otherwise report NOT_ACCEPTING.
5. An accepting input with no available energy gives NO_POWER. With energy available it gives WAITING.

The receiver HUD in `client/PylonReadout.java:83–135` presents a total and up to three contributing rows. The row limit does not cap the server's connection count.

## History and expiration

`ClientNetworkCache.receiveTelemetry` rejects an older server sample. An equal timestamp can refresh the live snapshot and client timestamp without appending history. A newer sample in the same 20-tick bucket replaces the last history point. Retention is at most 60 points and entries aged 1,200 ticks or more are removed. Peak is recalculated over the retained series. Updating a network refreshes its insertion order, and a ninth cached network evicts the oldest entry (lines 78–104).

A backwards client clock or a gap strictly greater than 60 ticks clears the current snapshot. History access returns an empty list while that snapshot is missing. This is distinct from a live zero measurement and from the pylon's saved all-time peak (106–125).

## Management screen refresh

`client/screen/GadgetScreen.java:677–719` advances status and confirmation timers. Expired unlink and delete confirmations can rebuild the controls. A matching requested selection switches to Overview. In the tick path, a pending join needs both a membership row and matching selection before the form closes and its draft clears. A changed widget signature triggers a rebuild only without a focused text field. Otherwise the screen refreshes dynamic labels. Avoiding a rebuild preserves a current text edit.

A separate reply path can close the join form first. `GadgetScreen.java:1081–1122` retains at most 32 pending requests. The handler removes the request by ID and ignores unknown or evicted IDs. A failed SELECT clears the requested selection. A successful JOIN_PASSWORD_NETWORK clears the form, pending network and password draft immediately and rebuilds controls. This handler does not switch tabs. Initial construction chooses Networks with no selected network, Overview with a network alone, and Pylons with both a network and a position (122–135).

The server selects configurable networks first. The receiving client sorts the transmitted subset by ownership first and numeric ID second, then removes live entries for missing networks and for nonmembers when the access mode is not 1. `GadgetScreenModel.sortedNetworks` returns that cached list. Pylon rows instead sort by distance or position (`ClientNetworkCache.java:67–75`, `GadgetScreenModel.java:28–42`).

The pylon cache has a separate rule. `client/ClientDataCache.java:113–141` ignores telemetry for a missing base. For an existing base it refreshes scalar readings first. Only a matching receiver count permits updates by index, preserving the established order. A count mismatch can therefore leave old receiver rows beside fresh scalar readings.

## Frame and audio budgets

`QFConfig.java:59–84` defaults to HIGH beam quality, a 64-block render distance, 1,536 vertices per frame, four particles per pylon, the overlay enabled and hum volume 0.15. Rendering through blocks defaults off. HIGH consumes 12 vertices per beam, so the budget permits at most 128 at the default quality. MEDIUM uses eight and LOW four. Null or invalid quality names fall back to HIGH (`BeamRenderQuality.java:5–24`, `BeamRenderFrameBudget.java:68`).

`client/renderer/BeamBudgetAllocator.java:22–74` takes the integer quotient of vertex budget and per-beam cost. Empty input, invalid costs or no capacity yield an empty selection. Invalid distances are ignored. Ordering uses the adjusted distance score followed by source and target keys. The frame selector and renderer consume this selection separately from the server's energy loop (`BeamRenderFrameBudget.java:50–149`, `PylonBlockEntityRenderer.java:71–201`).

`client/sound/PylonHumSoundInstance.java:46–60` permits a silent start. Each tick moves activity by one fifth of its remaining difference from the target. Volume multiplies configured gain by activity and the fade fraction. A fade-out stops at zero. The setup, linking and inspection scenes in `client/tutorial/FluxTutorialScenes.java:37–218` demonstrate the interaction sequence. A teaching scene cannot establish live server power or authorization.
