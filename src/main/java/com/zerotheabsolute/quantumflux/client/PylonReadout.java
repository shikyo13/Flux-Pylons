package com.zerotheabsolute.quantumflux.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Compact instrument readout shared by the world HUD and gadget screen. */
public final class PylonReadout {
    public static final int HUD_TOP = 10;
    private static final int HUD_LEFT = 8;
    private static final int HUD_GAP = 4;

    private PylonReadout() {}

    /** Draw the readout and return the top of the next panel in the same stack. */
    public static int renderHud(GuiGraphics graphics, Minecraft minecraft,
                                 ClientDataCache.PylonClientData data) {
        var font = minecraft.font;
        int x = HUD_LEFT;
        int y = HUD_TOP;
        int lineHeight = font.lineHeight + 1;
        int accent = 0xFF000000 | data.beamColor;
        PylonStatus status = PylonStatus.of(data);
        Component title = Component.translatable("block.quantumflux.quantum_pylon");
        Component output = Component.translatable("screen.quantumflux.unit.fe_per_tick",
                formatRate(data.throughput));
        Component energy = Component.translatable("screen.quantumflux.readout.energy",
                formatEnergy(data.energy), formatEnergy(data.maxEnergy));
        Component links = Component.translatable("screen.quantumflux.readout.links",
                data.connections.size(), data.maxConnections);
        int content = Math.max(font.width(energy), Math.max(font.width(status.label()), font.width(links)));
        content = Math.max(content, font.width(title) + font.width(output) + 10);
        int width = Math.min(maxHudWidth(minecraft), Math.max(142, content + 20));
        int right = x + width - 10;
        var titleLines = font.split(title, width - 20);
        var outputLines = font.split(output, width - 20);
        var statusLines = font.split(status.label(), width - 20);
        var energyLines = font.split(energy, width - 20);
        var linkLines = font.split(links, width - 20);
        boolean inlineOutput = font.width(title) + font.width(output) + 30 <= width;
        int headerHeight = 8 + lineHeight * (titleLines.size()
                + (inlineOutput ? 0 : outputLines.size()));
        int statusY = y + headerHeight + 6;
        int energyY = statusY + statusLines.size() * lineHeight + 5;
        int meterY = energyY + energyLines.size() * lineHeight + 2;
        int linksY = meterY + 12;
        int bottom = linksY + linkLines.size() * lineHeight + 3;

        graphics.fill(x, y, x + width, bottom, 0xEB141624);
        graphics.fill(x, y, x + width, y + headerHeight, 0xF0252C35);
        graphics.fill(x, y, x + 2, bottom, accent);
        drawLines(graphics, font, titleLines, x + 10, y + 6, 0xFFE4ECF2);
        if (inlineOutput) {
            graphics.drawString(font, output, right - font.width(output), y + 6, 0xFFE4ECF2);
        } else {
            drawLines(graphics, font, outputLines, x + 10,
                    y + 6 + titleLines.size() * lineHeight, 0xFFE4ECF2);
        }
        drawLines(graphics, font, statusLines, x + 10, statusY, status.color());
        drawLines(graphics, font, energyLines, x + 10, energyY, 0xFF96A2B3);
        renderMeter(graphics, x + 10, meterY, width - 20, 5, data.energy, data.maxEnergy, accent);
        drawLines(graphics, font, linkLines, x + 10, linksY, 0xFFE4ECF2);
        return bottom + HUD_GAP;
    }

    public static Component machineLabel(com.zerotheabsolute.quantumflux.network.PylonSyncPayload.ConnectionEntry connection) {
        String displayName = connection.displayName();
        Component machineName;
        if (displayName == null || displayName.isBlank()) {
            machineName = Component.translatable("screen.quantumflux.pylons.unknown_machine");
        } else if (displayName.startsWith("block.") || displayName.startsWith("item.")) {
            machineName = Component.translatable(displayName);
        } else {
            machineName = Component.literal(displayName);
        }
        return machineName;
    }

    public static int renderReceiver(GuiGraphics graphics, Minecraft minecraft, ClientDataCache.Receiver receiver) {
        return renderReceiver(graphics, minecraft, receiver, machineLabel(receiver.primary().link()),
                Math.min(221, maxHudWidth(minecraft)));
    }

    public static int renderReceiver(GuiGraphics graphics, Minecraft minecraft, ClientDataCache.Receiver receiver,
                                     Component title, int width) {
        var font = minecraft.font;
        int x = HUD_LEFT, y = HUD_TOP;
        int column = width - 20;
        int step = font.lineHeight + 2;
        var inputs = receiver.inputs();
        var rate = Component.translatable("screen.quantumflux.unit.fe_per_tick", formatRate(receiver.rate()));
        var heading = Component.translatable("overlay.quantumflux.recent");
        boolean stacked = font.width(heading) + font.width(rate) + 6 > column;
        int rows = Math.min(3, inputs.size());
        int remaining = inputs.size() - rows;
        int top = y + 22 + (stacked ? 2 : 1) * step + 2;
        int rowHeight = column < 180 ? step * 2 + 3 : step + 3;
        int bottom = top + rows * rowHeight + (remaining > 0 ? step : 0) + 4;
        graphics.fill(x, y, x + width, bottom, 0xEF141B22);
        graphics.fill(x, y, x + width, y + 18, 0xF0252C35);
        graphics.drawString(font, fit(font, title, column), x + 10, y + 5, 0xFFE4ECF2);
        graphics.drawString(font, fit(font, heading, column), x + 10, y + 22, 0xFFB2C3CD);
        graphics.drawString(font, rate, x + width - 10 - font.width(rate), y + 22 + (stacked ? step : 0), 0xFFE4ECF2);
        for (int i = 0; i < rows; i++) {
            var input = inputs.get(i);
            var pos = input.pos();
            Component source = Component.translatable("overlay.quantumflux.source", pos.getX(), pos.getY(), pos.getZ());
            Component status = input.delivering() && inputs.size() > 1
                    ? Component.translatable("screen.quantumflux.unit.fe_per_tick", formatRate(input.link().lastTransferred()))
                    : input.link().status().label();
            int statusColor = switch (input.link().status()) {
                case TRANSFERRING -> 0xFF5EE68A;
                case FULL, WAITING -> 0xFFC3CFD9;
                default -> 0xFFFFD166;
            };
            int rowY = top + i * rowHeight;
            graphics.fill(x + 4, rowY, x + 6, rowY + rowHeight - 2, input.color());
            boolean narrow = column < 180;
            String value = fit(font, status, narrow ? column : Math.min(118, column - 66));
            int used = font.width(value);
            graphics.drawString(font, fit(font, source, narrow ? column : column - used - 6),
                    x + 10, rowY + 1, 0xFFB2C3CD);
            graphics.drawString(font, value, narrow ? x + 10 : x + width - 10 - used,
                    rowY + 1 + (narrow ? step : 0), statusColor);
        }
        if (remaining > 0) {
            var more = Component.translatable("overlay.quantumflux.additional", remaining);
            graphics.drawString(font, fit(font, more, column), x + 10, bottom - step - 3, 0xFFB2C3CD);
        }
        return bottom + HUD_GAP;
    }

    private static String fit(Font font, Component value, int width) {
        String text = value.getString();
        return font.width(text) <= width ? text : font.plainSubstrByWidth(text, width - font.width("…")) + "…";
    }

    public static int renderHudMessage(GuiGraphics graphics, Minecraft minecraft,
                                       Component message, int y, int color) {
        int width = Math.min(maxHudWidth(minecraft), Math.max(142, minecraft.font.width(message) + 20));
        var lines = minecraft.font.split(message, width - 20);
        int bottom = y + 12 + lines.size() * (minecraft.font.lineHeight + 1);
        graphics.fill(HUD_LEFT, y, HUD_LEFT + width, bottom, 0xEB141624);
        graphics.fill(HUD_LEFT, y, HUD_LEFT + 2, bottom, color);
        drawLines(graphics, minecraft.font, lines, HUD_LEFT + 10, y + 6, color);
        return bottom + HUD_GAP;
    }

    private static int maxHudWidth(Minecraft minecraft) {
        // Leave the crosshair clear even at the largest GUI scale.
        return Math.min(230, minecraft.getWindow().getGuiScaledWidth() / 2 - HUD_LEFT - 10);
    }

    private static void drawLines(GuiGraphics graphics, Font font,
                                  List<FormattedCharSequence> lines, int x, int y, int color) {
        for (var line : lines) {
            graphics.drawString(font, line, x, y, color);
            y += font.lineHeight + 1;
        }
    }

    public static void renderMeter(GuiGraphics graphics, int x, int y, int width, int height,
                                   long energy, long capacity, int color) {
        graphics.fill(x, y, x + width, y + height, 0xFF303846);
        double fraction = capacity > 0 ? com.zerotheabsolute.quantumflux.util.Numbers.clamp((double) energy / capacity, 0.0, 1.0) : 0.0;
        int filled = energy > 0 ? Math.max(1, (int) (width * fraction)) : 0;
        graphics.fill(x, y, x + filled, y + height, color);
        for (int segment = 1; segment < 10; segment++) {
            int sx = x + width * segment / 10;
            graphics.fill(sx, y, sx + 1, y + height, 0xFF141624);
        }
    }

    public static String formatRate(double rate) {
        if (!Double.isFinite(rate) || rate <= 0) return "0";
        if (rate >= 1_000) return formatEnergy(Math.round(rate));
        if (rate == (long) rate) return Long.toString((long) rate);
        return java.math.BigDecimal.valueOf(rate).setScale(2, java.math.RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }

    private static String scaled(long energy, long unit, String suffix) {
        long tenths = energy / (unit / 10) + (energy % (unit / 10) >= unit / 20 ? 1 : 0);
        return (tenths / 10) + "." + (tenths % 10) + suffix;
    }

    public static String formatEnergy(long energy) {
        if (energy >= 1_000_000_000L) return scaled(energy, 1_000_000_000L, "G");
        if (energy >= 1_000_000L) return scaled(energy, 1_000_000L, "M");
        if (energy >= 1_000L) return scaled(energy, 1_000L, "K");
        return Long.toString(energy);
    }
}
