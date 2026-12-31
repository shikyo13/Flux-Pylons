# Flux Pylons 1.3.4 · Change and validation guide

[Build and dependencies](Build.md) · [Power](Power.md) · [Storage](Storage.md) · [Protocol](Protocol.md)

## Change impact

| Change | Primary source | Coupled behavior | Verification |
| --- | --- | --- | --- |
| Transfer interval or ceiling | `QFConfig.java:23–38`, `QuantumPylonBlockEntity.java:286–305` | Integer cap, shared versus local offers, 20-tick average | Same input for a full window at intervals 1 and 5. Compare total accepted energy, not one offer. |
| Receiver priority | `QuantumPylonBlockEntity.java:309–404` | Saved rotating index, effective prefix, nearest-order cache and per-link telemetry | A refusing first target, accepting second target and changed link identity at unchanged count. |
| Membership | `QuantumFluxNetworkManager.java:208–247,308–336` | Position ownership, local UUID, presentation and permission checks | Transfer between networks including a full destination and loss of access to the original. |
| Wire format | `QFNetworking.java:72–96` and the matching payload codec | Both endpoints, request correlation, list filtering, readouts | Unknown action, repeated request, stale sample, same-bucket sample and clock rollback. |
| Beam effects | `BeamBudgetAllocator.java:22–74`, `BeamRenderFrameBudget.java:50–149` | Vertex budget, retention score, visibility and optional effects | Compare a zero budget and a normal budget under identical server load. Delivery must be independent. |
| Upgrade scaling | `UpgradeType.java:8–17`, `QuantumPylonBlockEntity.java:729–766` | Buffer overfill, link count, range, menu and save reload | Shrink capacity below stored energy. Confirm no new intake until energy drains. |
| Adapter | `MachinePower.java:28–58` and the relevant input implementation | External faces, native units, simulation, linkage failures | Exercise absent provider, rejecting receiver, positive partial acceptance and different simulated and actual acceptance. |

## Diagnostic cases

These are reproducible acceptance cases. They do not certify that a game session or migration succeeded.

1. **Conservation.** Two loaded pylons, known starting balances, no concurrent input, one receiver. Compare the combined balance change against actual machine gain before and after the five-tick rebalance. A Voltaic difference warrants comparison with the simulated return.
2. **Membership and chunk state.** Unload a linked receiver, then reload it unchanged. Its link should remain. Replace it with air while loaded. The next 20-tick validation should remove it. A stale pylon in dimension data exercises a separate manager repair branch.
3. **Measurement.** Transfer one FE in a complete 20-tick window. The decoded rate should be 0.05 FE/t. A second sample in the same bucket should replace the point. An older sample must not move the chart backwards.
4. **Recovery.** On a disposable world copy, compare network UUIDs, membership and energy before and after reload. Cover duplicate positions separately from invalid records and check the actual core dependency before relying on automatic repair.
5. **Interaction.** Compare eight blocks from the target center with slightly farther away. Check a spectator, a world protection veto, loss of network permission, a removed source and a cross-dimension linking session.
6. **Script lifetime.** Replace a loaded pylon at the same coordinates, then compare a retained handle with a newly resolved handle. The stale handle should reject the replacement.
