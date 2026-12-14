package com.zerotheabsolute.quantumflux.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class BeamPreview {
    private static final ResourceLocation SOLID = ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/misc/beam_core.png");
    private static final ResourceLocation PULSE = ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/misc/beam_pulse.png");

    public static void draw(GuiGraphics graphics, int start, int y, int length, int thickness,
                            boolean pulsing, float phase, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(start, y + thickness / 2, 0);
        graphics.pose().mulPose(com.mojang.math.Axis.ZN.rotationDegrees(90));
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        graphics.setColor(((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f, (color & 255) / 255f, 1);
        graphics.blit(pulsing ? PULSE : SOLID, 0, 0, 0f, pulsing ? -phase * length : 0f,
                thickness, length, thickness, length);
        graphics.setColor(1, 1, 1, 1);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        graphics.pose().popPose();
    }

    public static void particles(GuiGraphics graphics, int start, int line, int length, float phase, int color) {
        for (int spot = 0; spot < 6; spot++) {
            float progress = (phase + spot / 6f) % 1;
            int px = start + (int) (length * progress);
            graphics.fill(px - 1, line - 1, px + 2, line + 2, color);
        }
    }

    private BeamPreview() {}
}
