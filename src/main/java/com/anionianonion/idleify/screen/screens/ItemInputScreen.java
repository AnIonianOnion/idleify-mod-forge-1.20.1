package com.anionianonion.idleify.screen.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.function.Consumer;

//Forge DeepWiki - https://deepwiki.com/MinecraftForge/MinecraftForge
public class ItemInputScreen extends Screen {
    private final Map.Entry<String, Integer> item;
    private final Consumer<Integer> onConfirm;
    private EditBox inputBox;

    public ItemInputScreen(Map.Entry<String, Integer> item, Consumer<Integer> onConfirm) {
        super(Component.translatable("idleify.screen.request_item.title"));
        this.item = item;
        this.onConfirm = onConfirm;
    }

    @Override
    protected void init() {
        super.init();

        // Create text input field
        this.inputBox = new EditBox(
                this.font,
                this.width / 2 - 100,
                this.height / 2 - 10,
                200,
                20,
                Component.empty()
        );
        this.inputBox.setMaxLength(4);
        this.inputBox.setHint(Component.translatable("idleify.screen.request_item.hint"));
        //this.inputBox.setValue("3456");

        // Create confirm button
        // Close this screen
        // Invalid input, show error or do nothing
        Button confirmButton = Button.builder(
                        Component.translatable("button_text.confirm"),
                        button -> {
                            try {
                                int amount = Integer.parseInt(this.inputBox.getValue());
                                this.onConfirm.accept(amount);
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

        this.addRenderableWidget(this.inputBox);
        this.addRenderableWidget(confirmButton);
        this.addRenderableWidget(cancelButton);

        this.setInitialFocus(this.inputBox);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        // Draw title
        guiGraphics.drawCenteredString(
                this.font,
                "Request: " + item.getKey(),
                this.width / 2,
                this.height / 2 - 40,
                0xFFFFFF
        );

        // Draw available amount
        guiGraphics.drawCenteredString(
                this.font,
                "Available: " + item.getValue(),
                this.width / 2,
                this.height / 2 - 25,
                0xAAAAAA
        );

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}