package com.custom.voicemixer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.function.Consumer;

public class VoiceMixerClient implements ClientModInitializer {
    public static VoiceConfig CONFIG = VoiceConfig.load();
    private static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Открыть Voice Mixer",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "SVC Voice Mixer"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                client.setScreen(new MixerScreen());
            }
        });
    }

    public static class MixerScreen extends Screen {
        protected MixerScreen() {
            super(Text.literal("SVC Voice Mixer — Настройка голоса"));
        }

        @Override
        protected void init() {
            int w = 220;
            int h = 20;
            int x = this.width / 2 - w / 2;
            int y = 28;
            int step = 24;

            addDrawableChild(new CustomSlider(x, y, w, h, "Тональность (Pitch)", (CONFIG.pitch - 0.5f) / 1.5f,
                    v -> { CONFIG.pitch = 0.5f + v * 1.5f; },
                    () -> String.format("%.2fx", CONFIG.pitch)));

            addDrawableChild(new CustomSlider(x, y + step, w, h, "Мягкость (Soft)", CONFIG.softness,
                    v -> { CONFIG.softness = v; },
                    () -> Math.round(CONFIG.softness * 100) + "%"));

            addDrawableChild(new CustomSlider(x, y + step * 2, w, h, "Теплота (Warm)", CONFIG.warmth,
                    v -> { CONFIG.warmth = v; },
                    () -> Math.round(CONFIG.warmth * 100) + "%"));

            addDrawableChild(new CustomSlider(x, y + step * 3, w, h, "Плотность (Smooth)", CONFIG.smoothness,
                    v -> { CONFIG.smoothness = v; },
                    () -> Math.round(CONFIG.smoothness * 100) + "%"));

            addDrawableChild(new CustomSlider(x, y + step * 4, w, h, "Хрип (Drive)", CONFIG.drive,
                    v -> { CONFIG.drive = v; },
                    () -> Math.round(CONFIG.drive * 100) + "%"));

            addDrawableChild(new CustomSlider(x, y + step * 5, w, h, "Робот (Robot)", CONFIG.robot,
                    v -> { CONFIG.robot = v; },
                    () -> Math.round(CONFIG.robot * 100) + "%"));

            addDrawableChild(new CustomSlider(x, y + step * 6, w, h, "Эхо (Echo)", CONFIG.echo,
                    v -> { CONFIG.echo = v; },
                    () -> Math.round(CONFIG.echo * 100) + "%"));

            addDrawableChild(new CustomSlider(x, y + step * 7, w, h, "Громкость", (CONFIG.volume - 0.5f) / 1.5f,
                    v -> { CONFIG.volume = 0.5f + v * 1.5f; },
                    () -> Math.round(CONFIG.volume * 100) + "%"));

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Мод: " + (CONFIG.enabled ? "ВКЛ" : "ВЫКЛ")),
                    btn -> {
                        CONFIG.enabled = !CONFIG.enabled;
                        CONFIG.save();
                        btn.setMessage(Text.literal("Мод: " + (CONFIG.enabled ? "ВКЛ" : "ВЫКЛ")));
                    }).dimensions(x, y + step * 8 + 4, 106, h).build());

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Сбросить всё"),
                    btn -> {
                        CONFIG.reset();
                        if (this.client != null) this.client.setScreen(new MixerScreen());
                    }).dimensions(x + 114, y + step * 8 + 4, 106, h).build());
        }

        @Override
        public void close() {
            CONFIG.save();
            super.close();
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context, mouseX, mouseY, delta);
            super.render(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFF);
        }
    }

    private static class CustomSlider extends SliderWidget {
        private final String label;
        private final Consumer<Float> setter;
        private final java.util.function.Supplier<String> formatter;

        public CustomSlider(int x, int y, int width, int height, String label, float initial,
                            Consumer<Float> setter, java.util.function.Supplier<String> formatter) {
            super(x, y, width, height, Text.empty(), initial);
            this.label = label;
            this.setter = setter;
            this.formatter = formatter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Text.literal(label + ": " + formatter.get()));
        }

        @Override
        protected void applyValue() {
            setter.accept((float) this.value);
            CONFIG.save();
        }
    }
}
