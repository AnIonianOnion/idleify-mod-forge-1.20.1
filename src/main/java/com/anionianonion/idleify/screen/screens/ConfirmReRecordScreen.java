package com.anionianonion.idleify.screen.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.function.Consumer;

//based on ItemInputScreen
public class ConfirmReRecordScreen extends Screen {

    private final Consumer<Boolean> onConfirm;

    protected ConfirmReRecordScreen(Consumer<Boolean> onConfirm) {
        super(Component.translatable("idleify.confirm_rerecord"));
        this.onConfirm = onConfirm;
    }

    @Override
    protected void init()
    {
        super.init();

        Button confirmButton = Button.builder(
                        Component.translatable("button_text.confirm"),
                        button -> {
                            try {
                                this.onConfirm.accept(true);
                                this.minecraft.setScreen(null); // Close this screen
                            } catch (NumberFormatException e) {
                                // Invalid input, show error or do nothing
                            }
                        }
                )
                .bounds(this.width / 2 - 105, this.height / 2 + 20, 100, 20)
                .build();

        // Create cancel button
        Button cancelButton = Button.builder(
                        Component.translatable("button_text.cancel"),
                        button -> this.minecraft.setScreen(null)
                )
                .bounds(this.width / 2 + 5, this.height / 2 + 20, 100, 20)
                .build();

        this.addRenderableWidget(confirmButton);
        this.addRenderableWidget(cancelButton);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        List<FormattedCharSequence> lines = this.font.split(Component.translatable("idleify.confirm_rerecord.description"), width - 40);

        int y = this.height / 2 - 40;
        for(FormattedCharSequence line : lines) {
            guiGraphics.drawCenteredString(
                    this.font,
                    line,
                    this.width / 2,
                    y,
                    0xFFFFFF
            );
            y += font.lineHeight;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
