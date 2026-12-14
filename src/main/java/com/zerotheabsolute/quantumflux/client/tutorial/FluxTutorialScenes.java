package com.zerotheabsolute.quantumflux.client.tutorial;

import com.zerotheabsolute.quantumflux.client.ClientDataCache;
import com.zerotheabsolute.quantumflux.client.screen.NetworkExample;
import com.zerotheabsolute.quantumflux.client.screen.BeamPreview;
import com.zerotheabsolute.quantumflux.util.BeamStyle;
import com.zerotheabsolute.quantumflux.client.PylonReadout;
import com.zerotheabsolute.quantumflux.network.PylonSyncPayload;
import com.zerotheabsolute.quantumflux.util.ConnectionStatus;
import com.zerotheabsolute.quantumflux.util.RedstoneMode;
import net.minecraft.core.BlockPos;
import com.zerotheabsolute.quantumflux.client.PylonStatus;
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

import static com.zerotheabsolute.quantumflux.client.tutorial.GuideEquipment.*;
import static com.zerotheabsolute.quantumflux.client.tutorial.FluxTutorialScreen.*;

final class FluxTutorialScenes {
    static final double STEP_SECONDS = 7;
    private static final String[] CHAPTERS = {"setup", "linking", "power", "status", "upgrades",
            "overview", "pylons", "beams", "access", "members"};
    private static final PylonStatus[] STATES = {PylonStatus.UNLINKED, PylonStatus.NO_POWER,
            PylonStatus.TRANSFERRING, PylonStatus.STANDBY, PylonStatus.NETWORK_BUFFER};

    private FluxTutorialScenes() {}

    private static final int[] STEPS = {5, 6, 11, 8, 5, 2, 3, 3, 3, 2};
    static int chapterCount() { return CHAPTERS.length; }
    static Component title(int chapter) { return text(CHAPTERS[chapter] + ".title"); }
    static int stepCount(int chapter) { return STEPS[chapter]; }
    static int step(int chapter, double time) { return Math.min(stepCount(chapter) - 1, (int) (time / STEP_SECONDS)); }
    static Component caption(int chapter, double time) {
        return text(CHAPTERS[chapter] + ".step" + (step(chapter, time) + 1));
    }

    static void render(GuiGraphics graphics, int chapter, double time) {
        room(graphics);
        time = Math.max(0, Math.min(time, stepCount(chapter) * STEP_SECONDS - .001));
        int step = step(chapter, time);
        switch (chapter) {
            case 0 -> setup(graphics, step, time);
            case 1 -> linking(graphics, step, time);
            case 2 -> power(graphics, step, time);
            case 3 -> status(graphics, step, time);
            case 4 -> upgrades(graphics, step, time);
            case 5 -> history(graphics, step, time % STEP_SECONDS);
            case 6 -> machines(graphics, step, time % STEP_SECONDS);
            case 7 -> styles(graphics, step, time % STEP_SECONDS);
            case 8 -> access(graphics, step, time % STEP_SECONDS);
            case 9 -> members(graphics, step, time % STEP_SECONDS);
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
            overview(graphics, local);
        } else if (step == 1) {
            model(graphics, local < 2 ? Assets.GADGET_OFF : Assets.GADGET, 240, 86, 111);
            control(graphics, true, 24, 17);
            label(graphics, text(local < 2 ? "toggle_off" : "toggle_on"), 334, 81, local < 2 ? MUTED : ACCENT);
            cursor(graphics, 259, 81, local >= 2 && local < 2.65);
            label(graphics, Assets.GADGET.getHoverName(), 240, 150, TEXT);
        } else if (step == 2) {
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
        } else if (step == 3) {
            model(graphics, Assets.GADGET, 125, 100, 86);
            model(graphics, Assets.PYLON, 334, 79 - 12 * (1 - TutorialTimeline.transition(local, .1, .9)), 99);
            control(graphics, false, 24, 17);
            double travel = TutorialTimeline.transition(local, .7, 2.1);
            cursor(graphics, 145 + (int) (185 * travel), 94, local >= 2.1 && local < 2.8);
            label(graphics, text("example_network"), 125, 151, ACCENT);
            label(graphics, local >= 2.1 ? text("example_network") : Assets.PYLON.getHoverName(), 334, 151,
                    local >= 2.1 ? ACCENT : TEXT);
        } else {
            powerInput(graphics, local);
        }
    }

    private static final int[] SWATCHES = {ACCENT, 0xFF00CED1, 0xFF4169E1, 0xFF9B59B6,
            0xFFFF69B4, 0xFFFF4444, COPPER, TEXT};

    private static void overview(GuiGraphics g, double t) {
        double input = TutorialTimeline.transition(t, .4, 2.3);
        boolean sending = t >= 2.3;
        if (input > 0) cable(g, 80, 100, 87 + (int) (126 * input), t);
        if (sending) beam(g, 252, 60, 394, 78, TutorialTimeline.transition(t, 2.3, 3.1), t - 2.3, ACCENT);
        generator(g, 53, 100);
        furnace(g, 418, 78, t > 3.45);
        shadow(g, 232, 137, 33);
        model(g, Assets.PYLON, 232, 80, 102);
        label(g, Assets.PYLON.getHoverName(), 232, 146, TEXT);
        if (input > .6) label(g, text("input"), 141, 80, COPPER);
        if (sending) label(g, text("wireless"), 327, 44, ACCENT);
    }

    private static void powerInput(GuiGraphics g, double t) {
        double connect = TutorialTimeline.transition(t, 1.0, 2.25);
        double fill = TutorialTimeline.transition(t, 2.25, 5.9);
        if (connect > 0) cable(g, 111, 105, 118 + (int) (190 * connect), fill == 1 ? -1 : t);
        generator(g, 85, 105);
        label(g, text("input"), 205, 84, COPPER);
        model(g, Assets.PYLON, 328, 73, 100);
        meter(g, 328, 139, fill);
    }

    private static void linking(GuiGraphics g, int step, double time) {
        double local = time % STEP_SECONDS;
        boolean clicked = local >= 2.3;
        boolean first = step > 1 || step == 1 && clicked;
        boolean second = step == 2 && clicked || step == 3 && !clicked;
        boolean linking = (step > 0 || clicked) && (step < 4 || !clicked);
        if (step == 5) {
            boolean hidden = local >= 2.4;
            model(g, Assets.PYLON, 71, 81, 99);
            if (!hidden && local < 6.85) beam(g, 93, 59, 365, 69, 1, local, ACCENT);
            double stored = .72 + .28 * TutorialTimeline.transition(local, .2, 6.85);
            battery(g, 390, 69, stored);
            meter(g, 390, 117, stored, "charge");
            label(g, text("beam_path"), 223, 100, MUTED);
            demoButton(g, 160, 119, 126, Component.translatable(hidden
                    ? "screen.quantumflux.settings.beams_off" : "screen.quantumflux.settings.beams_on"));
            cursor(g, 207, 128, Math.abs(local - 2.4) < .33);
            return;
        }
        double grow = TutorialTimeline.transition(local, 2.3, 3.1);
        if (first) beam(g, 202, 69, 356, 42, step == 1 ? grow : 1, time, ACCENT);
        if (second) beam(g, 202, 69, 356, 126, step == 2 ? grow : 1, time, ACCENT);
        battery(g, 380, 42, !first ? 0 : .2 + .52 * TutorialTimeline.transition(time, STEP_SECONDS + 2.6, 5 * STEP_SECONDS));
        furnace(g, 380, 126, second && (step != 2 || local >= 3.1));
        label(g, text(first ? "connected" : "not_linked"), 437, 39, first ? ACCENT : MUTED);
        label(g, text(second ? "connected" : "not_linked"), 437, 123, second ? ACCENT : MUTED);
        model(g, Assets.PYLON, 183, 88, 96);
        model(g, Assets.GADGET, 67, 95, 70);
        label(g, text("links", (first ? 1 : 0) + (second ? 1 : 0)), 183, 148, TEXT);
        if (step > 0 || clicked) label(g, text(linking ? "linking_active" : "linking_finished"),
                67, 148, linking ? ACCENT : TEXT);
        control(g, step == 0 || step == 3, 15, 12);
        int x = step == 0 ? 179 : step == 4 ? 276 : 380;
        int y = step == 0 ? 90 : step == 1 ? 46 : step == 4 ? 97 : 127;
        double move = TutorialTimeline.transition(local, .7, 2.3);
        if (local < 3.4) cursor(g, (int) (95 + (x - 95) * move),
                (int) (90 + (y - 90) * move), clicked && local < 2.85);
    }

    private static void inspection(GuiGraphics graphics, int step, double time) {
        boolean filling = step == 3 && time % STEP_SECONDS < 3;
        int reading = filling ? 1 : step;
        var receiver = Assets.INPUTS[reading];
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
        double stored = step == 3 ? .79 + .21 * TutorialTimeline.transition(time % STEP_SECONDS, 0, 3)
                : step == 2 ? .79 : .2 + .59 * (time / STEP_SECONDS - 4) / 2;
        battery(graphics, 169, 85, stored);
        label(graphics, Assets.GADGET.getHoverName(), 342, 9, TEXT);
        panel(graphics, 318, 23, 48, 48);
        graphics.pose().pushPose();
        graphics.pose().translate(322, 27, 0);
        graphics.pose().scale(1.25f, 1.25f, 1);
        graphics.setColor(0.32f, 0.94f, 1, 1);
        graphics.blit(Assets.DISPLAYS[reading], 0, 0, 0, 0, 32, 32, 32, 32);
        graphics.setColor(1, 1, 1, 1);
        graphics.pose().popPose();
        graphics.pose().pushPose();
        graphics.pose().translate(224, 67, 0);
        PylonReadout.renderReceiver(graphics, Minecraft.getInstance(), receiver, text("battery"), 221);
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

    private static void power(GuiGraphics g, int step, double time) {
        if (step >= 8) {
            priority(g, step - 8, time % STEP_SECONDS);
            return;
        }
        if (step >= 4) {
            inspection(g, step - 4, time);
            return;
        }
        double local = time % STEP_SECONDS;
        boolean loaded = step < 3 || local >= 3;
        double charge = step < 2 ? 0 : step == 2 ? TutorialTimeline.transition(local, .55, 4.7)
                : .4 + .6 * TutorialTimeline.transition(local, 3, 5.95);
        boolean sending = step >= 2 && loaded && charge < 1;
        double stored = step == 0 ? 1 : .5;
        double share = step == 0 ? 0 : step == 1 ? TutorialTimeline.transition(local, .8, 4.7) * .5 : .5;
        cable(g, 77, 98, 129, sending ? time : -1);
        generator(g, 51, 98);
        label(g, text("input"), 77, 55, COPPER);
        if (step >= 2) {
            if (loaded) beam(g, 306, 56, 394, 78, 1, sending ? time : -1, sending ? ACCENT : MUTED);
            if (loaded) {
                battery(g, 418, 78, charge);
                label(g, text(sending ? "accepting" : "full"), 418, 33, sending ? ACCENT : TEXT);
            } else {
                g.renderOutline(395, 54, 46, 46, MUTED);
                label(g, text("unloaded"), 418, 110, TEXT);
            }
        }
        model(g, Assets.PYLON, 147, 79, 89);
        model(g, Assets.PYLON, 286, 79, 89);
        label(g, text("example_network"), 147, 12, ACCENT);
        label(g, step == 0 && local < 3.5 ? text("unassigned") : text("example_network"), 286, 12, step == 0 && local < 3.5 ? MUTED : ACCENT);
        meter(g, 147, 139, step == 1 ? 1 - share : stored);
        meter(g, 286, 139, share);
        if (step == 0) {
            model(g, Assets.GADGET, 408, 77, 72);
            control(g, false, 373, 133);
            if (local < 4.5) cursor(g, 384 - (int) (95 * TutorialTimeline.transition(local, 1.2, 3.5)), 82, local > 3.5 && local < 4.1);
        }
        if (step == 1) label(g, text("shared"), 217, 40, TEXT);
    }

    private static final String[] MODES = {"equal", "round_robin", "nearest_first"};

    private static void priority(GuiGraphics g, int mode, double t) {
        label(g, Component.translatable("screen.quantumflux.priority." + MODES[mode]), 80, 12, ACCENT);
        label(g, text("budget"), 80, 147, TEXT);
        model(g, Assets.PYLON, 80, 80, 96);
        int cycle = (int) (t / 1.75);
        boolean batteryFirst = mode != 1 || (cycle & 1) == 0;
        int near = mode == 0 ? 100 : batteryFirst ? 200 : 0;
        int far = 200 - near;
        if (near > 0) beam(g, 99, 61, 217, 44, 1, t, ACCENT);
        if (far > 0) beam(g, 99, 61, 363, 122, 1, t, ACCENT);
        double delivered = mode == 0 ? t * .5 : mode == 2 ? t :
                (cycle + 1) / 2 * 1.75 + (batteryFirst ? t % 1.75 : 0);
        battery(g, 241, 44, .2 + .75 * delivered / STEP_SECONDS);
        furnace(g, 387, 122, far > 0);
        label(g, text("packet", near), 302, 39, near > 0 ? ACCENT : MUTED);
        label(g, text("packet", far), 446, 119, far > 0 ? ACCENT : MUTED);
        label(g, text("cycle", cycle + 1), 208, 146, TEXT);
    }

    private static void status(GuiGraphics g, int step, double time) {
        double t = time % STEP_SECONDS;
        boolean signal = t >= 2.5 && t < 5.55;
        var rule = step == 5 ? RedstoneMode.WHEN_POWERED : step == 6 ? RedstoneMode.WHEN_UNPOWERED : RedstoneMode.IGNORE;
        boolean switching = step >= 5;
        boolean sending = switching ? rule.allows(signal) : step == 2;
        PylonStatus state = switching ? sending ? PylonStatus.TRANSFERRING : PylonStatus.PAUSED : STATES[step];
        int color = state.color();
        label(g, state.label(), 240, 11, color);
        label(g, text("output", sending ? 125 : 0), 240, 30, TEXT);
        boolean saved = step != 0 && step != 4;
        if (sending || step == 3 || step == 1) {
            beam(g, 121, 64, 346, 78, 1, sending ? t : -1, sending ? ACCENT : MUTED);
        }
        model(g, Assets.PYLON, 101, 84, 90);
        double share = .6 * TutorialTimeline.transition(t, .8, 4.7);
        double buffer = step <= 1 ? 0 : step == 2 ? .8 * TutorialTimeline.transition(t, 0, 5.2)
                : step == 4 ? 1 - share / 2 : .8;
        meter(g, 101, 139, buffer);
        if (step == 4) {
            model(g, Assets.PYLON, 370, 84, 90);
            meter(g, 370, 139, .4 + share / 2);
            label(g, text("example_network"), 101, 15, ACCENT);
            label(g, text("example_network"), 370, 15, ACCENT);
            label(g, text("links", 0), 238, 85, TEXT);
        } else {
            if (step == 3) battery(g, 370, 78, 1);
            else furnace(g, 370, 78, sending);
            label(g, text(step == 3 ? "full" : saved ? "connected" : "not_linked"), 370, 31, saved ? ACCENT : MUTED);
            if (!switching) {
                if (step == 0) {
                    model(g, Assets.GADGET, 238, 89, 56);
                    control(g, t < 3.5, 170, 46);
                    double aim = TutorialTimeline.transition(t, 3.5, 5.6);
                    cursor(g, 110 + (int) (255 * aim), 84, t >= 1.8 && t < 2.3);
                }
                if (step == 1 || step == 2) {
                    if (step == 2) cable(g, 124, 117, 202, t);
                    generator(g, 223, 110);
                }
                label(g, text("links", saved ? 1 : 0), 240, 153, TEXT);
            }
        }
        if (!switching) return;
        label(g, Component.translatable("screen.quantumflux.redstone.control", rule.label()), 235, 103, TEXT);
        int red = signal ? 0xFFFF6249 : 0xFF78292B;
        g.fill(125, 119, 220, 122, red);
        g.fill(220, 115, 239, 126, 0xFF788189);
        g.fill(222, 117, 237, 124, 0xFF3D474F);
        g.fill(signal ? 230 : 222, 116, signal ? 238 : 230, 123, signal ? 0xFFFFA584 : MUTED);
        label(g, text(signal ? "signal_on" : "signal_off"), 282, 117, signal ? 0xFFFFA584 : MUTED);
    }

    private static Component stat(String name, Object... values) {
        return Component.translatable("screen.quantumflux.upgrades." + name, values);
    }

    private static void upgradeIntro(GuiGraphics g, double t) {
        boolean opened = t >= 2;
        boolean installed = t >= 4.7;
        model(g, Assets.PYLON, 103, 79, 106);
        control(g, false, 59, 145);
        if (opened) {
            panel(g, 215, 31, 226, 113);
            label(g, Component.translatable(installed ? "screen.quantumflux.upgrades.title"
                    : "screen.quantumflux.tab.pylons"), 328, 44, TEXT);
            if (!installed) {
                label(g, text("links", 1), 328, 70, MUTED);
                demoButton(g, 271, 105, 119, stat("open"));
            } else {
                for (int i = 0; i < 4; i++) {
                    model(g, Assets.UPGRADES[i], 248 + i * 53, 84, 23);
                    label(g, Component.translatable("screen.quantumflux.upgrade_slot." + Assets.TYPES[i].key()),
                            248 + i * 53, 110, MUTED);
                }
            }
        }
        double move = TutorialTimeline.transition(t, 2.2, 4.16);
        if (!installed) cursor(g, 106 + (int) (207 * move), 90 + (int) (21 * move),
                t > 1.6 && t < 2.2 || t > 4.2);
    }

    private static void upgrades(GuiGraphics graphics, int step, double time) {
        if (step == 0) {
            upgradeIntro(graphics, time % STEP_SECONDS);
            return;
        }
        step--;
        model(graphics, Assets.UPGRADES[step], 101, 56, 55);
        label(graphics, Assets.UPGRADES[step].getHoverName(), 101, 95, TEXT);
        label(graphics, text("baseline"), 55, 119, MUTED);
        label(graphics, text("installed"), 151, 119, MUTED);
        label(graphics, Assets.BEFORE[step], 55, 135, TEXT);
        if (time % STEP_SECONDS >= 2) {
            label(graphics, Assets.AFTER[step], 151, 135, ACCENT);
        }
        label(graphics, text("stats"), 101, 155, MUTED);
        graphics.pose().pushPose();
        graphics.pose().translate(242, 5, 0);
        graphics.pose().scale(.74f, .74f, 1);
        panel(graphics, 0, 0, 244, 218);
        graphics.fill(1, 1, 243, 22, 0xFF2B3034);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable("screen.quantumflux.upgrades.title"), 8, 7, TEXT, false);
        demoButton(graphics, 194, 3, 44, Component.translatable("gui.back"));
        for (int index = 0; index < 4; index++) {
            int x = 27 + index * 60;
            label(graphics, Component.translatable("screen.quantumflux.upgrade_slot." + Assets.TYPES[index].key()), x, 26, MUTED);
            panel(graphics, x - 9, 38, 18, 18);
            if (index <= step && (index < step || time % STEP_SECONDS >= 2)) {
                graphics.renderItem(Assets.UPGRADES[index], x - 8, 39);
            }
            if (index == step) graphics.renderOutline(x - 9, 38, 18, 18, ACCENT);
        }
        int level = time % STEP_SECONDS >= 2 ? 1 : 0;
        int range = UpgradeType.RANGE.effectiveValue(16, step > 0 ? 1 : level);
        int links = UpgradeType.CAPACITY.effectiveValue(20, step > 1 ? 1 : step == 1 ? level : 0);
        int speed = UpgradeType.THROUGHPUT.effectiveValue(10000, step > 2 ? 1 : step == 2 ? level : 0);
        int buffer = UpgradeType.BUFFER.effectiveValue(100000, step == 3 ? level : 0);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, stat("range", range), 8, 65, step == 0 ? ACCENT : TEXT);
        graphics.drawString(font, stat("links", 1, links), 128, 65, step == 1 ? ACCENT : TEXT);
        graphics.drawString(font, stat("output", PylonReadout.formatRate(speed)), 8, 80, step == 2 ? ACCENT : TEXT);
        graphics.drawString(font, stat("buffer", PylonReadout.formatEnergy(buffer)), 128, 80, step == 3 ? ACCENT : TEXT);
        graphics.drawString(font, stat("stored", PylonReadout.formatEnergy(50000)), 8, 94, TEXT);
        graphics.drawString(font, stat("help"), 8, 106, MUTED);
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

    private static Component ui(String key, Object... values) {
        return Component.translatable("screen.quantumflux." + key, values);
    }

    private static void history(GuiGraphics g, int step, double t) {
        label(g, ui("history.title"), 240, 15, TEXT);
        label(g, text("history_example"), 105, 154, MUTED);
        int second = step == 0 ? 2 + (int) (9 * TutorialTimeline.transition(t, 1.6, 4.2))
                : t < 3.5 ? 13 : 18;
        boolean gap = step == 1 && t < 3.5;
        int x = NetworkExample.history(g, second, gap);
        cursor(g, x, 110, false);
        if (step == 1) label(g, text(gap ? "gap" : "zero"), x, 23, gap ? COPPER : ACCENT);
    }

    private static final BlockPos CELL = new BlockPos(6, 64, 9);
    private static final BlockPos OVEN = new BlockPos(9, 64, 6);

    private static void machines(GuiGraphics g, int step, double t) {
        boolean removed = step == 2 && t >= 4.4;
        boolean confirm = step == 0 ? t >= 3 : step == 1 ? t < 2.7 : t >= 1.5 && !removed;
        label(g, ui("tab.pylons"), 170, 12, ACCENT);
        label(g, text("near"), 170, 28, MUTED);
        label(g, ui("pylons.connections", removed ? 1 : 2, 20), 170, 50, TEXT);
        demoButton(g, 16, 66, 311, NetworkExample.machine(text("battery"), CELL));
        if (!removed) demoButton(g, 16, 88, 311, NetworkExample.machine(text("furnace"), OVEN));
        if (confirm) {
            demoButton(g, 16, 126, 222, ui("pylons.confirm_one", NetworkExample.position(OVEN)));
            demoButton(g, 242, 126, 85, Component.translatable("gui.cancel"));
        }
        battery(g, 406, 45, .2 + .18 * (step + t / STEP_SECONDS));
        furnace(g, 406, 123, !removed);
        if (step == 0 && t < 3.9 || step == 2 && t < 1.9) {
            cursor(g, 146, 100, Math.abs(t - (step == 0 ? 3 : 1.5)) < .34);
        } else if (step == 1 && t < 3.2 || step == 2 && t >= 1.9 && t < 4.9) {
            double move = TutorialTimeline.transition(t, step == 1 ? .3 : 2, step == 1 ? 2.5 : 4);
            cursor(g, 146 + (int) ((step == 1 ? 133 : -56) * move), 100 + (int) (40 * move),
                    Math.abs(t - (step == 1 ? 2.7 : 4.4)) < .34);
        }
    }

    private static final BeamStyle[] STYLES = BeamStyle.values();
    private static void styles(GuiGraphics g, int step, double t) {
        int color = step == 0 && t < 3 ? ACCENT : SWATCHES[3];
        BeamStyle style = step == 0 ? BeamStyle.PULSE : step == 1 ? t < 3.5 ? BeamStyle.SOLID
                : BeamStyle.PULSE : BeamStyle.PARTICLE;
        boolean idle = step == 2 ? t >= 4.35 : step == 1 && t % 3.5 > 2.2;
        label(g, text("page", ui("tab.settings"), ui(step == 0 ? "settings.general" : "settings.beams")), 240, 9, TEXT);
        if (step == 0) {
            for (int i = 0; i < SWATCHES.length; i++) {
                int x = 142 + 25 * i;
                g.fill(x, 28, x + 21, 42, SWATCHES[i]);
                if (i == (t < 3 ? 0 : 3)) g.renderOutline(x - 2, 26, 25, 18, TEXT);
            }
            cursor(g, 151 + (int) (74 * TutorialTimeline.transition(t, .8, 3)), 33, Math.abs(t - 3) < .28);
        } else {
            for (BeamStyle choice : STYLES) {
                int x = 62 + 120 * choice.ordinal();
                demoButton(g, x, 24, 116, NetworkExample.style(choice));
                if (style == choice) g.fill(x, 42, x + 116, 44, ACCENT);
            }
        }
        if (style == BeamStyle.PARTICLE) {
            if (!idle) BeamPreview.particles(g, 112, 96, 252, (float) (t / 1.5 % 1), color);
        } else {
            beam(g, 112, 96, 364, 96, 1, idle || style == BeamStyle.SOLID ? -1 : t,
                    idle ? MUTED : color);
        }
        model(g, Assets.PYLON, 93, 104, 81);
        battery(g, 388, 98, idle ? 1 : step == 2 ? .2 + .8 * TutorialTimeline.transition(t, .1, 4.35)
                : step == 0 ? .2 + .4 * t / STEP_SECONDS : .2 + .8 * (t % 3.5) / 2.2);
        label(g, text(idle ? "full" : "accepting"), 388, 145, idle ? TEXT : ACCENT);
    }

    private static void entry(GuiGraphics g, String value, int x, int y, int width) {
        g.fill(x, y, x + width, y + 18, 0xFF060B0D);
        g.renderOutline(x, y, width, 18, MUTED);
        g.drawString(Minecraft.getInstance().font, value, x + 6, y + 5, TEXT, false);
    }

    private static void access(GuiGraphics g, int step, double t) {
        label(g, text("page", ui("tab.settings"), ui("settings.access")), 240, 12, TEXT);
        for (int i = 0; i < 3; i++) {
            int x = 62 + i * 120;
            demoButton(g, x, 37, 116, NetworkExample.access(i));
            if (i == step) g.fill(x, 56, x + 116, 58, ACCENT);
        }
        if (step < 2) {
            label(g, ui("role.owner"), 135, 92, TEXT);
            label(g, text("access_player"), 336, 92, TEXT);
            label(g, text("edits"), 135, 115, ACCENT);
            label(g, step == 1 ? ui("permission.read_only") : text("invisible"), 336, 115, MUTED);
            cursor(g, 114 + step * 120, 51, t < .55);
        } else {
            entry(g, "************".substring(0, Math.min(12, (int) (t * 4))), 62, 75, 264);
            demoButton(g, 330, 75, 88, ui("action.set"));
            if (t < 4.7) cursor(g, 167 + (int) (192 * TutorialTimeline.transition(t, 3, 4)), 88, t >= 4);
            else {
                label(g, text("password_join"), 180, 127, MUTED);
                label(g, ui("role.member"), 350, 127, ACCENT);
            }
        }
    }

    private static void members(GuiGraphics g, int step, double t) {
        String player = text("user").getString();
        boolean member = step == 0 ? t >= 4 : t < 3.4;
        var font = Minecraft.getInstance().font;
        g.drawString(font, ui("members.heading", member ? 1 : 0), 64, 15, ACCENT, false);
        g.drawString(font, ui("role.owner"), 64, 29, TEXT, false);
        String value = step == 1 || member ? "" : player.substring(0, Math.min((int) (t * 3), player.length()));
        entry(g, value, 64, 127, 264);
        if (value.isEmpty()) g.drawString(font, ui("members.player_hint"), 70, 132, MUTED, false);
        demoButton(g, 332, 127, 84, ui("members.add"));
        if (member) {
            demoButton(g, 64, 54, 352, ui("members.remove", player));
            label(g, text("edits"), 240, 90, ACCENT);
        } else g.drawString(font, ui("members.empty"), 64, 55, MUTED, false);
        if (step == 0 && t < 4.5) cursor(g, 148 + (int) (218 * TutorialTimeline.transition(t, 2.5, 3.9)), 139, t > 4);
        if (step == 1 && t < 3.9) cursor(g, 237, 67, Math.abs(t - 3.4) < .32);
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

    private static void control(GuiGraphics graphics, boolean sneak, int x, int y) {
        var options = Minecraft.getInstance().options;
        Component keys = sneak ? text("sneak_use", options.keyShift.getTranslatedKeyMessage(), options.keyUse.getTranslatedKeyMessage())
                : text("use", options.keyUse.getTranslatedKeyMessage());
        graphics.drawString(Minecraft.getInstance().font, keys, x, y, COPPER, false);
    }

    private static final class Assets {
        static final UpgradeType[] TYPES = UpgradeType.values();
        static final Component[] BEFORE = new Component[TYPES.length];
        static final Component[] AFTER = new Component[TYPES.length];

        static {
            int[] base = {16, 20, 10000, 100000};
            var format = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US);
            for (int i = 0; i < TYPES.length; i++) {
                BEFORE[i] = Component.literal(format.format(base[i]));
                AFTER[i] = Component.literal(format.format(TYPES[i].effectiveValue(base[i], 1)));
            }
        }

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
