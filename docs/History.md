# Flux Pylons · Source history

[Build matrix](Build.md) · [Change and validation guide](Validation.md)

The selected implementation is `85f3145`. The reference points below are commits on its history. They identify changes in the source, independently of package availability.

| Commit | Change | Maintenance consequence |
| --- | --- | --- |
| `28d46a3` | Release links for 1.3.3 | Older release links do not establish support for later adapters. |
| `7c2c1e6` | Discord support link | A support URL change has no bearing on power compatibility. |
| `8cdf396` | Optional support links in guides and settings | Documentation and in-game settings can expose separate links. |
| `7753821` | Direct Modern Industrialization support | Loader detection and energy conversion become relevant alongside standard FE inputs. |
| `394c8b9` | Receiver status for machines kept full by a pylon | A positive last transfer takes precedence over current fullness after input discovery. |
| `85f3145` | GregTech and Electrodynamics support | Acceptance units, simulated versus actual delivery, and API compatibility require separate checks. |

## Reasons preserved in source

- One network work claim prevents multiple loaded members from spending the same tick's transfer budget. See `QuantumPylonBlockEntity.java:119–126` and `QuantumFluxNetworkManager.java:276–285`.
- The machine scan queries external faces because internal access may bypass side settings. See `QuantumPylonBlockEntity.java:391–404`.
- Out-of-range and temporarily disabled links survive validation so restoring range or input can resume delivery. See `QuantumPylonBlockEntity.java:181–206`.
- Script listeners run after traversal because they can change links. See `QuantumPylonBlockEntity.java:171–173`.

The namespace remains `quantumflux`. The product name, a registry identifier, a source revision and a released artifact are distinct identifiers.
