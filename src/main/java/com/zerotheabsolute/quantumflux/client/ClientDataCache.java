package com.zerotheabsolute.quantumflux.client;

import com.zerotheabsolute.quantumflux.client.renderer.BeamEndpoints;
import com.zerotheabsolute.quantumflux.network.PylonSyncPayload;
import com.zerotheabsolute.quantumflux.network.PylonTelemetryPayload;
import com.zerotheabsolute.quantumflux.util.BeamStyle;
import com.zerotheabsolute.quantumflux.util.ConnectionStatus;
import com.zerotheabsolute.quantumflux.util.PriorityMode;
import com.zerotheabsolute.quantumflux.util.RedstoneMode;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side store for pylon data received via sync packets.
 * Read by the renderer and GUI. Entries expire after 60 ticks without refresh.
 */
public final class ClientDataCache {

    private static final Map<BlockPos, PylonClientData> CACHE = new ConcurrentHashMap<>();
    private static final Map<BlockPos, Map<BlockPos, PylonSyncPayload.ConnectionEntry>> CONNECTIONS_BY_TARGET =
            new ConcurrentHashMap<>();
    private static final int EXPIRY_TICKS = 60;

    private ClientDataCache() {}

    // ── Data class ──

    public static class PylonClientData {
        public final BlockPos pos;
        private float load;
        private double renderedAt = Double.NaN;

        public float visualLoad(double now) {
            float requested = outputEnabled && throughput > 0 ? 1.0f : 0.0f;
            if (Double.isNaN(renderedAt) || now < renderedAt || now - renderedAt > 20) load = requested;
            else {
                float step = (float) (now - renderedAt) * (requested > load ? 0.15f : 0.08f);
                load += Math.max(-step, Math.min(step, requested - load));
            }
            renderedAt = now;
            return load * load * (3 - 2 * load);
        }

        public final BeamEndpoints beamEndpoints = new BeamEndpoints();
        public int energy, maxEnergy;
        public double throughput, peakThroughput;
        public long availableEnergy;
        public List<PylonSyncPayload.ConnectionEntry> connections;
        public BeamStyle beamStyle;
        public int beamColor;
        public float glowIntensity;
        public boolean beamsVisible;
        public float pulseSpeed;
        public PriorityMode priorityMode;
        public RedstoneMode redstoneMode;
        public boolean outputEnabled;
        public int effectiveRange, maxConnections, transferLimit;
        @Nullable public UUID networkId;
        public long lastUpdatedTick;

        public PylonClientData(PylonSyncPayload p, long tick) {
            this.pos = p.pos();
            update(p, tick);
        }

        public boolean isPowered() {
            return energy > 0 || throughput > 0;
        }

        public void update(PylonSyncPayload p, long tick) {
            this.energy = p.energy();
            this.maxEnergy = p.maxEnergy();
            this.throughput = p.throughput();
            this.peakThroughput = p.peakThroughput();
            this.availableEnergy = p.availableEnergy();
            this.connections = p.connections();
            this.beamStyle = p.beamStyle();
            this.beamColor = p.beamColor();
            this.glowIntensity = p.glowIntensity();
            this.beamsVisible = p.beamsVisible();
            this.pulseSpeed = p.pulseSpeed();
            this.priorityMode = p.priorityMode();
            this.redstoneMode = p.redstoneMode();
            this.outputEnabled = p.outputEnabled();
            this.effectiveRange = p.effectiveRange();
            this.maxConnections = p.maxConnections();
            this.transferLimit = p.transferLimit();
            this.networkId = p.networkId();
            this.lastUpdatedTick = tick;
        }
    }

    // ── API ──

    public static void receive(PylonSyncPayload payload, long gameTime) {
        PylonClientData existing = CACHE.get(payload.pos());
        if (existing != null) {
            removeConnectionIndex(existing);
            existing.update(payload, gameTime);
        } else {
            existing = new PylonClientData(payload, gameTime);
            CACHE.put(payload.pos(), existing);
        }
        indexConnections(existing);
    }

    public static void receiveTelemetry(PylonTelemetryPayload payload, long gameTime) {
        PylonClientData data = CACHE.get(payload.pos());
        if (data == null) return;
        data.energy = payload.energy();
        data.maxEnergy = payload.maxEnergy();
        data.throughput = payload.throughput();
        data.peakThroughput = payload.peakThroughput();
        data.availableEnergy = payload.availableEnergy();
        data.outputEnabled = payload.outputEnabled();
        if (payload.connections().size() == data.connections.size()) {
            // Telemetry preserves link identity and order. Replace only changed readings.
            List<PylonSyncPayload.ConnectionEntry> updated = null;
            for (int i = 0; i < data.connections.size(); i++) {
                var connection = data.connections.get(i);
                var reading = payload.connections().get(i);
                if (connection.lastTransferred() == reading.transferred()
                        && connection.status() == reading.status()) continue;
                if (updated == null) updated = new java.util.ArrayList<>(data.connections);
                var entry = new PylonSyncPayload.ConnectionEntry(connection.pos(), connection.displayName(),
                        reading.transferred(), reading.status());
                updated.set(i, entry);
                var sources = CONNECTIONS_BY_TARGET.get(entry.pos());
                invalidate(entry.pos());
                if (sources != null) sources.replace(data.pos, entry);
            }
            if (updated != null) data.connections = List.copyOf(updated);
        }
        data.lastUpdatedTick = gameTime;
    }

    public static PylonClientData get(BlockPos pos) {
        return CACHE.get(pos);
    }

    public static Map<BlockPos, PylonClientData> getAll() {
        return Collections.unmodifiableMap(CACHE);
    }

    public static void remove(BlockPos pos) {
        PylonClientData removed = CACHE.remove(pos);
        if (removed != null) removeConnectionIndex(removed);
    }

    public static void tick(long gameTime) {
        CACHE.forEach((pos, data) -> {
            if ((gameTime - data.lastUpdatedTick) > EXPIRY_TICKS && CACHE.remove(pos, data)) {
                removeConnectionIndex(data);
            }
        });
    }

    public static void clear() {
        lastReceiver = null;
        CACHE.clear();
        CONNECTIONS_BY_TARGET.clear();
    }

    public record Input(BlockPos pos, PylonSyncPayload.ConnectionEntry link, int color) {
        public boolean delivering() {
            return link.status() == ConnectionStatus.TRANSFERRING && link.lastTransferred() > 0;
        }
    }

    public record Receiver(BlockPos target, List<Input> inputs, double rate, Input primary) {}

    // Only the machine under the crosshair needs a sorted readout.
    @Nullable private static Receiver lastReceiver;

    private static void invalidate(BlockPos target) {
        if (lastReceiver != null && target.equals(lastReceiver.target())) lastReceiver = null;
    }

    @Nullable
    public static Receiver inspect(BlockPos target) {
        if (lastReceiver != null && target.equals(lastReceiver.target())) return lastReceiver;
        var sources = CONNECTIONS_BY_TARGET.get(target);
        if (sources == null || sources.isEmpty()) return null;
        var inputs = new java.util.ArrayList<Input>(sources.size());
        long twentieths = 0;
        for (var entry : sources.entrySet()) {
            var link = entry.getValue();
            var source = CACHE.get(entry.getKey());
            int color = source == null ? 0xFF7FEFFF : 0xFF000000 | source.beamColor;
            inputs.add(new Input(entry.getKey(), link, color));
            twentieths += Math.round(link.lastTransferred() * 20);
        }
        if (inputs.isEmpty()) return null;
        // Keep the rows in position order as the network alternates outputs.
        inputs.sort(java.util.Comparator.comparing(Input::pos));
        Input primary = inputs.get(0);
        for (Input input : inputs) {
            if (input.delivering() && (!primary.delivering()
                    || input.link().lastTransferred() > primary.link().lastTransferred())) primary = input;
        }
        lastReceiver = new Receiver(target, List.copyOf(inputs), twentieths / 20.0, primary);
        return lastReceiver;
    }

    @Nullable
    public static LinkedTargetData getLinkedTarget(BlockPos target) {
        var receiver = inspect(target);
        if (receiver == null) return null;
        var input = receiver.primary();
        return new LinkedTargetData(input.pos(), input.link());
    }

    private static void indexConnections(PylonClientData data) {
        for (PylonSyncPayload.ConnectionEntry connection : data.connections) {
            invalidate(connection.pos());
            CONNECTIONS_BY_TARGET.computeIfAbsent(connection.pos(), ignored -> new ConcurrentHashMap<>())
                    .put(data.pos, connection);
        }
    }

    private static void removeConnectionIndex(PylonClientData data) {
        for (PylonSyncPayload.ConnectionEntry connection : data.connections) {
            invalidate(connection.pos());
            CONNECTIONS_BY_TARGET.computeIfPresent(connection.pos(), (ignored, pylons) -> {
                pylons.remove(data.pos);
                return pylons.isEmpty() ? null : pylons;
            });
        }
    }

    public record LinkedTargetData(BlockPos pylonPos, PylonSyncPayload.ConnectionEntry connection) {}
}
