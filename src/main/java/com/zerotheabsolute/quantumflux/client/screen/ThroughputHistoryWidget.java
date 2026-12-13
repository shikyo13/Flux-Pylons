package com.zerotheabsolute.quantumflux.client.screen;

import com.zerotheabsolute.quantumflux.client.ClientNetworkCache;
import com.zerotheabsolute.quantumflux.client.PylonReadout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.UUID;

/** One minute of actual samples; absent samples leave gaps instead of invented zeroes. */
final class ThroughputHistoryWidget extends AbstractWidget {
    private final UUID networkId;
    private int offset;
    private int span = 60;
    private boolean keyboard;
    private int lastMouseX, lastMouseY;

    ThroughputHistoryWidget(int x, int y, int width, int height, UUID networkId) {
        super(x, y, width, height, Component.translatable("screen.quantumflux.history.title"));
        this.networkId = networkId;
    }

    private Component guidance() {
        var totals = ClientNetworkCache.totals(networkId);
        if (totals == null) return Component.translatable("screen.quantumflux.flow.no_telemetry");
        if (totals.totalPylons() == 0) return hint("assign");
        if (totals.loadedPylons() == 0) return hint("visit");
        return switch (totals.status()) {
            case PAUSED -> hint("redstone");
            case STANDBY -> hint("standby");
            case NO_POWER -> hint("supply");
            default -> totals.status().hint();
        };
    }

    private static Component hint(String name) {
        return Component.translatable("screen.quantumflux.overview." + name);
    }

    private void renderAdvice(GuiGraphics graphics) {
        var font = Minecraft.getInstance().font;
        var lines = font.split(guidance(), width - 20);
        var network = ClientNetworkCache.snapshot(networkId);
        int lineHeight = font.lineHeight + 2;
        int rowHeight = lineHeight + 5;
        int available = (height - 17 - lines.size() * lineHeight) / rowHeight;
        int count = network == null || width < 276 ? 0 : Math.max(0, Math.min(available, network.pylons().size()));
        int textHeight = lines.size() * lineHeight;
        int used = textHeight + (count == 0 ? 0 : 8 + count * rowHeight);
        int y = getY() + Math.max(2, (height - used) / 2);
        int left = getX() + 10, right = getX() + width - 10;
        graphics.fill(getX() + 1, getY() + 1, getX() + 3, getY() + height - 1, GadgetScreenTheme.ACCENT);
        for (var line : lines) {
            if (y + font.lineHeight > getY() + height - 1) return;
            graphics.drawString(font, line, left, y, GadgetScreenTheme.TEXT);
            y += lineHeight;
        }
        if (network == null || count == 0) return;
        graphics.fill(left, y + 2, right, y + 3, GadgetScreenTheme.BORDER_DIM);
        y += 9;
        for (int i = 0; i < count; i++) {
            var pylon = network.pylons().get(i);
            var status = GadgetScreenModel.pylonSummaryStatus(networkId, pylon);
            var pos = GadgetScreenModel.position(pylon.pos());
            int meterWidth = Math.min(88, width / 5);
            int end = right - meterWidth - 10;
            int middle = end - font.width(status);
            if (middle - left < font.width(pos) + 6) {
                end = right;
                middle = end - font.width(status);
                meterWidth = 0;
            }
            if (middle - left < font.width(pos) + 6) return;
            graphics.drawString(font, pos, left, y, GadgetScreenTheme.TEXT_DIM);
            graphics.drawString(font, status, middle, y, GadgetScreenTheme.TEXT);
            if (meterWidth > 0 && pylon.loaded()) {
                PylonReadout.renderMeter(graphics, right - meterWidth, y + 2, meterWidth, 5,
                        pylon.energy(), pylon.capacity(), GadgetScreenTheme.ACCENT);
            }
            y += rowHeight;
        }
    }


    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var font = Minecraft.getInstance().font;
        List<ClientNetworkCache.HistoryPoint> points = ClientNetworkCache.history(networkId);
        int x = getX(), y = getY();
        graphics.fill(x, y, x + width, y + height, GadgetScreenTheme.PANEL);
        graphics.renderOutline(x, y, width, height,
                isFocused() ? GadgetScreenTheme.ACCENT : GadgetScreenTheme.BORDER_DIM);
        double maximum = ClientNetworkCache.peak(networkId);
        if (points.isEmpty() || maximum <= 0) {
            renderAdvice(graphics);
            return;
        }
        graphics.enableScissor(x + 2, y + 2, x + width - 2, y + height - 2);
        span = seconds(points);
        graphics.drawString(font, Component.translatable("screen.quantumflux.history.window", span),
                x + 4, y + 4, GadgetScreenTheme.TEXT_DIM);
        int chosen = selectedIndex(points.size());
        if (mouseX != lastMouseX || mouseY != lastMouseY) keyboard = false;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        if (!keyboard && isHovered() && mouseY >= y + 15 && mouseY < y + height - (height >= 60 ? 18 : 3)) {
            int near = nearestPoint(points, mouseX);
            int sampleX = plotX(points.get(near).sampleTick(), points.get(points.size() - 1).sampleTick());
            if (Math.abs(mouseX - sampleX) <= columnWidth() / 2.0 + 2) chosen = near;
        }
        Component reading = reading(points, chosen);
        graphics.drawString(font, reading, x + width - font.width(reading) - 4, y + 4, GadgetScreenTheme.TEXT);
        int bottom = y + height - 4;
        int plotHeight = Math.max(1, height - 20);
        if (height >= 60) {
            graphics.drawString(font, Component.translatable("screen.quantumflux.history.inspect"), x + 5, bottom - font.lineHeight, GadgetScreenTheme.TEXT_DIM);
            bottom -= 14;
            plotHeight -= 14;
        }
        if (height >= 52) graphics.fill(x + 4, bottom - plotHeight / 2,
                x + width - 4, bottom - plotHeight / 2 + 1, GadgetScreenTheme.BAR_BG);
        graphics.fill(x + 4, bottom, x + width - 4, bottom + 1, GadgetScreenTheme.BORDER_DIM);
        long newest = points.get(points.size() - 1).sampleTick();
        for (int index = 0; index < points.size(); index++) {
            var point = points.get(index);
            int px = plotX(point.sampleTick(), newest);
            int left = px - columnWidth() / 2;
            int barHeight = Math.max(1, (int) (point.throughput() / maximum * plotHeight));
            int color = index == chosen ? GadgetScreenTheme.TEXT : GadgetScreenTheme.ACCENT;
            if (index == chosen) graphics.fill(px, bottom - plotHeight, px + 1, bottom, GadgetScreenTheme.BORDER_DIM);
            graphics.fill(left, bottom - barHeight, left + columnWidth(), bottom, (color & 0xFFFFFF) | 0xA0000000);
            graphics.fill(left, bottom - barHeight, left + columnWidth(), bottom - barHeight + 1, color);
        }
        graphics.disableScissor();
    }

    private static int seconds(List<ClientNetworkCache.HistoryPoint> points) {
        long age = points.get(points.size() - 1).sampleTick() - points.get(0).sampleTick();
        return age < 100 ? 5 : age < 200 ? 10 : age < 400 ? 20 : age < 600 ? 30 : 60;
    }

    private int columnWidth() {
        return Math.max(1, Math.min(30, (width - 10) / span - 2));
    }

    private int plotX(long tick, long newest) {
        double fraction = Math.max(0, 1.0 - (newest - tick) / (20.0 * span));
        int margin = 5 + columnWidth() / 2;
        return getX() + margin + (int) ((width - 2 * margin) * fraction);
    }

    private int selectedIndex(int count) {
        return com.zerotheabsolute.quantumflux.util.Numbers.clamp(count - 1 - offset, 0, count - 1);
    }

    private int nearestPoint(List<ClientNetworkCache.HistoryPoint> points, double mouseX) {
        int chosen = points.size() - 1;
        double distance = Double.MAX_VALUE;
        long newest = points.get(points.size() - 1).sampleTick();
        for (int index = 0; index < points.size(); index++) {
            double next = Math.abs(plotX(points.get(index).sampleTick(), newest) - mouseX);
            if (next < distance) { distance = next; chosen = index; }
        }
        return chosen;
    }

    private Component reading(List<ClientNetworkCache.HistoryPoint> points, int index) {
        var point = points.get(index);
        long secondsAgo = (points.get(points.size() - 1).sampleTick() - point.sampleTick()) / 20;
        return Component.translatable("screen.quantumflux.history.reading",
                secondsAgo, PylonReadout.formatRate(point.throughput()));
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        var points = ClientNetworkCache.history(networkId);
        if (!points.isEmpty() && ClientNetworkCache.peak(networkId) > 0) {
            keyboard = false;
            span = seconds(points);
            offset = points.size() - 1 - nearestPoint(points, mouseX);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int size = ClientNetworkCache.history(networkId).size();
        if (size > 0 && ClientNetworkCache.peak(networkId) > 0 && (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT)) {
            keyboard = true;
            offset = com.zerotheabsolute.quantumflux.util.Numbers.clamp(offset + (keyCode == GLFW.GLFW_KEY_LEFT ? 1 : -1), 0, size - 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
        var points = ClientNetworkCache.history(networkId);
        if (ClientNetworkCache.peak(networkId) <= 0) {
            narration.add(NarratedElementType.TITLE, guidance());
            return;
        }
        narration.add(NarratedElementType.TITLE, Component.translatable("screen.quantumflux.history.window", seconds(points)));
        narration.add(NarratedElementType.POSITION, points.isEmpty()
                ? Component.translatable("screen.quantumflux.flow.no_telemetry")
                : reading(points, selectedIndex(points.size())));
        narration.add(NarratedElementType.USAGE, Component.translatable("screen.quantumflux.history.help"));
    }
}
