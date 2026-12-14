package com.zerotheabsolute.quantumflux.client.tutorial;

import com.zerotheabsolute.quantumflux.client.PylonReadout;
import com.zerotheabsolute.quantumflux.client.screen.BeamPreview;
import com.zeromods.core.client.ModelPreview;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import static com.zerotheabsolute.quantumflux.client.tutorial.FluxTutorialScreen.*;

final class GuideEquipment {
    private static final ResourceLocation WORKSHOP = sprite("workshop");
    private static final ResourceLocation SOURCE = sprite("generator");
    private static final ResourceLocation CELL = sprite("cell");
    private static final ResourceLocation COLD = sprite("furnace");
    private static final ResourceLocation HOT = sprite("furnace_hot");

    private static ResourceLocation sprite(String name) {
        return ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/gui/guide/" + name + ".png");
    }

    static void room(GuiGraphics g) {
        g.blit(WORKSHOP, 0, 0, 0, 0, 480, 180, 480, 180);
    }

    static void model(GuiGraphics g, ItemStack stack, double x, double y, double size) {
        ModelPreview.item(g, stack, x, y, size);
    }

    static void label(GuiGraphics g, Component value, int x, int y, int color) {
        g.drawCenteredString(Minecraft.getInstance().font, value, x, y, color);
    }

    static void panel(GuiGraphics g, int x, int y, int width, int height) {
        g.fill(x, y, x + width, y + height, 0xFF101C23);
        g.renderOutline(x, y, width, height, 0xFF40565C);
    }

    static void shadow(GuiGraphics g, int x, int y, int size) {
        g.fill(x - size, y - 2, x + size, y + 2, 0x66050C10);
        g.fill(x - size + 5, y - 3, x + size - 5, y + 3, 0x66050C10);
    }

    private static void machine(GuiGraphics g, ResourceLocation image, int x, int y, Component name) {
        shadow(g, x, y + 22, 25);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(image, x - 32, y - 32, 0, 0, 64, 64, 64, 64);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        label(g, name, x, y + 27, TEXT);
    }

    static void generator(GuiGraphics g, int x, int y) {
        machine(g, SOURCE, x, y, text("source"));
    }

    static void furnace(GuiGraphics g, int x, int y, boolean hot) {
        machine(g, hot ? HOT : COLD, x, y, text("furnace"));
        if (hot) g.fill(x - 11, y + 10, x + 5, y + 12, 0xFFFFD27C);
    }

    static void battery(GuiGraphics g, int x, int y, double charge) {
        machine(g, CELL, x, y, text("battery"));
        int bars = (int) (Math.max(0, Math.min(1, charge)) * 5);
        for (int i = 0; i < 5; i++) {
            int line = y + 11 - 4 * i;
            g.fill(x - 13, line, x + 7, line + 3, i < bars ? ACCENT : 0xFF283E49);
            if (i < bars) g.fill(x - 12, line, x + 6, line + 1, 0xFFB7FEFF);
        }
    }

    static void meter(GuiGraphics g, int x, int y, double stored) {
        meter(g, x, y, stored, "buffer");
    }

    static void meter(GuiGraphics g, int x, int y, double stored, String key) {
        int percent = stored >= 1 ? 100 : Math.min(99, (int) Math.round(stored * 100));
        PylonReadout.renderMeter(g, x - 41, y, 82, 5, percent, 100, ACCENT);
        label(g, text(key, percent), x, y + 10, TEXT);
    }

    static void cable(GuiGraphics g, int x, int y, int end, double time) {
        g.fill(x, y - 4, end, y + 4, 0xFF0B1318);
        g.fill(x, y - 3, end, y + 3, 0xFF864F38);
        g.fill(x, y - 2, end, y, 0xFFDF9558);
        for (int px = x + 2; px < end - 1; px += 10) {
            g.fill(px, y - 3, px + 2, y + 3, 0xFF614334);
        }
        if (time >= 0) {
            int px = x + (int) ((end - x - 7) * (time % 1));
            g.fill(px, y - 2, px + 7, y + 1, 0xFFFFE1B7);
        }
    }

    static void beam(GuiGraphics g, int x, int y, int endX, int endY, double fraction, double time, int color) {
        int dx = endX - x, dy = endY - y;
        int length = (int) Math.round(fraction * Math.hypot(dx, dy));
        if (length < 1) return;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        if (dy != 0) g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(dy, dx)));
        BeamPreview.draw(g, 0, 0, length, time < 0 ? 5 : 14, time >= 0, (float) ((time / 1.35) % 1), color);
        g.pose().popPose();
    }

    private GuideEquipment() {}
}
