package com.zerotheabsolute.quantumflux.client.tutorial;

import com.zerotheabsolute.quantumflux.client.ClientDataCache;
import com.zerotheabsolute.quantumflux.client.PylonReadout;
import com.zerotheabsolute.quantumflux.network.PylonSyncPayload;
import com.zerotheabsolute.quantumflux.util.ConnectionStatus;
import net.minecraft.core.BlockPos;
import com.zerotheabsolute.quantumflux.client.PylonStatus;
import com.zeromods.core.client.ModelPreview;
import com.zeromods.core.tutorial.TutorialTimeline;
import com.zerotheabsolute.quantumflux.init.QFDataComponents;
import com.zerotheabsolute.quantumflux.init.QFItems;
import com.zerotheabsolute.quantumflux.item.UpgradeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import static com.zerotheabsolute.quantumflux.client.tutorial.FluxTutorialScreen.*;

final class FluxTutorialScenes {
    static final double STEP_SECONDS = 6;
    private static final String[] CHAPTERS = {"setup", "linking", "power", "status", "upgrades"};
    private static final ResourceLocation BACKDROP = ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/gui/tutorial_forest.png");
    private static final PylonStatus[] STATES = {PylonStatus.UNLINKED, PylonStatus.NO_POWER,
            PylonStatus.TRANSFERRING, PylonStatus.STANDBY, PylonStatus.PAUSED, PylonStatus.NETWORK_BUFFER};

    private FluxTutorialScenes() {}

    private static final double[] DURATIONS = {24, 30, 48, 36, 24};
    static double[] durations() { return DURATIONS.clone(); }
    static Component title(int chapter) { return text(CHAPTERS[chapter] + ".title"); }
    static int stepCount(int chapter) { return (int) (DURATIONS[chapter] / STEP_SECONDS); }
    static int step(int chapter, double time) { return Math.min(stepCount(chapter) - 1, (int) (time / STEP_SECONDS)); }
    static Component caption(int chapter, double time) {
        return text(CHAPTERS[chapter] + ".step" + (step(chapter, time) + 1));
    }

    static void render(GuiGraphics graphics, int chapter, double time) {
        // A diagram uses the real item models; the generic FE nodes do not imply a vanilla machine accepts FE.
        graphics.pose().pushPose();
        graphics.pose().scale(480f / 3440, 180f / 1290, 1);
        graphics.blit(BACKDROP, 0, 0, 0, 0, 3440, 1290, 3440, 1440);
        graphics.pose().popPose();
        graphics.fill(0, 0, 480, 180, 0x77071319);
        int step = step(chapter, time);
        switch (chapter) {
            case 0 -> setup(graphics, step, time);
            case 1 -> linking(graphics, step, time);
            case 2 -> power(graphics, step, time);
            case 3 -> status(graphics, step, time);
            case 4 -> upgrades(graphics, step, time);
            default -> throw new IllegalArgumentException("Unknown tutorial chapter");
        }
        int markersLeft = (480 - (stepCount(chapter) * 10 - 4)) / 2;
        for (int index = 0; index < stepCount(chapter); index++) {
            graphics.fill(markersLeft + index * 10, 171, markersLeft + 6 + index * 10, 174, index == step ? ACCENT : 0xFF40565C);
        }
    }

    private static void setup(GuiGraphics graphics, int step, double time) {
        double local = time % STEP_SECONDS;
        if (step == 0) {
            model(graphics, local < 2 ? Assets.GADGET_OFF : Assets.GADGET, 240, 86, 111);
            control(graphics, true, 24, 17);
            cursor(graphics, 259, 81, local >= 2 && local < 2.65);
            label(graphics, Assets.GADGET.getHoverName(), 240, 150, TEXT);
        } else if (step == 1) {
            model(graphics, Assets.GADGET, 124, 90, 98);
            control(graphics, false, 24, 17);
            panel(graphics, 221, 23, 195, 128);
            if (local < 1.4) {
                demoButton(graphics, 244, 76, 149, Component.translatable("screen.quantumflux.networks.new"));
                cursor(graphics, 307, 85, local > 0.85);
            } else if (local < 4.9) {
                label(graphics, Component.translatable("screen.quantumflux.create.title"), 318, 35, ACCENT);
                graphics.drawString(Minecraft.getInstance().font, Component.translatable("screen.quantumflux.create.name"),
                        236, 53, TEXT, false);
                graphics.fill(236, 65, 400, 82, 0xFF060B0D);
                graphics.renderOutline(236, 65, 164, 17, ACCENT);
                String name = text("example_network").getString();
                int letters = Math.min(name.length(), (int) ((local - 1.4) * 5));
                graphics.drawString(Minecraft.getInstance().font, name.substring(0, letters), 241, 70, TEXT, false);
                for (int index = 0; index < SWATCHES.length; index++) {
                    int x = 236 + index * 21;
                    graphics.fill(x, 89, x + 16, 100, SWATCHES[index]);
                }
                demoButton(graphics, 236, 114, 164, Component.translatable("screen.quantumflux.action.create"));
                cursor(graphics, 311, 73 + (int) (49 * TutorialTimeline.transition(local, 3.1, 4.2)), local >= 4.2);
            } else {
                label(graphics, text("selected"), 318, 68, TEXT);
                label(graphics, text("example_network"), 318, 89, ACCENT);
            }
        } else if (step == 2) {
            model(graphics, Assets.GADGET, 125, 100, 86);
            model(graphics, Assets.PYLON, 334, 89 + 9 * (1 - TutorialTimeline.transition(local, 0, 1)), 124);
            control(graphics, false, 24, 17);
            double travel = TutorialTimeline.transition(local, .7, 2.1);
            cursor(graphics, 145 + (int) (185 * travel), 94, local >= 2.1 && local < 2.8);
            label(graphics, text("example_network"), 125, 151, ACCENT);
            label(graphics, local >= 2.1 ? text("example_network") : Assets.PYLON.getHoverName(), 334, 151,
                    local >= 2.1 ? ACCENT : TEXT);
        } else {
            double fill = TutorialTimeline.transition(local, 1.4, 5);
            node(graphics, 115, 96, text("source"), 1, COPPER);
            beam(graphics, 141, 96, 306, 96, TutorialTimeline.transition(local, 0, 1.4),
                    local >= 1.4 && fill < 1 ? time : -1, COPPER);
            label(graphics, text("input"), 224, 75, COPPER);
            model(graphics, Assets.PYLON, 331, 84, 119);
            graphics.fill(278, 144, 384, 150, 0xFF35464C);
            graphics.fill(278, 144, 278 + (int) (106 * fill), 150, ACCENT);
        }
    }

    private static final int[] SWATCHES = {ACCENT, 0xFF00CED1, 0xFF4169E1, 0xFF9B59B6,
            0xFFFF69B4, 0xFFFF4444, COPPER, TEXT};

    private static void linking(GuiGraphics graphics, int step, double time) {
        double local = time % STEP_SECONDS;
        boolean clicked = local >= 1.7;
        boolean first = step > 1 || (step == 1 && clicked);
        boolean second = (step == 2 && clicked) || (step == 3 && !clicked);
        if (first) beam(graphics, 185, 76, 334, 46,
                step == 1 ? TutorialTimeline.transition(local, 1.7, 2.45) : 1, -1, ACCENT);
        if (second) beam(graphics, 185, 76, 334, 127,
                step == 2 ? TutorialTimeline.transition(local, 1.7, 2.45) : 1, -1, ACCENT);
        node(graphics, 360, 46, text("machine"), 0, first ? ACCENT : MUTED);
        node(graphics, 360, 127, text("machine"), 0, second ? ACCENT : MUTED);
        model(graphics, Assets.PYLON, 180, 88, 130);
        model(graphics, Assets.GADGET, 66, 105, 67);
        if (step > 0 || clicked) {
            boolean done = step == 4 && clicked;
            label(graphics, text(done ? "linking_finished" : "linking_active"), 68, 151, done ? TEXT : ACCENT);
        }
        control(graphics, step == 0 || step == 3, 22, 14);
        int targetX = step == 0 ? 179 : step == 4 ? 254 : 360;
        int targetY = step == 0 ? 90 : step == 1 ? 46 : step == 4 ? 26 : 127;
        double travel = TutorialTimeline.transition(local, 0, 1.7);
        cursor(graphics, (int) (101 + (targetX - 101) * travel), (int) (90 + (targetY - 90) * travel),
                clicked && local < 2.35);
    }

    private static void inspection(GuiGraphics graphics, int step, double time) {
        var receiver = Assets.INPUTS[step];
        label(graphics, text("example"), 111, 12, MUTED);
        for (int i = 0; i < receiver.inputs().size(); i++) {
            var input = receiver.inputs().get(i);
            int y = 47 + i * 76;
            if (input.link().status().showsBeam()) {
                beam(graphics, 42, y - 15, 143, 85, 1, input.delivering() ? time : -1,
                        input.delivering() ? ACCENT : MUTED);
            }
            model(graphics, Assets.PYLON, 40, y, 53);
            label(graphics, Component.translatable("overlay.quantumflux.source", input.pos().getX(),
                    input.pos().getY(), input.pos().getZ()), 61, y + 32, TEXT);
        }
        node(graphics, 169, 85, text("machine"), step == 3 ? 1 : Math.min(.6, .2 + (time - 24) / 30.0), ACCENT);
        label(graphics, Assets.GADGET.getHoverName(), 342, 9, TEXT);
        panel(graphics, 318, 23, 48, 48);
        graphics.pose().pushPose();
        graphics.pose().translate(322, 27, 0);
        graphics.pose().scale(1.25f, 1.25f, 1);
        graphics.setColor(0.32f, 0.94f, 1, 1);
        graphics.blit(Assets.DISPLAYS[step], 0, 0, 0, 0, 32, 32, 32, 32);
        graphics.setColor(1, 1, 1, 1);
        graphics.pose().popPose();
        graphics.pose().pushPose();
        graphics.pose().translate(224, 67, 0);
        PylonReadout.renderReceiver(graphics, Minecraft.getInstance(), receiver, text("machine"), 221);
        graphics.pose().popPose();
    }

    private static ClientDataCache.Receiver example(ConnectionStatus first, ConnectionStatus second) {
        BlockPos machine = new BlockPos(8, -59, 14);
        var left = exampleInput(4, machine, first);
        var right = exampleInput(8, machine, second);
        return new ClientDataCache.Receiver(machine, java.util.List.of(left, right),
                left.link().lastTransferred() + right.link().lastTransferred(), left);
    }

    private static ClientDataCache.Input exampleInput(int x, BlockPos target, ConnectionStatus state) {
        int rate = state == ConnectionStatus.TRANSFERRING ? 125 : 0;
        return new ClientDataCache.Input(new BlockPos(x, -60, 8),
                new PylonSyncPayload.ConnectionEntry(target, "", rate, state), ACCENT);
    }

    private static void power(GuiGraphics graphics, int step, double time) {
        if (step >= 4) {
            inspection(graphics, step - 4, time);
            return;
        }
        double local = time % STEP_SECONDS;
        boolean sharing = step >= 1;
        boolean loaded = step < 3 || local >= 2.6;
        double fill = step < 2 ? 0 : step == 2 ? TutorialTimeline.transition(local, 0, 4.25) : 0.36 + 0.64 * TutorialTimeline.transition(local, 2.6, 5.6);
        boolean sending = step >= 2 && loaded && fill < 1;
        label(graphics, text("example"), 76, 18, MUTED);
        node(graphics, 45, 88, text("source"), 1, COPPER);
        beam(graphics, 71, 88, 141, 88, 1, (step == 0 && local < 5.2) || sending ? time : -1, COPPER);
        label(graphics, text("input"), 103, 70, COPPER);
        model(graphics, Assets.PYLON, 158, 88, 110);
        if (sharing) {
            model(graphics, Assets.PYLON, 291, 88, 110);
            label(graphics, text("example_network"), 158, 150, ACCENT);
            label(graphics, text("example_network"), 291, 150, ACCENT);
        }
        if (step == 0) {
            double stored = TutorialTimeline.transition(local, .25, 5.2);
            graphics.fill(115, 135, 201, 141, 0xFF35464C);
            graphics.fill(115, 135, 115 + (int) (86 * stored), 141, ACCENT);
        }
        if (step == 1) {
            double share = TutorialTimeline.transition(local, .6, 3.7) * .5;
            for (int index = 0; index < 2; index++) {
                int x = 115 + 133 * index;
                graphics.fill(x, 135, x + 86, 141, 0xFF35464C);
                graphics.fill(x, 135, x + (int) (86 * (index == 0 ? 1 - share : share)), 141, ACCENT);
            }
        }
        if (step >= 2) {
            if (loaded) {
                beam(graphics, 307, 87, 389, 87, 1, sending ? time : -1, sending ? ACCENT : MUTED);
                node(graphics, 415, 87, text("machine"), fill, ACCENT);
                label(graphics, text(sending ? "accepting" : "full"), 416, 51, sending ? ACCENT : TEXT);
            } else {
                graphics.renderOutline(388, 70, 54, 34, MUTED);
                label(graphics, text("unloaded"), 415, 83, TEXT);
                label(graphics, text("loaded_only"), 401, 119, MUTED);
            }
        }
    }

    private static void status(GuiGraphics graphics, int step, double time) {
        PylonStatus state = STATES[step];
        model(graphics, Assets.PYLON, 110, 92, 134);
        panel(graphics, 215, 25, 231, 134);
        graphics.fill(229, 46, 234, 51, state.color());
        graphics.drawString(Minecraft.getInstance().font, state.label(), 241, 44, state.color(), false);
        var font = Minecraft.getInstance().font;
        var lines = font.split(state.hint(), 202);
        int hintY = 60;
        for (var line : lines) {
            graphics.drawString(font, line, 229, hintY, TEXT, false);
            hintY += font.lineHeight;
        }
        int barY = Math.max(119, hintY + 6);
        graphics.fill(229, barY, 431, barY + 7, 0xFF25363B);
        double fill = step == 0 || step == 1 ? 0 : step == 2 ? .45 + Math.sin(time) * .1 : .8;
        graphics.fill(229, barY, 229 + (int) (202 * fill), barY + 7, state.color());
        label(graphics, text("example"), 330, barY + 16, MUTED);
        if (state == PylonStatus.TRANSFERRING) beam(graphics, 141, 88, 203, 88, 1, time, state.color());
    }

    private static void upgrades(GuiGraphics graphics, int step, double time) {
        model(graphics, Assets.PYLON, 92, 92, 130);
        graphics.pose().pushPose();
        graphics.pose().translate(221, 5, 0);
        graphics.pose().scale(.74f, .74f, 1);
        panel(graphics, 0, 0, 244, 218);
        graphics.fill(1, 1, 243, 22, 0xFF2B3034);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("screen.quantumflux.upgrades.title"), 8, 7, TEXT, false);
        demoButton(graphics, 194, 3, 44, Component.translatable("gui.back"));
        for (int index = 0; index < 4; index++) {
            int x = 27 + index * 60;
            label(graphics, Component.translatable("screen.quantumflux.upgrade_slot." + UpgradeType.values()[index].key()), x, 26, MUTED);
            panel(graphics, x - 9, 38, 18, 18);
            if (index <= step && (index < step || time % STEP_SECONDS >= 2)) {
                graphics.renderItem(Assets.UPGRADES[index], x - 8, 39);
            }
            if (index == step) graphics.renderOutline(x - 9, 38, 18, 18, ACCENT);
        }
        graphics.drawWordWrap(Minecraft.getInstance().font, Component.translatable("tooltip.quantumflux.upgrade." + UpgradeType.values()[step].key()), 8, 67, 228, TEXT);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("container.inventory"), 41, 121, MUTED, false);
        for (int row = 0; row < 4; row++) for (int col = 0; col < 9; col++) {
            int y = row < 3 ? 132 + row * 18 : 190;
            panel(graphics, 40 + col * 18, y, 18, 18);
        }
        double progress = TutorialTimeline.transition(time % STEP_SECONDS, .7, 2);
        int itemX = (int) (49 + step * 18 + (27 + step * 60 - 49 - step * 18) * progress);
        int itemY = (int) (141 - 94 * progress);
        if (time % STEP_SECONDS < 2) graphics.renderItem(Assets.UPGRADES[step], itemX - 8, itemY - 8);
        cursor(graphics, itemX + 4, itemY + 2, time % STEP_SECONDS < .7 || time % STEP_SECONDS >= 2 && time % STEP_SECONDS < 2.8);
        graphics.pose().popPose();
    }

    private static void model(GuiGraphics graphics, ItemStack stack, double x, double y, double size) {
        ModelPreview.item(graphics, stack, x, y, size);
    }

    private static void demoButton(GuiGraphics graphics, int x, int y, int width, Component label) {
        Button.builder(label, ignored -> {}).bounds(x, y, width, 17).build().render(graphics, -1, -1, 0);
    }

    private static void cursor(GuiGraphics graphics, int x, int y, boolean pressed) {
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        graphics.fill(x, y, x + 2, y + 12, 0xFF202020);
        graphics.fill(x + 2, y + 2, x + 4, y + 10, 0xFF202020);
        graphics.fill(x + 4, y + 4, x + 7, y + 8, 0xFF202020);
        graphics.fill(x + 1, y + 1, x + 2, y + 10, TEXT);
        graphics.fill(x + 2, y + 2, x + 3, y + 8, TEXT);
        graphics.fill(x + 3, y + 4, x + 5, y + 7, TEXT);
        if (pressed) graphics.renderOutline(x - 4, y - 4, 18, 18, COPPER);
        graphics.pose().popPose();
    }

    private static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xFF18262C);
        graphics.renderOutline(x, y, width, height, 0xFF40565C);
    }

    private static void node(GuiGraphics graphics, int x, int y, Component label, double stored, int color) {
        panel(graphics, x - 26, y - 17, 52, 34);
        graphics.renderOutline(x - 26, y - 17, 52, 34, color);
        label(graphics, Component.literal("FE"), x, y - 10, color);
        graphics.fill(x - 18, y + 4, x + 18, y + 8, 0xFF35464C);
        graphics.fill(x - 18, y + 4, x - 18 + (int) (36 * stored), y + 8, color);
        label(graphics, label, x, y + 21, MUTED);
    }

    private static void label(GuiGraphics graphics, Component value, int x, int y, int color) {
        graphics.drawCenteredString(Minecraft.getInstance().font, value, x, y, color);
    }

    private static void control(GuiGraphics graphics, boolean sneak, int x, int y) {
        var options = Minecraft.getInstance().options;
        Component keys = sneak ? text("sneak_use", options.keyShift.getTranslatedKeyMessage(), options.keyUse.getTranslatedKeyMessage())
                : text("use", options.keyUse.getTranslatedKeyMessage());
        graphics.drawString(Minecraft.getInstance().font, keys, x, y, COPPER, false);
    }

    private static void beam(GuiGraphics graphics, int x1, int y1, int x2, int y2, double progress, double time, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (y1 == y2 && x2 >= x1) {
            graphics.fill(x1, y1, x1 + (int) (steps * progress) + 1, y1 + 1, color);
        } else {
            for (int step = 0; step <= steps * progress; step++) {
                double fraction = step / (double) Math.max(1, steps);
                int x = (int) Math.round(x1 + (x2 - x1) * fraction);
                int y = (int) Math.round(y1 + (y2 - y1) * fraction);
                graphics.fill(x, y, x + 1, y + 1, color);
            }
        }
        if (time < 0) return;
        for (int pulse = 0; pulse < 2; pulse++) {
            double fraction = (time * .5 + pulse * .5) % 1;
            if (fraction > progress) continue;
            int x = (int) Math.round(x1 + (x2 - x1) * fraction);
            int y = (int) Math.round(y1 + (y2 - y1) * fraction);
            int tail = Math.max(x1, x - 10);
            int front = Math.min(x2, x + 2);
            graphics.fill(tail, y - 2, front, y + 3, (color & 0xFFFFFF) | 0x45000000);
            graphics.fill(Math.max(tail, x - 6), y - 1, front, y + 2, color);
            graphics.fill(Math.max(tail, x - 2), y - 1, front, y + 2, TEXT);
        }
    }

    private static final class Assets {
        static final ClientDataCache.Receiver[] INPUTS = {
                example(ConnectionStatus.TRANSFERRING, ConnectionStatus.PAUSED),
                example(ConnectionStatus.TRANSFERRING, ConnectionStatus.TRANSFERRING),
                example(ConnectionStatus.PAUSED, ConnectionStatus.PAUSED),
                example(ConnectionStatus.FULL, ConnectionStatus.FULL)
        };
        static final ResourceLocation[] DISPLAYS = {
                ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/item/gadget_flow.png"),
                ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/item/gadget_flow.png"),
                ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/item/gadget_paused.png"),
                ResourceLocation.fromNamespaceAndPath("quantumflux", "textures/item/gadget_full.png")
        };
        static final ItemStack PYLON = new ItemStack(QFItems.QUANTUM_PYLON.get());
        static final ItemStack GADGET_OFF = new ItemStack(QFItems.QUANTUM_GADGET.get());
        static final ItemStack GADGET = GADGET_OFF.copy();
        static final ItemStack[] UPGRADES = {new ItemStack(QFItems.RANGE_UPGRADE.get()),
                new ItemStack(QFItems.CAPACITY_UPGRADE.get()), new ItemStack(QFItems.THROUGHPUT_UPGRADE.get()),
                new ItemStack(QFItems.BUFFER_UPGRADE.get())};
        static { GADGET.set(QFDataComponents.GADGET_ACTIVE.get(), true); }
    }
}
