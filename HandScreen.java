package handtweaks;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.Locale;
import java.util.function.Consumer;

public class HandScreen extends Screen {
    private boolean offHand = false;
    private int index;

    public HandScreen() {
        super(Text.literal("Hand Tweaks"));
    }

    @Override
    protected void init() {
        index = 0;
        Config c = Config.INSTANCE;
        Config.Hand h = offHand ? c.off : c.main;

        button(offHand ? "Рука: левая" : "Рука: правая", () -> { offHand = !offHand; clearAndInit(); });
        button("Анимация: " + c.anim, () -> {
            c.anim = Config.Anim.values()[(c.anim.ordinal() + 1) % Config.Anim.values().length];
            clearAndInit();
        });
        slider("X", -1, 1, h.x, v -> h.x = v);
        slider("Y", -1, 1, h.y, v -> h.y = v);
        slider("Z", -1, 1, h.z, v -> h.z = v);
        slider("Размер", 0.2f, 2, h.scale, v -> h.scale = v);
        slider("Поворот X", -180, 180, h.rotX, v -> h.rotX = v);
        slider("Поворот Y", -180, 180, h.rotY, v -> h.rotY = v);
        slider("Поворот Z", -180, 180, h.rotZ, v -> h.rotZ = v);
        slider("Длит. удара", 3, 20, c.duration, v -> c.duration = v);
        slider("Сила аним.", 0, 2, c.strength, v -> c.strength = v);
        button("Сбросить всё", () -> { Config.INSTANCE = new Config(); clearAndInit(); });
    }

    private void place(ClickableWidget w) {
        w.setPosition(10 + (index % 2) * 135, 10 + (index / 2) * 22);
        index++;
        addDrawableChild(w);
    }

    private void button(String label, Runnable action) {
        place(ButtonWidget.builder(Text.literal(label), b -> action.run()).size(130, 20).build());
    }

    private void slider(String label, float min, float max, float start, Consumer<Float> set) {
        place(new SliderWidget(0, 0, 130, 20, Text.empty(), (start - min) / (max - min)) {
            { updateMessage(); }

            private float get() {
                return min + (float) value * (max - min);
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(label + ": " + String.format(Locale.ROOT, "%.2f", get())));
            }

            @Override
            protected void applyValue() {
                set.accept(get());
            }
        });
    }

    // без затемнения и размытия, чтобы руки было видно во время настройки
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {}

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
