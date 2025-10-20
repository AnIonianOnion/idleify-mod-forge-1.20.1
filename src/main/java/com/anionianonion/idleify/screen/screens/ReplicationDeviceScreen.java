package com.anionianonion.idleify.screen.screens;

import com.anionianonion.idleify.Helper;
import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity.FactoryState;
import com.anionianonion.idleify.network.ModMessages;
import com.anionianonion.idleify.network.packets.ReplicationDeviceReRecordPacket;
import com.anionianonion.idleify.network.packets.SetReplicationDeviceStatePacket;
import com.anionianonion.idleify.network.packets.SkipToGenerationPhasePacket;
import com.anionianonion.idleify.screen.ReplicationDeviceMenu;
import com.anionianonion.idleify.screen.interactive.HashedStoragePanel;
import com.anionianonion.idleify.screen.interactive.buttons.PauseAndResumeButton;
import com.anionianonion.idleify.screen.interactive.buttons.SkipButton;
import com.anionianonion.idleify.screen.interactive.buttons.StateButton;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

//based on Kaupenjoe's 1.20 Tutorial https://www.youtube.com/watch?v=uV81DhuZ96w
// https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/screen/GemPolishingStationScreen.java
public class ReplicationDeviceScreen extends AbstractContainerScreen<ReplicationDeviceMenu> {

    private static final ResourceLocation BG_INVENTORY_TEXTURES = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID,"textures/gui/container/replication_device_menu.png");

    private static final ResourceLocation GENERATION_PROGRESS_BAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/generation_progress_bar.png");
    private static final ResourceLocation RECORDING_PROGRESS_BAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/recording_progress_bar.png");
    private static final ResourceLocation STAGE_INDICATOR_GENERATING_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/stage_indicator_generating.png");
    private static final ResourceLocation STAGE_INDICATOR_RECORDING_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/stage_indicator_recording.png");

    private static final ResourceLocation PAUSE_BUTTON_DISABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/pause_disabled.png");
    private static final ResourceLocation PAUSE_BUTTON_ENABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/pause_enabled.png");
    private static final ResourceLocation RECORD_BUTTON_DISABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/record_disabled.png");
    private static final ResourceLocation RECORD_BUTTON_ENABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/record_enabled.png");
    private static final ResourceLocation RESUME_BUTTON_DISABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/resume_disabled.png");
    private static final ResourceLocation RESUME_BUTTON_ENABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/resume_enabled.png");
    private static final ResourceLocation SKIP_BUTTON_DISABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/skip_disabled.png");
    private static final ResourceLocation SKIP_BUTTON_ENABLED_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/skip_enabled.png");

    private static final ResourceLocation AVAILABLE_ITEM_PANEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "textures/gui/sprites/replication_device/available_item_panel.png");

    StateButton recordButton;
    PauseAndResumeButton pauseAndResumeButton;
    SkipButton skipButton;
    HashedStoragePanel hashedStoragePanel;
    EditBox searchItemInStorageBox;

    public ReplicationDeviceScreen(ReplicationDeviceMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
    protected void init() {
        super.init();

        //renders offscreen
        this.titleLabelY = 10000;
        this.inventoryLabelY = 10000;

        int buttonHorizontalGap = 36;
        int buttonsxOffset = 0;
        int buttonsyOffset = 116;

        this.recordButton = new StateButton(this.menu, RECORD_BUTTON_ENABLED_TEXTURE, RECORD_BUTTON_DISABLED_TEXTURE, (width - imageWidth) / 2 + buttonsxOffset, (height - imageHeight) / 2 + buttonsyOffset, 148, 187, 15, 15, Component.empty(), List.of(FactoryState.IDLE, FactoryState.GENERATING), enabledButton -> {
            if(this.menu.getCurrentReplicationDeviceState() == FactoryState.IDLE ||  this.menu.getCurrentReplicationDeviceState() == FactoryState.GENERATING) {

                //menu.setCurrentReplicationDeviceState(FactoryState.RECORDING); //clientside not needed because we tell our server to also update us when we call our server packet method from this screen event
                if(menu.hasGeneratedBefore())
                    Minecraft.getInstance().setScreen(new ConfirmReRecordScreen(this::handleReRecord));

                    //no confirmation needed to "re" record if the Replication Device hasn't generated items before
                else {
                    ModMessages.sendToServer(new ReplicationDeviceReRecordPacket());
                }

                this.rebuildWidgets();
            }
        });
        this.pauseAndResumeButton = new PauseAndResumeButton(menu, PAUSE_BUTTON_ENABLED_TEXTURE, PAUSE_BUTTON_DISABLED_TEXTURE,
                RESUME_BUTTON_ENABLED_TEXTURE, RESUME_BUTTON_DISABLED_TEXTURE, (width - imageWidth) / 2 + buttonsxOffset + buttonHorizontalGap, (height - imageHeight) / 2 + buttonsyOffset, 182, 187, 15, 15, Component.empty(), List.of(FactoryState.RECORDING, FactoryState.GENERATING), enabledButton -> {

            if(menu.getCurrentReplicationDeviceState() == FactoryState.IDLE) {
                //resume button
                if(menu.hasGeneratedBefore() && menu.hasItemsToGenerateEveryHour()) {

                    menu.setCurrentReplicationDeviceState(FactoryState.GENERATING); //clientside
                    ModMessages.sendToServer(new SetReplicationDeviceStatePacket(FactoryState.GENERATING));
                }
            }

            //state is recording or generating, so pause button is displayed
            else {
                menu.setCurrentReplicationDeviceState(FactoryState.IDLE); //clientside
                ModMessages.sendToServer(new SetReplicationDeviceStatePacket(FactoryState.IDLE)); //serverside
            }

            this.rebuildWidgets();
        });
        this.skipButton = new SkipButton(menu, SKIP_BUTTON_ENABLED_TEXTURE, SKIP_BUTTON_DISABLED_TEXTURE, (width - imageWidth) / 2 + buttonsxOffset + buttonHorizontalGap * 2, (height - imageHeight) / 2 + buttonsyOffset, 216, 187, 15, 15, Component.empty(), List.of(FactoryState.RECORDING), enabledButton -> {
            if(menu.getCurrentReplicationDeviceState() == FactoryState.RECORDING) {

                if(menu.getRecordingProgress() < 1200) return;

                menu.setCurrentReplicationDeviceState(FactoryState.GENERATING); //clientside
                ModMessages.sendToServer(new SkipToGenerationPhasePacket()); //serverside

                this.rebuildWidgets();
            }
        });
        this.hashedStoragePanel = new HashedStoragePanel(this.minecraft, AVAILABLE_ITEM_PANEL_TEXTURE, menu, 81, 108, (width - imageWidth) / 2 - 153, (height - imageHeight) / 2 + 115);
        this.searchItemInStorageBox = new EditBox(this.font,
                (width - imageWidth) / 2 - 8, //-13 is a little left
                (height - imageHeight) / 2 + 98, //105 is a little too down, 93 is too far up
                72,
                18,
                Component.empty()
        );

        searchItemInStorageBox.setBordered(false);
        this.searchItemInStorageBox.setResponder(itemId -> {

            if(itemId.isEmpty()) {
                hashedStoragePanel.cancelFilter();
                return;
            }

            hashedStoragePanel.filter(item -> item.getKey().contains(itemId));
        });

        this.addRenderableWidget(pauseAndResumeButton);
        this.addRenderableWidget(skipButton);
        this.addRenderableWidget(recordButton);
        this.addRenderableWidget(hashedStoragePanel);
        this.addRenderableWidget(searchItemInStorageBox);
    }

    private void handleReRecord(boolean confirmStatus) {

        if(confirmStatus) ModMessages.sendToServer(new ReplicationDeviceReRecordPacket());
    }


    //From DeepWiki
    //Prevents inventory from closing when the player types 'e' into the search box for this class.
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // If the search box is focused, let it handle the key press
        if (searchItemInStorageBox != null && searchItemInStorageBox.isFocused()) {
            if (searchItemInStorageBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true; // Search box consumed the key press
            }
            // Even if search box didn't consume it, prevent inventory key from closing screen
            InputConstants.Key key = InputConstants.getKey(keyCode, scanCode);
            assert this.minecraft != null;
            if (this.minecraft.options.keyInventory.isActiveAndMatches(key)) {
                return false; // Don't close the screen
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    //from DeepWiki: prevents panels from being clicked when they're not rendered
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Check if the click is a left-click (button 0)
        if (button == 0) {
            // Check if the search box is focused
            if (searchItemInStorageBox != null && searchItemInStorageBox.isFocused()) {
                // Check if the click is outside the search box bounds
                if (!searchItemInStorageBox.isMouseOver(mouseX, mouseY)) {
                    // Check if the click is NOT on the panel (or other interactive widgets)
                    if (hashedStoragePanel == null || !hashedStoragePanel.isMouseOver(mouseX, mouseY)) {
                        searchItemInStorageBox.setFocused(false);
                        return true;
                    }
                    // If click is on panel, unfocus search box but let the click through
                    searchItemInStorageBox.setFocused(false);
                }
            }
        }

        // Call super to handle normal click behavior
        return super.mouseClicked(mouseX, mouseY, button);
    }

    //ty Kaupenjoe
    //based on https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/screen/GemPolishingStationScreen.java
    @Override
    protected void renderBg(GuiGraphics guiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, BG_INVENTORY_TEXTURES);

        int replicationDeviceTextureLeftXMargin = 100;
        int replicationDeviceTextureTopYMargin = 30;
        int x_rd = (width - imageWidth) / 2 - 68;
        int y_rd = (height - imageHeight) / 2 - replicationDeviceTextureTopYMargin - 10;

        int playerInventoryTextureLeftXMargin = 168;
        int playerInventoryTextureTopYMargin = 206;
        int x_pi = (width - imageWidth) / 2;
        int y_pi = (height - imageHeight) / 2 + playerInventoryTextureTopYMargin / 3 * 2;

        //"The static #blit ...[takes] nine integers, only assuming the image is on a PNG file.
        // It takes in the left x and top y screen coordinate, the z coordinate (referred to as the blit offset),
        // the left x and top y coordinate within the PNG, the width and height of the image to render,
        // and the width and height of the PNG file."
        //https://docs.minecraftforge.net/en/latest/gui/screens/


        /*
        blitting coords self-guide
        blitting starts from left-top corner of an image.
        to grab center coordinates of screen, you would do width / 2 & height / 2.
        we don't want to blit our image with its top-left corner starting from the center of the screen, we want to blit its center at center. To do this, we find its offset.
        we can do this the same way by finding the center of the image. (imageWidth / 2) & (imageHeight / 2)
        to find left-top of the image, we start from the center of our screen and image, and go imageWidth / 2 left, and image / 2 up.
        because down is positive and right is positive, we are going in the negative direction for both.
        this is why we subtract.
        so to get our destination x, we do screenWidth, or width, divided by 2. Then minus the result of imageWidth divided by 2.
        this simplifies to (width - imageWidth) / 2.
        we do the same for the y: (screenHeight aka height - imageHeight) / 2.
        */

        //coords are GUI-scaled, or screenDimensions / GUI-scale in options. 1920x1080 with a gui scale of 3 transforms to 640x360
        int tintColor = 0x40000000;
        guiGraphics.fill(0, 0, width, height, tintColor);

        guiGraphics.blit(BG_INVENTORY_TEXTURES,
                x_rd, y_rd,
                replicationDeviceTextureLeftXMargin + 1, replicationDeviceTextureTopYMargin + 1,
                310, 151, //area selected in sprite, starting the top&left margin above.
                512, 512);

        guiGraphics.blit(BG_INVENTORY_TEXTURES,
                x_pi, y_pi,
                playerInventoryTextureLeftXMargin + 1, playerInventoryTextureTopYMargin + 1,
                174, 88,
                512, 512
        );

        renderStatusIndicators(guiGraphics, x_rd -1, y_rd);
        renderProgress(guiGraphics, x_rd -1, y_rd);
        renderRemainingFuel(guiGraphics, x_rd + 50, y_rd + 6);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private void renderStatusIndicators(GuiGraphics guiGraphics, int x, int y) {

        if(menu.getCurrentReplicationDeviceState() == FactoryState.RECORDING) {
            guiGraphics.blit(STAGE_INDICATOR_RECORDING_TEXTURE, x + 32, y + 123, 106, 154, 7, 7, 512, 512);
        }
        else if(menu.getCurrentReplicationDeviceState() == FactoryState.GENERATING) {
            guiGraphics.blit(STAGE_INDICATOR_GENERATING_TEXTURE, x + 32, y + 123, 106, 154, 7, 7, 512, 512);
        }
    }

    private void renderProgress(GuiGraphics guiGraphics, int x, int y) {
        //y+110 is too little
        if(menu.getCurrentReplicationDeviceState() == FactoryState.RECORDING) {
            guiGraphics.blit(RECORDING_PROGRESS_BAR_TEXTURE, x + 33, y + 120 - menu.getScaledRecordingProgress(), 107, 53, 5, menu.getScaledRecordingProgress(), 512, 512);
        }
        else if(menu.getCurrentReplicationDeviceState() == FactoryState.GENERATING) {
            guiGraphics.blit(GENERATION_PROGRESS_BAR_TEXTURE, x + 33, y + 120 - menu.getScaledGeneratingProgress(), 107, 53, 5, menu.getScaledGeneratingProgress(), 512, 512);
        }
    }

    private void renderRemainingFuel(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.drawCenteredString(this.font, Helper.getBurnTimeComponentFromTicks(menu.getRemainingFuel()), x + 5, y, 0xAAAAAA);
    }
}

