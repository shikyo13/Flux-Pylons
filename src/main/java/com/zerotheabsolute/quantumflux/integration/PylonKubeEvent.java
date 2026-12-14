package com.zerotheabsolute.quantumflux.integration;

import com.zerotheabsolute.quantumflux.blockentity.QuantumPylonBlockEntity;

public final class PylonKubeEvent implements dev.latvian.mods.kubejs.event.KubeEvent {
    private final PylonHandle pylon;
    private final boolean outputEnabled;
    private final long amount;

    PylonKubeEvent(QuantumPylonBlockEntity source, boolean enabled, long amount) {
        this.pylon = new PylonHandle(source);
        this.outputEnabled = enabled;
        this.amount = amount;
    }

    public PylonHandle getPylon() { return pylon; }
    public boolean isOutputEnabled() { return outputEnabled; }
    public long getAmount() { return amount; }
}
