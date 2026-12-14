package com.zerotheabsolute.quantumflux.integration;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.script.ScriptType;

public final class PylonKubePlugin implements dev.latvian.mods.kubejs.plugin.KubeJSPlugin {
    private static final EventGroup GROUP = EventGroup.of("FluxPylonEvents");
    private static final EventHandler OUTPUT = GROUP.server("outputChanged", () -> PylonKubeEvent.class);
    private static final EventHandler TRANSFER = GROUP.server("transferred", () -> PylonKubeEvent.class);

    @Override
    public void init() {
        PylonActivity.listen((pylon, changed, enabled, delivered) -> {
            if (delivered > 0 && TRANSFER.hasListeners()) {
                TRANSFER.post(new PylonKubeEvent(pylon, enabled, delivered));
            }
            if (changed && !pylon.isRemoved() && OUTPUT.hasListeners()) {
                OUTPUT.post(new PylonKubeEvent(pylon, enabled, 0));
            }
        });
    }

    @Override
    public void registerEvents(dev.latvian.mods.kubejs.event.EventGroupRegistry registry) {
        registry.register(GROUP);
    }

    @Override
    public void registerBindings(dev.latvian.mods.kubejs.script.BindingRegistry bindings) {
        if (bindings.type() == ScriptType.SERVER) bindings.add("FluxPylons", new PylonScriptApi());
    }
}
