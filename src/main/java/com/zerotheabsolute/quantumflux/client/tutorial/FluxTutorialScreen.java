package com.zerotheabsolute.quantumflux.client.tutorial;
import com.zeromods.core.client.TutorialScreen;
import com.zeromods.core.tutorial.TutorialLesson;
import com.zeromods.core.tutorial.TutorialScene;
import com.zeromods.core.ui.UiTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;
public final class FluxTutorialScreen {
    static final int ACCENT = UiTheme.FLUX.accent();
    static final int COPPER = UiTheme.FLUX.border();
    static final int TEXT = UiTheme.FLUX.text();
    static final int MUTED = UiTheme.FLUX.muted();

    private FluxTutorialScreen() {}

    static Component text(String key, Object... values) { return Component.translatable("screen.quantumflux.guide." + key, values); }

    private static final class Chapter implements TutorialScene<GuiGraphics, Component> {
        private final int index;
        private final List<Component> lines;
        private final double[] ends;

        Chapter(int index) {
            this.index = index;
            int count = FluxTutorialScenes.stepCount(index);
            lines = new ArrayList<>(count);
            ends = new double[count];
            double end = 0;
            for (int step = 0; step < count; step++) {
                Component caption = FluxTutorialScenes.caption(index, step * FluxTutorialScenes.STEP_SECONDS);
                lines.add(caption);
                end += readingTime(caption);
                ends[step] = end;
            }
        }

        private static double readingTime(Component caption) {
            String line = caption.getString();
            long characters = line.codePoints().filter(code -> switch (Character.UnicodeScript.of(code)) {
                case HAN, HIRAGANA, KATAKANA, HANGUL -> true;
                default -> false;
            }).count();
            long words = java.util.Arrays.stream(line.trim().split("\\s+"))
                    .filter(word -> word.codePoints().anyMatch(c -> Character.isDigit(c)
                            || Character.UnicodeScript.of(c) == Character.UnicodeScript.LATIN
                            || Character.UnicodeScript.of(c) == Character.UnicodeScript.CYRILLIC))
                    .count();
            long pauses = line.codePoints().filter(c -> ",;:.!?、，；：。！？".indexOf(c) >= 0).count();
            double seconds = .5 + words / 3.1 + characters / 6.5 + Math.min(1, Math.max(0, pauses - 1) * .25);
            return Math.max(FluxTutorialScenes.STEP_SECONDS, Math.ceil(seconds * 2) / 2);
        }

        private int step(double time) {
            int i = 0;
            while (i + 1 < ends.length && time >= ends[i]) i++;
            return i;
        }

        public String id() { return "quantumflux:chapter_" + index; }
        public Component title() { return FluxTutorialScenes.title(index); }
        public double durationSeconds() { return ends[ends.length - 1]; }
        public Component caption(double time) { return lines.get(step(time)); }
        public List<Component> captions() { return lines; }

        public void render(GuiGraphics graphics, double time) {
            int i = step(time);
            double start = i == 0 ? 0 : ends[i - 1];
            double progress = (time - start) / (ends[i] - start);
            FluxTutorialScenes.render(graphics, index, (i + progress) * FluxTutorialScenes.STEP_SECONDS);
        }
    }

    public static void open(Screen parent, int chapter) {
        var scenes = new ArrayList<TutorialScene<GuiGraphics, Component>>();
        for (int i = 0; i < FluxTutorialScenes.chapterCount(); i++) scenes.add(new Chapter(i));
        Minecraft.getInstance().setScreen(new TutorialScreen(parent, text("title"), text("help"),
                new TutorialLesson<>("quantumflux:guide", 2, scenes), UiTheme.FLUX, chapter));
    }
}
