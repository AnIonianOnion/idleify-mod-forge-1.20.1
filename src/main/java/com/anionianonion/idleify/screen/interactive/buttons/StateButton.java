package com.anionianonion.idleify.screen.interactive.buttons;

import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity.FactoryState;
import com.anionianonion.idleify.screen.ReplicationDeviceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.List;

//Forge DeepWiki - https://deepwiki.com/MinecraftForge/MinecraftForge
public class StateButton extends Button {

    protected final ResourceLocation enabledTexture, disabledTexture;
    protected final List<FactoryState> whatStatesToEnableThisButton;
    protected final int u, v;
    protected final ReplicationDeviceMenu menu;

    public StateButton(ReplicationDeviceMenu menu, ResourceLocation enabledTexture, ResourceLocation disabledTexture, int x, int y, int u, int v, int width, int height, Component message, List<FactoryState> whatStatesToEnable, Button.OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.u = u;
        this.v = v;
        this.enabledTexture = enabledTexture;
        this.disabledTexture = disabledTexture;
        this.menu = menu;
        this.whatStatesToEnableThisButton = whatStatesToEnable;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {

        if(this.menu.getCurrentReplicationDeviceState() == null) {
            IdleifyMod.LOGGER.error("Current State is null");
            return;
        };

        if(this.whatStatesToEnableThisButton.contains(this.menu.getCurrentReplicationDeviceState())) {
            guiGraphics.blit(this.enabledTexture,
                    this.getX(), this.getY(),
                    this.u, this.v,  // UV coordinates - different for hover state
                    this.getWidth(), this.getHeight(),
                    512, 512);  // Texture size
        }
        else {
            guiGraphics.blit(this.disabledTexture,
                    this.getX(), this.getY(),
                    this.u, this.v,  // UV coordinates - different for hover state
                    this.getWidth(), this.getHeight(),
                    512, 512);  // Texture size
        }
    }
}
