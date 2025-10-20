package com.anionianonion.idleify.screen.interactive.buttons;

import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import com.anionianonion.idleify.screen.ReplicationDeviceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SkipButton extends StateButton {

    public SkipButton(ReplicationDeviceMenu menu, ResourceLocation enabledTexture, ResourceLocation disabledTexture, int x, int y, int u, int v, int width, int height, Component message, List<ReplicationDeviceBlockEntity.FactoryState> whatStatesToEnable, OnPress onPress) {
        super(menu, enabledTexture, disabledTexture, x, y, u, v, width, height, message, whatStatesToEnable, onPress);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {

        if(this.menu.getCurrentReplicationDeviceState() == null) {
            IdleifyMod.LOGGER.error("Current State is null");
            return;
        };

        //this is why we created a subclass of StateButton, so we can override the behavior of what to blit
        if(this.whatStatesToEnableThisButton.contains(this.menu.getCurrentReplicationDeviceState()) && this.menu.getRecordingProgress() >= 1200) {
            guiGraphics.blit(this.enabledTexture,
                    this.getX(), this.getY(),
                    this.u, this.v,
                    this.getWidth(), this.getHeight(),
                    512, 512);
        }
        else {
            guiGraphics.blit(this.disabledTexture,
                    this.getX(), this.getY(),
                    this.u, this.v,
                    this.getWidth(), this.getHeight(),
                    512, 512);
        }
    }
}
