package com.zerotheabsolute.quantumflux.integration;

import com.zerotheabsolute.quantumflux.blockentity.QuantumPylonBlockEntity;
import com.zerotheabsolute.quantumflux.network.data.QFNetwork;
import com.zerotheabsolute.quantumflux.network.data.QuantumFluxNetworkManager;
import com.zerotheabsolute.quantumflux.util.PriorityMode;
import com.zerotheabsolute.quantumflux.util.RedstoneMode;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** A script reference to one loaded block entity. Never retain a world on behalf of a script. */
public final class PylonHandle {
    private final WeakReference<QuantumPylonBlockEntity> target;
    private final BlockPos position;

    PylonHandle(QuantumPylonBlockEntity pylon) {
        target = new WeakReference<>(pylon);
        position = pylon.getBlockPos().immutable();
    }

    private QuantumPylonBlockEntity pylon() {
        var pylon = target.get();
        if (pylon == null || !(pylon.getLevel() instanceof ServerLevel level)
                || pylon.isRemoved() || PylonScriptApi.loaded(level, position) != pylon) {
            throw new IllegalStateException("Pylon unloaded or replaced at " + position.toShortString());
        }
        return pylon;
    }

    private static QFNetwork network(QuantumPylonBlockEntity pylon) {
        var id = pylon.getNetworkId();
        if (id == null) return null;
        var network = QuantumFluxNetworkManager.get((ServerLevel) pylon.getLevel()).getNetwork(id);
        return network != null && network.hasPylon(pylon.getBlockPos()) ? network : null;
    }

    public BlockPos getPosition() { return position; }
    public ServerLevel getLevel() { return (ServerLevel) pylon().getLevel(); }
    public int getEnergy() { return pylon().getEnergyStorage().getEnergyStored(); }
    public int getCapacity() { return pylon().getEnergyStorage().getNominalCapacity(); }
    public long getAvailableEnergy() { return pylon().getAvailableEnergy(); }
    public int getTransferLimit() { return pylon().getEffectiveTransferLimit(); }
    public int getRange() { return pylon().getEffectiveRange(); }
    public int getConnectionLimit() { return pylon().getEffectiveMaxConnections(); }
    public int getConnectionCount() { return pylon().getConnections().size(); }
    public double getThroughput() { return pylon().getTotalThroughput(); }
    public boolean isOutputEnabled() { return pylon().isOutputEnabled(); }
    public String getPriority() { return pylon().getPriorityMode().name(); }
    public String getRedstoneMode() { return pylon().getRedstoneMode().name(); }

    public String getNetworkId() {
        var network = network(pylon());
        return network == null ? "" : network.getUuid().toString();
    }

    public String getNetworkName() {
        var network = network(pylon());
        return network == null ? "" : network.getName();
    }

    public List<PylonHandle> getLoadedPylons() {
        var source = pylon();
        var network = network(source);
        if (network == null) return List.of(this);
        var level = (ServerLevel) source.getLevel();
        var members = new ArrayList<PylonHandle>();
        for (BlockPos pos : network.getPylonPositions()) {
            var member = PylonScriptApi.loaded(level, pos);
            if (member != null && network.getUuid().equals(member.getNetworkId())) {
                members.add(member == source ? this : new PylonHandle(member));
            }
        }
        members.sort(Comparator.comparing(PylonHandle::getPosition));
        return List.copyOf(members);
    }

    public List<BlockPos> getReceivers() {
        return pylon().getConnections().stream().map(link -> link.getPos().immutable()).toList();
    }

    public String receiverStatus(int x, int y, int z) {
        return pylon().getConnectionStatus(new BlockPos(x, y, z)).name();
    }

    public boolean link(int x, int y, int z) {
        return pylon().tryLink(new BlockPos(x, y, z));
    }

    public boolean unlink(int x, int y, int z) {
        return pylon().unlink(new BlockPos(x, y, z));
    }

    public void setPriority(String value) {
        pylon().setPriorityMode(mode(PriorityMode.class, value));
    }

    public void setRedstoneMode(String value) {
        pylon().setRedstoneMode(mode(RedstoneMode.class, value));
    }

    private static <T extends Enum<T>> T mode(Class<T> type, String input) {
        String value = input == null ? "" : input.strip().toUpperCase(Locale.ROOT);
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("Expected one of " + java.util.Arrays.toString(type.getEnumConstants())
                    + ", received " + input, invalid);
        }
    }
}
