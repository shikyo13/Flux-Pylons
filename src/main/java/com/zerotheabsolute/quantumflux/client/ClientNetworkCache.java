package com.zerotheabsolute.quantumflux.client;

import com.zerotheabsolute.quantumflux.network.NetworkListSyncS2CPayload;
import com.zerotheabsolute.quantumflux.network.NetworkTelemetryPayload;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side cache of network summaries received from the server.
 * Read by the gadget screen to display network list.
 */
public final class ClientNetworkCache {

    private static List<NetworkListSyncS2CPayload.NetworkSummary> networks = Collections.emptyList();
    private static final int MAX_CACHED_NETWORKS = 8;
    private static final int HISTORY_SAMPLES = 60;
    private static final Map<UUID, LiveNetwork> LIVE = new LinkedHashMap<>();

    public record HistoryPoint(long sampleTick, double throughput) {}

    /** One immutable summary per server update, shared by the overview and pylon rows. */
    public record Totals(long energy, long capacity, double throughput, int connections,
                         int loadedPylons, int enabledLinks, int totalPylons) {
        static Totals from(NetworkTelemetryPayload payload) {
            long stored = 0, capacity = 0, sent = 0;
            int loaded = 0, links = 0, enabled = 0;
            for (var pylon : payload.pylons()) {
                if (!pylon.loaded()) continue;
                loaded++;
                stored += pylon.energy();
                capacity += pylon.capacity();
                sent += Math.round(pylon.throughput() * 20);
                links += pylon.connections();
                if (pylon.outputEnabled()) enabled += pylon.connections();
            }
            return new Totals(stored, capacity, sent / 20.0, links, loaded, enabled, payload.pylons().size());
        }

        public PylonStatus status() {
            if (connections > 0 && enabledLinks == 0) return PylonStatus.PAUSED;
            return PylonStatus.of(energy, throughput, connections);
        }
    }

    public static Totals totals(UUID networkId) {
        LiveNetwork data = LIVE.get(networkId);
        return data == null || data.snapshot == null ? null : data.totals;
    }

    private static final class LiveNetwork {
        Totals totals;
        NetworkTelemetryPayload snapshot;
        List<HistoryPoint> samples = List.of();
        double peak;
        long lastClientTick;
        long latestSample = Long.MIN_VALUE;
        final ArrayDeque<HistoryPoint> history = new ArrayDeque<>();
    }

    private ClientNetworkCache() {}

    public static void receive(List<NetworkListSyncS2CPayload.NetworkSummary> incoming) {
        var ordered = new java.util.ArrayList<>(incoming);
        ordered.sort(java.util.Comparator.comparing(NetworkListSyncS2CPayload.NetworkSummary::isOwner).reversed()
                .thenComparingInt(NetworkListSyncS2CPayload.NetworkSummary::numericId));
        networks = List.copyOf(ordered);
        LIVE.keySet().removeIf(id -> {
            var network = getNetwork(id);
            return network == null || (!network.isMember() && network.accessMode() != 1);
        });
    }

    public static void receiveTelemetry(NetworkTelemetryPayload payload, long clientTick) {
        LiveNetwork data = LIVE.computeIfAbsent(payload.networkId(), ignored -> new LiveNetwork());
        if (payload.sampleTick() < data.latestSample) return;
        data.snapshot = payload;
        data.totals = Totals.from(payload);
        data.lastClientTick = clientTick;
        if (payload.sampleTick() > data.latestSample) {
            if (!data.history.isEmpty() && payload.sampleTick() / 20 == data.history.getLast().sampleTick() / 20) {
                data.history.removeLast();
            }
            data.history.addLast(new HistoryPoint(payload.sampleTick(), data.totals.throughput()));
            data.latestSample = payload.sampleTick();
        }
        while (!data.history.isEmpty() && (data.history.size() > HISTORY_SAMPLES
                || payload.sampleTick() - data.history.getFirst().sampleTick() >= 1_200)) {
            data.history.removeFirst();
        }
        data.samples = List.copyOf(data.history);
        data.peak = 0;
        for (HistoryPoint point : data.history) {
            data.peak = Math.max(data.peak, point.throughput());
        }
        // Refresh insertion order, retaining only the most recently viewed networks.
        LIVE.remove(payload.networkId());
        LIVE.put(payload.networkId(), data);
        while (LIVE.size() > MAX_CACHED_NETWORKS) LIVE.remove(LIVE.keySet().iterator().next());
    }

    public static NetworkTelemetryPayload snapshot(UUID networkId) {
        LiveNetwork data = LIVE.get(networkId);
        return data == null ? null : data.snapshot;
    }

    public static double peak(UUID networkId) {
        LiveNetwork data = LIVE.get(networkId);
        return data == null || data.snapshot == null ? 0 : data.peak;
    }

    public static List<HistoryPoint> history(UUID networkId) {
        LiveNetwork data = LIVE.get(networkId);
        return data == null || data.snapshot == null ? List.of() : data.samples;
    }

    public static void tick(long gameTime) {
        for (LiveNetwork data : LIVE.values()) {
            if (gameTime < data.lastClientTick || gameTime - data.lastClientTick > 60) data.snapshot = null;
        }
    }

    public static List<NetworkListSyncS2CPayload.NetworkSummary> getNetworks() {
        return networks;
    }

    public static NetworkListSyncS2CPayload.NetworkSummary getNetwork(UUID networkId) {
        for (var n : networks) {
            if (n.uuid().equals(networkId)) return n;
        }
        return null;
    }

    public static void clear() {
        networks = Collections.emptyList();
        LIVE.clear();
    }
}
