package com.zerotheabsolute.quantumflux.client.screen;

import com.zerotheabsolute.quantumflux.client.ClientNetworkCache.HistoryPoint;
import com.zerotheabsolute.quantumflux.network.PylonSyncPayload;
import com.zerotheabsolute.quantumflux.util.BeamStyle;
import com.zerotheabsolute.quantumflux.util.ConnectionStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class NetworkExample {
    private static final ThroughputHistoryWidget HISTORY =
            new ThroughputHistoryWidget(41, 40, 398, 105, new UUID(0, 0));
    private static final List<HistoryPoint> SAMPLES = samples();

    private static List<HistoryPoint> samples() {
        List<HistoryPoint> points = new ArrayList<>();
        for (int i = 0; i <= 20; i++) {
            if (i != 14 && i != 15) points.add(new HistoryPoint(i * 20L, i >= 17 ? 0 : i < 6 ? 125 : 250));
        }
        return List.copyOf(points);
    }

    public static int history(GuiGraphics graphics, int second, boolean gap) {
        int selected = second >= 16 ? second - 2 : second;
        return HISTORY.renderExample(graphics, SAMPLES, selected, 250, gap);
    }

    public static Component machine(Component name, BlockPos position) {
        return GadgetScreenModel.connectionRowLabel(new PylonSyncPayload.ConnectionEntry(
                position, name.getString(), 125, ConnectionStatus.TRANSFERRING));
    }

    public static Component position(BlockPos block) { return GadgetScreenModel.position(block); }
    public static Component access(int index) { return GadgetScreenModel.accessModeLabel(index); }
    public static Component style(BeamStyle style) { return GadgetScreenModel.beamStyleLabel(style); }

    private NetworkExample() {}
}
