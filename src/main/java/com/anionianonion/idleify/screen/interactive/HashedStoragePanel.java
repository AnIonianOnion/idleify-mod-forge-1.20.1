package com.anionianonion.idleify.screen.interactive;

import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity.FactoryState;
import com.anionianonion.idleify.network.ModMessages;
import com.anionianonion.idleify.network.packets.RequestItemPacket;
import com.anionianonion.idleify.screen.screens.ItemInputScreen;
import com.anionianonion.idleify.screen.ReplicationDeviceMenu;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.widget.ScrollPanel;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

//ty Forge DeepWiki - https://deepwiki.com/MinecraftForge/MinecraftForge
public class HashedStoragePanel extends ScrollPanel {

    private final List<Map.Entry<String, Integer>> unfilteredItems;
    private List<Map.Entry<String, Integer>> filteredItems;
    private static final int ITEM_PANEL_HEIGHT = 18; // Height of each item
    private final ResourceLocation itemBackgroundTexture;
    private final ReplicationDeviceMenu menu;

    public HashedStoragePanel(Minecraft client, ResourceLocation itemBackgroundTexture, ReplicationDeviceMenu menu, int width, int height, int top, int left) {
        super(client, width, height, top, left, 0);
        this.menu = menu;
        this.unfilteredItems = menu.itemHashmapAsList();
        this.itemBackgroundTexture = itemBackgroundTexture;

    }

    @Override
    protected int getContentHeight() {
        // Total height needed to display all items
        if(menu.getCurrentReplicationDeviceState() == FactoryState.GENERATING || menu.getCurrentReplicationDeviceState() == FactoryState.RECORDING) return 0;
        if(this.filteredItems == null) return unfilteredItems.size() * ITEM_PANEL_HEIGHT;
        return filteredItems.size() * ITEM_PANEL_HEIGHT;
    }

    @Override
    protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tes, int mouseX, int mouseY) {

        if(menu.getCurrentReplicationDeviceState() != FactoryState.IDLE) return;

        List<Map.Entry<String, Integer>> items = this.filteredItems == null ? unfilteredItems : filteredItems;
        //entryRight is x (aka. left) + width
        // Draws each item
        for (int i = 0; i < items.size(); i++) {
            Map.Entry<String, Integer> item = items.get(i);
            int itemPanelY = relativeY + (i * ITEM_PANEL_HEIGHT);

            ResourceLocation itemId = ResourceLocation.parse(item.getKey());
            Item itemType = ForgeRegistries.ITEMS.getValue(itemId);

            //texture, x & y of where to blit, u & v of sprite, width & height, image size of sprite
            guiGraphics.blit(itemBackgroundTexture, left, itemPanelY, 0, 0, entryRight - left, ITEM_PANEL_HEIGHT, 108, 18);

            if(itemType != null) {
                ItemStack itemStack = new ItemStack(itemType);
                guiGraphics.renderItem(itemStack, left + 1, itemPanelY + 1);
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(0, 0, 300);
                guiGraphics.drawString(Minecraft.getInstance().font, Component.translatable("idleify.replication_device.panel.item_amount_format", item.getValue()), left + 8, itemPanelY + 10, 0xFFFFFF);
                guiGraphics.pose().popPose();
            }
        }
    }

    @Override
    public NarrationPriority narrationPriority() {
        return NarrationPriority.NONE;
    }

    @Override
    public void updateNarration(NarrationElementOutput p_169152_) {

    }

    @Override
    protected boolean clickPanel(double mouseX, double mouseY, int button) {
        // mouseY here is relative to content, adjusted for scroll
        // We need to check if it's within the visible viewport

        // The visible viewport in content-space coordinates is:
        // from scrollDistance to (scrollDistance + height - border * 2)
        if (mouseY < scrollDistance || mouseY > scrollDistance + height - border * 2) {
            return false; // Click is outside visible viewport
        }

        // Calculate which item was clicked
        int clickedIndex = (int)(mouseY / ITEM_PANEL_HEIGHT);

        // Get the appropriate items list
        List<Map.Entry<String, Integer>> itemsList = (filteredItems != null) ? filteredItems : unfilteredItems;

        // Validate the index
        if (clickedIndex < 0 || clickedIndex >= itemsList.size()) {
            return false;
        }

        // Get the clicked item
        Map.Entry<String, Integer> clickedItem = itemsList.get(clickedIndex);
        String itemId = clickedItem.getKey();

        // Open the input screen
        Minecraft.getInstance().setScreen(new ItemInputScreen(
                clickedItem,
                (amount) -> handlePlayerInput(itemId, amount)
        ));

        return true;
    }


    //transparent background override
    @Override
    protected void drawBackground(GuiGraphics guiGraphics, Tesselator tess, float partialTick) {

        guiGraphics.fill(this.left, this.top, this.right, this.bottom, 0x00);
    }


    private void handlePlayerInput(String itemId, int amount) {
        // Process the input and send a packet to the server if needed
        ModMessages.sendToServer(new RequestItemPacket(itemId, amount));
    }

    //expose to screen
    public void filter(Predicate<? super Map.Entry<String, Integer>> predicate) {
        this.filteredItems = this.unfilteredItems.stream().filter(predicate).toList();
    }

    //expose to screen
    public void cancelFilter() {
        this.filteredItems = null;
    }
}
