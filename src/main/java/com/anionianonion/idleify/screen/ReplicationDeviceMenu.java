package com.anionianonion.idleify.screen;

import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.block.ModBlocks;
import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity.FactoryState;
import com.anionianonion.idleify.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//based on https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/screen/GemPolishingStationMenu.java
public class ReplicationDeviceMenu extends AbstractContainerMenu {

    private final ReplicationDeviceBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ReplicationDeviceMenu(int pContainerId, Inventory inv, FriendlyByteBuf extraData) {
        this(pContainerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(56));
    }
    public ReplicationDeviceMenu(int pCointainerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenuTypes.REPLICATION_DEVICE_MENU.get(), pCointainerId);
        this.blockEntity = ((ReplicationDeviceBlockEntity) entity);

        this.blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler -> {
            if (handler.getSlots() < 56) {
                throw new IllegalArgumentException(
                        "Container size " + handler.getSlots() + " is smaller than expected 56"
                );
            }
        });

        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

        this.blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(
                iItemHandler -> {
                int fuelAndExtrapolatorSlotsX = -58;
                int extrapolatorSlotY = -17;
                int fuelSlotY = extrapolatorSlotY + 90;

                this.addSlot(new SlotItemHandler(iItemHandler, 0, fuelAndExtrapolatorSlotsX, fuelSlotY) {

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return ForgeHooks.getBurnTime(stack, null) > 0;
                    }
                });
                this.addSlot(new SlotItemHandler(iItemHandler, 1, fuelAndExtrapolatorSlotsX, extrapolatorSlotY) {

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return stack.getItem() == ModItems.EXTRAPOLATOR_MODULE.get();
                    }
                });

                int index = 2;
                for(int row = 0; row < 6; row++) {
                    for(int column = 0; column < 9; column++) {
                        this.addSlot(new SlotItemHandler(iItemHandler, index, 74 + column * 18, -17 + row * 18) {

                            @Override
                            public boolean mayPlace(ItemStack stack) {
                                return false;
                            }
                        });
                        index++;
                    }
                }
            }
        );

        addDataSlots(data);
    }
    public boolean hasGeneratedBefore()
    {
        return !this.blockEntity.getItemsInStorage().isEmpty();
    }
    public FactoryState getCurrentReplicationDeviceState() {
        return FactoryState.values()[this.data.get(2)];
    }
    public void setCurrentReplicationDeviceState(FactoryState factoryState) {
        this.data.set(2, factoryState.ordinal());
    }
    public FactoryState getPreviousReplicationDeviceState() {
        return FactoryState.values()[this.data.get(5)];
    }
    public int getRemainingFuel() {
        return this.data.get(6);
    }

    //ty Kaupenjoe
    public int getScaledRecordingProgress() {
        int currentProgress = this.data.get(0);
        int maxProgress = this.data.get(1);
        int maxBarHeight = 99;

        return currentProgress != 0 && maxProgress != 0
                ? currentProgress * maxBarHeight / maxProgress  //if true
                : 0; //if false
    }
    public int getScaledGeneratingProgress() {
        int currentProgress = this.data.get(3);
        int maxProgress = this.data.get(4);
        int maxBarHeight = 99;

        return currentProgress != 0 && maxProgress != 0
                ? currentProgress * maxBarHeight / maxProgress  //if true
                : 0; //if false
    }
    public int getRecordingProgress() {
        return this.data.get(0);
    }

    public boolean hasItemsToGenerateEveryHour() {
        return this.data.get(7) == 1;
    }
    public List<Map.Entry<String, Integer>> itemHashmapAsList() {

        List<Map.Entry<String, Integer>> list = new ArrayList<>(blockEntity.getItemsInStorage().entrySet());
        return list;
    }

    public void updateItemStorage(HashMap<String, Integer> itemStorage) {
        this.blockEntity.setItemsInStorage(itemStorage);
    }




    //everything below:
    // CREDIT GOES TO: diesieben07 | https://github.com/diesieben07/SevenCommons
    // must assign a slot number to each of the slots used by the GUI.
    // For this container, we can see both the tile inventory's slots as well as the player inventory slots and the hotbar.
    // Each time we add a Slot to the container, it automatically increases the slotIndex, which means
    //  0 - 8 = hotbar slots (which will map to the InventoryPlayer slot numbers 0 - 8)
    //  9 - 35 = player inventory slots (which map to the InventoryPlayer slot numbers 9 - 35)
    //  36 - 44 = TileInventory slots, which map to our TileEntity slot numbers 0 - 8)
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int VANILLA_FIRST_SLOT_INDEX = 0;
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT;

    // THIS YOU HAVE TO DEFINE!
    private static final int TE_INVENTORY_SLOT_COUNT = 56;  // must be the number of slots you have!


    @Override
    public ItemStack quickMoveStack(Player playerIn, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;  //EMPTY_ITEM
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        // Check if the slot clicked is one of the vanilla container slots
        if (pIndex < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT) {
            // This is a vanilla container slot so merge the stack into the tile inventory
            if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX, TE_INVENTORY_FIRST_SLOT_INDEX
                    + TE_INVENTORY_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;  // EMPTY_ITEM
            }
        } else if (pIndex < TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT) {
            // This is a TE slot so merge the stack into the players inventory
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            System.out.println("Invalid slotIndex:" + pIndex);
            return ItemStack.EMPTY;
        }
        // If stack size == 0 (the entire stack was moved) set slot contents to null
        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    //back to Kaupenjoe's, but modified x-and-y-coords, and modified names
    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, ModBlocks.REPLICATION_DEVICE.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory,
                        l + i * 9 + 9, //index
                        7 + l * 18, //x coords
                        143 + i * 18 //y coords
                ));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i,
                    7 + i * 18,
                    201
            ));
        }
    }
}
