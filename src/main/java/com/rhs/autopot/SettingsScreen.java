package com.rhs.autopot;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class SettingsScreen extends Screen {

    public SettingsScreen() {
        super(Text.literal("TRSGOKU Auto Pot"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = Math.max(30, this.height / 4 - 20);

        // Key mode: throw once on press, or toggle health-trigger auto heal
        addDrawableChild(ButtonWidget.builder(modeText(), b -> {
            AutoPotClient.autoPotToggleMode = !AutoPotClient.autoPotToggleMode;
            b.setMessage(modeText());
        }).dimensions(x, y, 200, 20).build());

        // Health-trigger auto heal (only used in toggle mode)
        addDrawableChild(ButtonWidget.builder(toggleText("Auto heal (toggle mode)", AutoPotClient.autoPotOn), b -> {
            AutoPotClient.autoPotOn = !AutoPotClient.autoPotOn;
            b.setMessage(toggleText("Auto heal (toggle mode)", AutoPotClient.autoPotOn));
        }).dimensions(x, y + 24, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(toggleText("Potion Restock", AutoPotClient.restockOn), b -> {
            AutoPotClient.restockOn = !AutoPotClient.restockOn;
            b.setMessage(toggleText("Potion Restock", AutoPotClient.restockOn));
        }).dimensions(x, y + 48, 200, 20).build());

        // Heal threshold: 1..20 health points (shown as hearts)
        addDrawableChild(new SliderWidget(x, y + 80, 200, 20,
                healText(AutoPotClient.healBelow), (AutoPotClient.healBelow - 1f) / 19f) {
            @Override
            protected void updateMessage() {
                setMessage(healText(1f + Math.round(this.value * 19f)));
            }

            @Override
            protected void applyValue() {
                AutoPotClient.healBelow = 1f + Math.round(this.value * 19f);
            }
        });

        // Throw cooldown: 2..40 ticks
        addDrawableChild(new SliderWidget(x, y + 104, 200, 20,
                throwText(AutoPotClient.throwCooldownTicks), (AutoPotClient.throwCooldownTicks - 2) / 38.0) {
            @Override
            protected void updateMessage() {
                setMessage(throwText(2 + (int) Math.round(this.value * 38)));
            }

            @Override
            protected void applyValue() {
                AutoPotClient.throwCooldownTicks = 2 + (int) Math.round(this.value * 38);
            }
        });

        // Slot switch delay: 0..10 ticks
        addDrawableChild(new SliderWidget(x, y + 128, 200, 20,
                switchText(AutoPotClient.switchDelayTicks), AutoPotClient.switchDelayTicks / 10.0) {
            @Override
            protected void updateMessage() { setMessage(switchText((int) Math.round(this.value * 10))); }
            @Override
            protected void applyValue() { AutoPotClient.switchDelayTicks = (int) Math.round(this.value * 10); }
        });

        // Restock delay: 1..20 ticks
        addDrawableChild(new SliderWidget(x, y + 152, 200, 20,
                restockText(AutoPotClient.restockDelayTicks), (AutoPotClient.restockDelayTicks - 1) / 19.0) {
            @Override
            protected void updateMessage() {
                setMessage(restockText(1 + (int) Math.round(this.value * 19)));
            }

            @Override
            protected void applyValue() {
                AutoPotClient.restockDelayTicks = 1 + (int) Math.round(this.value * 19);
            }
        });

        // Look-down hold: 0..10 ticks
        addDrawableChild(new SliderWidget(x, y + 176, 200, 20,
                holdText(AutoPotClient.lookHoldTicks), AutoPotClient.lookHoldTicks / 10.0) {
            @Override
            protected void updateMessage() {
                setMessage(holdText((int) Math.round(this.value * 10)));
            }

            @Override
            protected void applyValue() {
                AutoPotClient.lookHoldTicks = (int) Math.round(this.value * 10);
            }
        });

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, y + 204, 200, 20).build());
    }

    private static Text modeText() {
        return Text.literal("Auto Pot key: " + (AutoPotClient.autoPotToggleMode ? "Toggle auto heal" : "Look down + throw"));
    }

    private static Text holdText(int ticks) {
        return Text.literal("Look-down hold: " + ticks + " ticks");
    }

    private static Text toggleText(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    private static Text healText(float health) {
        return Text.literal("Heal below: " + (health / 2f) + " hearts");
    }

    private static Text throwText(int ticks) {
        return Text.literal("Throw cooldown: " + ticks + " ticks");
    }

    private static Text switchText(int ticks) { return Text.literal("Switch delay: " + ticks + " ticks"); }

    private static Text restockText(int ticks) {
        return Text.literal("Restock delay: " + ticks + " ticks");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, Math.max(30, this.height / 4 - 20) - 14, 0xFFFFFF);
    }

    @Override
    public void removed() {
        AutoPotClient.saveConfig();
    }
}
