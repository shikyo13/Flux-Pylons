# Flux Pylons 1.3.4 · Engineering guide

> NeoForge 1.3.4, source `85f3145`. This edition covers floor placement and the direct machine adapters. [Source versions](../README.md#engineering-documentation-by-source-version).

[Java source map](Source-map.md) · [Overview and first delivery](Engineering-overview.md) · [Configuration](Operation.md) · [Maintenance](Validation.md)

The NeoForge 1.21.1 source at `85f3145` defines this guide. Java paths start at `src/main/java/com/zerotheabsolute/quantumflux/`. The energy unit is FE. A network ID identifies a group in a dimension. A position identifies a receiver or a pylon only within its level.

## Architecture

The [editable system map](Architecture.drawio) links all twelve detail views. Tab 01 separates air use and block interactions. Tabs 02–04 show time, allocation and the order of receiver decisions. Tabs 05–06 cover command admission, ownership and reload. Tabs 07–09 trace rendering, integration boundaries and client caches. Tabs 10–11 cover script events, registration and upgrade limits. Tab 12 separates reply handling from display refresh and beam eligibility. Each tab has an overview link. Source tooltips identify the controlling method or line range.

## Reading order

| Engineering question | Entry points |
| --- | --- |
| What has to match between a client, server and world? | [Build matrix](Build.md), [version changes](History.md) |
| What does using the gadget change? | [Controls, reach, placement and upgrades](Operation.md) |
| How can a pylon with an empty local buffer supply a machine? | [Server tick, pooled energy, priority and adapters](Power.md) |
| What survives reload and how are duplicate records treated? | [Saved data, indexes and repair](Storage.md) |
| When is a command rejected, accepted or deferred? | [Wire format, authorization, acknowledgements and broadcasts](Protocol.md) |
| Why can displayed throughput differ from a visible beam? | [Status precedence, history, beam budget and sound](Client.md) |
| Which cases can expose a regression? | [Coupled changes and validation scenarios](Validation.md) |

## End-to-end trace

A placement creates a pylon base with storage. Assignment adds the position to a dimension network. Linking records a receiver on one pylon. At the next eligible tick a network member claims shared work, allocates offers and debits reported delivery. Every five ticks balancing can redistribute the remaining stored energy. A full state change can supersede a periodic telemetry update. The client aggregates samples and independently selects beams. The server also dispatches optional script events after accounting.

There is no external database service or separate HTTP application. Persistent records belong to the level and block entities. Client commands and telemetry use NeoForge play payloads. The release unit is a mod archive, with separately installed game and optional provider dependencies.
