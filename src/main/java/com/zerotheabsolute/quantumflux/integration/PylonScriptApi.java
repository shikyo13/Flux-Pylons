package com.zerotheabsolute.quantumflux.integration;

import com.zerotheabsolute.quantumflux.block.QuantumPylonBlock;
import com.zerotheabsolute.quantumflux.blockentity.QuantumPylonBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class PylonScriptApi {
    public PylonHandle get(ServerLevel level, int x, int y, int z) {
        var handle = find(level, x, y, z);
        if (handle == null) {
            throw new IllegalArgumentException("Expected a loaded pylon at " + x + ", " + y + ", " + z);
        }
        return handle;
    }

    public PylonHandle find(ServerLevel level, int x, int y, int z) {
        var pos = new BlockPos(x, y, z);
        var pylon = loaded(level, pos);
        if (pylon == null && level.hasChunkAt(pos) && !level.isOutsideBuildHeight(pos)) {
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof QuantumPylonBlock
                    && state.getValue(QuantumPylonBlock.HALF) == QuantumPylonBlock.PylonHalf.TOP) {
                pylon = loaded(level, pos.below());
            }
        }
        return pylon == null ? null : new PylonHandle(pylon);
    }

    static QuantumPylonBlockEntity loaded(ServerLevel level, BlockPos pos) {
        if (level == null || !level.getServer().isSameThread()) {
            throw new IllegalStateException("Pylon scripts must run on the server thread");
        }
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos)) return null;
        return level.getBlockEntity(pos) instanceof QuantumPylonBlockEntity pylon && !pylon.isRemoved()
                ? pylon : null;
    }
}
