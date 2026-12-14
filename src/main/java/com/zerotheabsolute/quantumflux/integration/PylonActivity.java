package com.zerotheabsolute.quantumflux.integration;

import com.mojang.logging.LogUtils;
import com.zerotheabsolute.quantumflux.blockentity.QuantumPylonBlockEntity;

/** Delivers completed transfer windows and output transitions after the network update. */
public final class PylonActivity {
    @FunctionalInterface
    public interface Listener {
        void accept(QuantumPylonBlockEntity pylon, boolean changed, boolean enabled, long delivered);
    }

    private static volatile Listener listener;

    private PylonActivity() {}

    public static void listen(Listener adapter) {
        listener = adapter;
    }

    public static void emit(QuantumPylonBlockEntity pylon, boolean changed, boolean enabled, long delivered) {
        var adapter = listener;
        if (adapter == null) return;
        try {
            adapter.accept(pylon, changed, enabled, delivered);
        } catch (RuntimeException failure) {
            LogUtils.getLogger().error("Pylon script failed at {}", pylon.getBlockPos(), failure);
        }
    }
}
