package com.anionianonion.idleify.block.entity;

import com.anionianonion.idleify.Helper;
import com.anionianonion.idleify.item.ModItems;
import com.anionianonion.idleify.screen.ReplicationDeviceMenu;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Stream;

//modified version of https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/block/entity/GemPolishingStationBlockEntity.java
public class ReplicationDeviceBlockEntity extends BlockEntity implements MenuProvider {

    private int recordingProgress = 0;
    private int maxRecordingProgress = 60 * 60 * 20;
    private int generationProgress = 0;
    private int maxGenerationProgress = 60 * 60 * 20;
    protected final ContainerData data;
    private int availableFuelTimeInTicks = 0;

    public enum FactoryState {
        IDLE, RECORDING, GENERATING
    }
    private FactoryState currentState, previousState;

    private LinkedHashMap<String, Integer> itemsLeftToGenerate, whatItemsToGenerateEveryHour;
    private int uniqueItemsCount = 0;
    private HashMap<String, Integer> itemsInStorage;
    private int generationInterval = 20;
    private int amountItemsPerGenerationInterval = 1;
    private UUID ownerUUID;

    private final ItemStackHandler itemHandler = new ItemStackHandler(56) {

        //needed for updates via hoppers and other transfers, according to DeepWiki
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private static final int INPUT_FUEL_SLOT = 0;
    private static final int EXTRAPOLATOR_SLOT = 1;

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    //next three are according to DeepWiki
    //top of block
    private LazyOptional<IItemHandler> extrapolatorItemHandler = LazyOptional.empty();
    //block's sides
    private LazyOptional<IItemHandler> fuelItemHandler = LazyOptional.empty();
    //bottom of block
    private LazyOptional<IItemHandler> generatedItemHandler = LazyOptional.empty();

    public ReplicationDeviceBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
        super(ModBlockEntities.REPLICATION_DEVICE_BE.get(), p_155229_, p_155230_);
        this.gatherCapabilities();

        this.itemsLeftToGenerate = new LinkedHashMap<>();
        this.whatItemsToGenerateEveryHour = new LinkedHashMap<>();
        this.previousState = this.currentState = FactoryState.IDLE;
        this.itemsInStorage = new HashMap<>();

        //needed to synchronize data between the server and client, otherwise client won't know
        this.data = new ContainerData() {
            @Override
            public int get(int p_39284_) {
                return switch (p_39284_) {
                    case 0 -> ReplicationDeviceBlockEntity.this.recordingProgress;
                    case 1 -> ReplicationDeviceBlockEntity.this.maxRecordingProgress;
                    case 2 -> ReplicationDeviceBlockEntity.this.currentState.ordinal();
                    case 3 -> ReplicationDeviceBlockEntity.this.generationProgress;
                    case 4 -> ReplicationDeviceBlockEntity.this.maxGenerationProgress;
                    case 5 -> ReplicationDeviceBlockEntity.this.previousState.ordinal();
                    case 6 -> ReplicationDeviceBlockEntity.this.availableFuelTimeInTicks;
                    case 7 -> !ReplicationDeviceBlockEntity.this.getWhatItemsToGenerateEveryHour().isEmpty() ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int p_39285_, int p_39286_) {
                switch (p_39285_) {
                    case 0 -> ReplicationDeviceBlockEntity.this.recordingProgress = p_39286_;
                    case 1 -> ReplicationDeviceBlockEntity.this.maxRecordingProgress = p_39286_;
                    case 2 -> ReplicationDeviceBlockEntity.this.currentState = FactoryState.values()[p_39286_];
                    case 3 -> ReplicationDeviceBlockEntity.this.generationProgress = p_39286_;
                    case 4 -> ReplicationDeviceBlockEntity.this.maxGenerationProgress = p_39286_;
                    case 5 -> ReplicationDeviceBlockEntity.this.previousState = FactoryState.values()[p_39286_];
                    case 6 -> ReplicationDeviceBlockEntity.this.availableFuelTimeInTicks = p_39286_;
                    //idk if I need a corresponding case 7 here
                }
            }

            @Override
            public int getCount() {
                return 8;
            }
        };
    }

    //getters, setters, and the more basic functions
    public HashMap<String, Integer> getItemsInStorage() {
        return this.itemsInStorage;
    }
    public void setItemsInStorage(HashMap<String, Integer> newItemsInStorage) {
        this.itemsInStorage.clear();
        this.itemsInStorage.putAll(newItemsInStorage);
    }
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }
    public void setOwnerUUID(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }
    private void increaseRecordingProgress() {
        recordingProgress++;
    }
    private void resetRecordingProgress() {
        recordingProgress = 0;
    }
    private boolean isFinishedRecording() {
        return this.recordingProgress >= this.maxRecordingProgress;
    }
    private void increaseGenerationProgress() {
        generationProgress++;
    }
    private void resetGenerationProgress() {
        generationProgress = 0;
    }
    private boolean isFinishedGenerating() {
        return this.generationProgress >= this.maxGenerationProgress;
    }
    public boolean currentStateIs(FactoryState factoryState) {
        return this.currentState == factoryState;
    }
    public void setCurrentState(FactoryState factoryState) {
        if(this.previousState != this.currentState)
            this.previousState = this.currentState;
        this.currentState = factoryState;
    }
    public HashMap<String, Integer> getWhatItemsToGenerateEveryHour() {
        return this.whatItemsToGenerateEveryHour;
    }
    private boolean hasExtrapolatorInserted() {
        return this.itemHandler.getStackInSlot(EXTRAPOLATOR_SLOT).getItem() == ModItems.EXTRAPOLATOR_MODULE.get();
    }
    private boolean hasFuelInserted() {
        return ForgeHooks.getBurnTime(this.itemHandler.getStackInSlot(INPUT_FUEL_SLOT), null) > 0;
    }


    /// ///
    /// BlockEntity and AbstractContainerScreen functions
    @Override
    protected void saveAdditional(@NotNull CompoundTag pTag) {

        CompoundTag replicationDeviceData = new CompoundTag();
        replicationDeviceData.putInt("recordingProgress", this.recordingProgress);
        replicationDeviceData.putInt("generationProgress", this.generationProgress);
        ///

        if(this.itemsLeftToGenerate != null) {
            CompoundTag itemsLeftToGenerate = new CompoundTag();
            for (Map.Entry<String, Integer> entry : this.itemsLeftToGenerate.entrySet()) {
                itemsLeftToGenerate.putInt(entry.getKey(), entry.getValue());
            }

            replicationDeviceData.put("itemsLeftToGenerate", itemsLeftToGenerate);
        }
        if(this.whatItemsToGenerateEveryHour != null) {
            CompoundTag whatItemsToGenerateEveryHour = new CompoundTag();
            for (Map.Entry<String, Integer> entry : this.whatItemsToGenerateEveryHour.entrySet()) {
                whatItemsToGenerateEveryHour.putInt(entry.getKey(), entry.getValue());
            }
            replicationDeviceData.put("whatItemsToGenerateEveryHour", whatItemsToGenerateEveryHour);
        }
        if(this.itemsInStorage != null) {
            CompoundTag itemsInStorage = new CompoundTag();
            for (Map.Entry<String, Integer> entry : this.itemsInStorage.entrySet()) {
                itemsInStorage.putInt(entry.getKey(), entry.getValue());
            }
            replicationDeviceData.put("itemsInStorage", itemsInStorage);
        }
        ///
        replicationDeviceData.putString("currentState", this.currentState.toString());
        if(this.previousState != null) replicationDeviceData.putString("previousState", this.previousState.toString());
        replicationDeviceData.putInt("uniqueItemsCount", this.uniqueItemsCount);
        replicationDeviceData.putInt("generationIntervalInTicks", this.generationInterval);
        replicationDeviceData.putInt("amountItemsPerGenerationInterval", this.amountItemsPerGenerationInterval);
        if(this.ownerUUID != null) replicationDeviceData.putUUID("ownerUUID", this.ownerUUID);
        replicationDeviceData.putInt("availableFuelTimeInTicks", this.availableFuelTimeInTicks);
        pTag.put("withdrawn", itemHandler.serializeNBT());
        pTag.put("ReplicationDeviceData", replicationDeviceData);


        super.saveAdditional(pTag);
    }
    @Override
    public void load(@NotNull CompoundTag pTag) {
        //opposite order of saveAdditional. notice that super.load() is first.
        super.load(pTag);

        CompoundTag replicationDeviceData = pTag.getCompound("ReplicationDeviceData");
        this.recordingProgress = replicationDeviceData.getInt("recordingProgress");
        this.generationProgress = replicationDeviceData.getInt("generationProgress");

        LinkedHashMap<String, Integer> itemsLeftToGenerate = new LinkedHashMap<>();
        CompoundTag itemsLeftToGenerateTag = replicationDeviceData.getCompound("itemsLeftToGenerate");
        for(String key : itemsLeftToGenerateTag.getAllKeys()) {
            itemsLeftToGenerate.put(key, itemsLeftToGenerateTag.getInt(key));
        }
        this.itemsLeftToGenerate = itemsLeftToGenerate;

        LinkedHashMap<String, Integer> whatItemsToGenerateEveryHour = new LinkedHashMap<>();
        CompoundTag whatItemsToGenerateEveryHourTag = replicationDeviceData.getCompound("whatItemsToGenerateEveryHour");
        for(String key : whatItemsToGenerateEveryHourTag.getAllKeys()) {
            whatItemsToGenerateEveryHour.put(key, whatItemsToGenerateEveryHourTag.getInt(key));
        }
        this.whatItemsToGenerateEveryHour = whatItemsToGenerateEveryHour;

        LinkedHashMap<String, Integer> itemsInStorage = new LinkedHashMap<>();
        CompoundTag itemsInStorageTag = replicationDeviceData.getCompound("itemsInStorage");
        for(String key : itemsInStorageTag.getAllKeys()) {
            itemsInStorage.put(key, itemsInStorageTag.getInt(key));
        }
        this.itemsInStorage = itemsInStorage;

        this.currentState = FactoryState.valueOf(replicationDeviceData.getString("currentState"));
        if(replicationDeviceData.contains("previousState")) this.previousState = FactoryState.valueOf(replicationDeviceData.getString("previousState"));
        this.uniqueItemsCount = replicationDeviceData.getInt("uniqueItemsCount");
        this.generationInterval = replicationDeviceData.getInt("generationIntervalInTicks");
        this.amountItemsPerGenerationInterval = replicationDeviceData.getInt("amountItemsPerGenerationInterval");
        if(replicationDeviceData.contains("ownerUUID")) this.ownerUUID = replicationDeviceData.getUUID("ownerUUID");
        this.availableFuelTimeInTicks = replicationDeviceData.getInt("availableFuelTimeInTicks");
        itemHandler.deserializeNBT(pTag.getCompound("withdrawn"));
    }
    //Kaupenjoe's https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/block/entity/GemPolishingStationBlockEntity.java
    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if(cap == ForgeCapabilities.ITEM_HANDLER && !this.remove) {
            if(side == null) {
                return lazyItemHandler.cast();
            }
            //next three ifs are by DeepWiki
            else if (side == Direction.DOWN) {
                // Hoppers below can only access slots 2-55
                return generatedItemHandler.cast();
            }
            else if(side == Direction.UP) {
                return extrapolatorItemHandler.cast();
            }
            else {
                return fuelItemHandler.cast();
            }
        }

        return super.getCapability(cap, side);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
        generatedItemHandler = LazyOptional.of(() -> new RangedWrapper(itemHandler, 2, 56));
        extrapolatorItemHandler = LazyOptional.of(() -> new RangedWrapper(itemHandler, EXTRAPOLATOR_SLOT, 2));
        fuelItemHandler = LazyOptional.of(() -> new RangedWrapper(itemHandler, INPUT_FUEL_SLOT, EXTRAPOLATOR_SLOT));
    }
    @Override
    public void onChunkUnloaded() {
        this.invalidateCaps();
    }
    //Kaupenjoe's https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/block/entity/GemPolishingStationBlockEntity.java
    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
        generatedItemHandler.invalidate();
        extrapolatorItemHandler.invalidate();
        fuelItemHandler.invalidate();

    }
    //DeepWiki
    @Override
    public void reviveCaps() {
        super.reviveCaps();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
        generatedItemHandler = LazyOptional.of(() -> new RangedWrapper(itemHandler, 2, 56));
        extrapolatorItemHandler = LazyOptional.of(() -> new RangedWrapper(itemHandler, EXTRAPOLATOR_SLOT, 2));
        fuelItemHandler = LazyOptional.of(() -> new RangedWrapper(itemHandler, INPUT_FUEL_SLOT, EXTRAPOLATOR_SLOT));
    }
    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.idleify.replication_device");
    }
    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer) {
        return new ReplicationDeviceMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    //Kaupenjoe's https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/block/entity/GemPolishingStationBlockEntity.java
    //with a lot of modifications
    //don't change method signature
    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        if(currentStateIs(FactoryState.IDLE)) return;

        if(hasFuelInserted()) {
            fuelUp();
        }

        if(availableFuelTimeInTicks <= 0) {
            setCurrentState(FactoryState.IDLE);
            return;
        }

        if(currentStateIs(FactoryState.RECORDING)) {

            collect();
            increaseRecordingProgress();

            if(isFinishedRecording()) {
                resetRecordingProgress();
                setUpGenerationStage();
            }
        }
        else if (currentStateIs(FactoryState.GENERATING)) {

            //if this is the tick when we're supposed to generate items
            if(this.generationProgress % this.generationInterval == 0) {
                generateNumItemsPerIntervalItems();
            }
            increaseGenerationProgress();

            if(isFinishedGenerating()) {
                resetGenerationProgress();
                resetItemsLeftToGenerate();
            }
        }
        availableFuelTimeInTicks--;
    }
    /// ///

    /// ///
    /// the next three methods are used from top to bottom, to convert a list of item stacks into data
    private Multimap<String, Integer> convertItemsCollectedToMultimap(List<ItemStack> itemStacks) {

        Multimap<String, Integer> ret = ArrayListMultimap.create();

        itemStacks.forEach(itemStack -> {

            ResourceLocation registryName = ForgeRegistries.ITEMS.getKey(itemStack.getItem());
            String resourceKeyString = registryName.toString();
            ret.put(resourceKeyString, itemStack.getCount());
        });

        return ret;
    }
    private LinkedHashMap<String, Integer> getTotals(Multimap<String, Integer> data) {
        LinkedHashMap<String, Integer> ret = new LinkedHashMap<>();

        for(String key : data.keySet()) {
            int sum = 0;
            List<Integer> record = (List<Integer>) data.get(key);
            for(int i : record) {
                sum += i;
            }
            ret.put(key, sum);
        }

        return ret;
    }
    private int getGrandTotal(HashMap<String, Integer> data) {

        int sum = 0;
        for(Integer i : data.values()) {
            sum += i;
        }
        return sum;
    }
    /// ///

    /// ///
    /// Behaviors I implemented
    private void collect() {
        List<ItemEntity> nearbyItems = getItemsToRecord(4);
        List<ItemStack> asItemStacks = nearbyItems.stream().map(ItemEntity::getItem).toList();
        LinkedHashMap<String, Integer> collectedData = getTotals(convertItemsCollectedToMultimap(asItemStacks));

        //thanks DeepWiki
        collectedData.forEach((key, value) -> this.whatItemsToGenerateEveryHour.merge(key, value, Integer::sum));

        nearbyItems.forEach(ItemEntity::discard);
    }
    private void fuelUp() {

        ItemStack fuelItem = this.itemHandler.extractItem(INPUT_FUEL_SLOT, 1, false);
        int burnTime = ForgeHooks.getBurnTime(fuelItem, null);

        if(fuelItem.getItem() instanceof BucketItem)
            this.itemHandler.setStackInSlot(INPUT_FUEL_SLOT, new ItemStack(Items.BUCKET));

        availableFuelTimeInTicks += burnTime;
    }
    private List<ItemEntity> getItemsToRecord(int radius) {

        assert level != null;
        List<ItemEntity> nearbyItemEntities = Helper.getNearbyItems(level, worldPosition.getCenter(), radius);

        //opened but empty shulker boxes go in here
        List<ItemEntity> nearbyItemsThatAreAlsoEmptyContainers = nearbyItemEntities.stream()
                .filter(itemEntity -> itemEntity.getItem().hasTag())
                .filter(itemEntity -> itemEntity.getItem().getTag().contains("BlockEntityTag", Tag.TAG_COMPOUND))
                .filter(itemEntity -> itemEntity.getItem().getTag().getCompound("BlockEntityTag").getList("Items", Tag.TAG_LIST).isEmpty())
                .toList();

        //rotten flesh, bones, etc.
        //unopened shulker boxes would count in here
        //not armor or weapons
        List<ItemEntity> nearbyMobDropsThatAreIngredients = nearbyItemEntities.stream()
                .filter(itemEntity -> !itemEntity.getItem().hasTag() && !itemEntity.getItem().isDamageableItem())
                .toList();


        //combining the two previous filtered lists of items together
        List<ItemEntity> returnedItemEntities = Stream.concat(nearbyMobDropsThatAreIngredients.stream(),
                nearbyItemsThatAreAlsoEmptyContainers.stream())
                .toList();

        return returnedItemEntities;
    }
    private int getNumFilledSlotsInWithdrawnInventory() {

        int numSlots = 0;
        for(int i = 2; i < 56; i++) {

            if(this.itemHandler.getStackInSlot(i) != ItemStack.EMPTY) {
                numSlots++;
            }
        }
        return numSlots;
    }
    public void fastForward(int ticks) {

        if(currentStateIs(FactoryState.IDLE)) return;

        if(currentStateIs(FactoryState.RECORDING)) {

            int speedableTicks = Math.min(this.maxRecordingProgress - this.recordingProgress, this.availableFuelTimeInTicks);
            this.availableFuelTimeInTicks -= speedableTicks;

            if(ticks > speedableTicks) {
                ticks -= speedableTicks;

                resetRecordingProgress();
                setUpGenerationStage();
                fastForward(ticks); //call this again because we are now generating items with remaining ticks
            }
            else {
                this.recordingProgress += ticks;
            }
        }
        else if(currentStateIs(FactoryState.GENERATING)) {

            ticks = Math.min(ticks, this.availableFuelTimeInTicks);
            this.availableFuelTimeInTicks -= ticks;

            while(ticks >= this.generationInterval) {
                generateNumItemsPerIntervalItems();
                ticks -= this.generationInterval;
                this.generationProgress += this.generationInterval;

                if(isFinishedGenerating()) {
                    int overflowTicks = this.generationProgress - this.maxGenerationProgress;
                    ticks += overflowTicks;
                    resetGenerationProgress();
                    resetItemsLeftToGenerate();

                }
            }
            this.generationProgress += ticks;
        }
    }
    public int subtractItemsInStorageGivenAmount(String itemID, int amount) {
        //this check checks if item is in its list of items stored
        if(this.itemsInStorage.containsKey(itemID)) {

            if(amount < 0)
                throw new IllegalArgumentException("Amount to withdraw cannot be less than 0");

            int amountInStorage = this.itemsInStorage.get(itemID);
            if(amount > 3456) {
                amount = 3456; //max withdraw is 54 item stacks
            }

            if(getNumFilledSlotsInWithdrawnInventory() >= 5 || getItemsToRecord(4).size() >= 5) {
                return -2;
            }

            if(amount >= amountInStorage) {

                this.itemsInStorage.remove(itemID);
                return amountInStorage;
            }
            else {
                this.itemsInStorage.put(itemID, amountInStorage - amount);
                return amount;
            }
        }
        else return -1;
    }
    private void resetItemsLeftToGenerate() {
        this.itemsLeftToGenerate = new LinkedHashMap<>(this.whatItemsToGenerateEveryHour);
        this.uniqueItemsCount = this.whatItemsToGenerateEveryHour.size();
    }
    public void setUpGenerationStage() {
        //this is a Hashmap
        this.itemsLeftToGenerate = new LinkedHashMap<>(this.whatItemsToGenerateEveryHour);

        int totalItems = getGrandTotal(this.whatItemsToGenerateEveryHour); //int
        float generationInterval = (float) (20 * 60 * 60) / totalItems;

        while (generationInterval < 1) {
            generationInterval = generationInterval * 2;
            this.amountItemsPerGenerationInterval = this.amountItemsPerGenerationInterval << 1;
        }
        this.generationInterval = (int) Math.floor(generationInterval);
        this.uniqueItemsCount = this.itemsLeftToGenerate.size();

        setCurrentState(FactoryState.GENERATING);
    }
    public void reRecord() {
        setCurrentState(FactoryState.RECORDING);

        resetRecordingProgress();
        resetGenerationProgress();
        this.itemsLeftToGenerate = new LinkedHashMap<>();
        this.whatItemsToGenerateEveryHour = new LinkedHashMap<>();
        this.setChanged();

        if(level instanceof ServerLevel serverLevel) {
            serverLevel.sendBlockUpdated(this.getBlockPos(),
                    this.getBlockState(),
                    this.getBlockState(),
                    Block.UPDATE_CLIENTS);
        }


    }
    public void withdraw(Player p, ResourceLocation resourceLocation, int amount) {

        //this check checks if item by that key is registered into Minecraft
        Item item = ForgeRegistries.ITEMS.getValue(resourceLocation);

        String itemId = resourceLocation.toString();
        if(item == null) {
            throw new NullPointerException(String.format("Item with id %s can not be found.", itemId));
        }

        int withdrawn = subtractItemsInStorageGivenAmount(itemId, amount);

        if(withdrawn == -2) { //it is -2 if there are nearby items near the replication device
            p.sendSystemMessage(Component.translatable("idleify.error.cannot_withdraw_because_of_item_entities_nearby"));
        }
        else if(withdrawn == -1) { //withdrawn is -1 if its "storage" doesn't contain that item
            p.sendSystemMessage(Component.translatable("idleify.error.item_is_not_in_storage"));
        }
        else if(withdrawn == 0) {
            p.sendSystemMessage(Component.translatable("idleify.error.cannot_withdraw_zero_items", item.getDescription()));
        }

        if(withdrawn != 0 && withdrawn != -1 && withdrawn != -2) {
            ItemStack placeholder = new ItemStack(item);
            int fullStackAmount = placeholder.getMaxStackSize();

            int withdrawnItemsIndex = 2;

            while(withdrawn > 0 && withdrawnItemsIndex < 56) {
                //p.spawnAtLocation(fullStack);
                if(this.itemHandler.getStackInSlot(withdrawnItemsIndex).isEmpty() && withdrawn >= fullStackAmount) {
                    this.itemHandler.setStackInSlot(withdrawnItemsIndex, new ItemStack(item, fullStackAmount));
                    withdrawn -= fullStackAmount;
                } else if (this.itemHandler.getStackInSlot(withdrawnItemsIndex).is(item)) {
                    int currentAmount = this.itemHandler.getStackInSlot(withdrawnItemsIndex).getCount();
                    int toAdd = fullStackAmount - currentAmount;
                    if(currentAmount < fullStackAmount) {
                        this.itemHandler.setStackInSlot(withdrawnItemsIndex, new ItemStack(item, fullStackAmount));
                        withdrawn -= toAdd;
                    }
                }
                else if(this.itemHandler.getStackInSlot(withdrawnItemsIndex).isEmpty()) {
                    this.itemHandler.setStackInSlot(withdrawnItemsIndex, new ItemStack(item, withdrawn));
                    withdrawn = 0;
                }
                withdrawnItemsIndex++;

            }
            int remainder = withdrawn % fullStackAmount;
            ItemStack leftoverStack = new ItemStack(item, remainder);

            while(withdrawn >= fullStackAmount) {
                p.spawnAtLocation(new ItemStack(item, fullStackAmount));
                withdrawn -= fullStackAmount;
            }
            p.spawnAtLocation(leftoverStack);

            //Notify the container menu to sync changes to client
            if (p instanceof ServerPlayer serverPlayer) {
                serverPlayer.containerMenu.broadcastChanges();
            }
        }
    }
    public void skipToGenerationState() {

        if(this.recordingProgress < 1200) return;

        if(hasExtrapolatorInserted()) {
            this.itemHandler.extractItem(EXTRAPOLATOR_SLOT, 1, false);
            int multiplier = Math.round(((float) this.maxRecordingProgress) / this.recordingProgress);
            this.whatItemsToGenerateEveryHour.forEach((itemId, amount) -> this.whatItemsToGenerateEveryHour.put(itemId, amount * multiplier));
        }
        setUpGenerationStage();
    }
    private void generateNumItemsPerIntervalItems() {
        for(int i = 0; i < this.amountItemsPerGenerationInterval; i++) {
            generateItem();
        }
    }
    private void generateItem() {

        if(this.whatItemsToGenerateEveryHour.isEmpty() || this.itemsLeftToGenerate.isEmpty()) return; //base case

        //index is randomized from a list of items we can generate. whatever is picked, we use the index, to generate it.
        int index = (int) (Math.random() * this.uniqueItemsCount);
        String mainKey = Helper.getKeyByIndex(this.itemsLeftToGenerate, index);

        //gets the value stored by the key in the main hashmap, and decreases it by 1.
        this.itemsLeftToGenerate.put(mainKey, this.itemsLeftToGenerate.get(mainKey) - 1);
        if(this.itemsLeftToGenerate.get(mainKey) == 0) {
            this.itemsLeftToGenerate.remove(mainKey);
            this.uniqueItemsCount--;
        }

        //does the opposite, but we also need to check if it's not already created thru the getOrDefault, and by default, we want it to be 0.
        //if it is created, we simply get the value instead of default.
        this.itemsInStorage.put(mainKey, this.itemsInStorage.getOrDefault(mainKey, 0) + 1);

        if(this.itemsInStorage.get(mainKey) >= Integer.MAX_VALUE) {
            this.itemsInStorage.put(mainKey, Integer.MAX_VALUE);
            this.itemsLeftToGenerate.remove(mainKey);
            this.uniqueItemsCount--;
        }
    }
    /// ///

    /// ///
    /// static methods
    private static ReplicationDeviceBlockEntity getReplicationFromWherePlayerDirectlyLooks(Player player) {

        Level level = player.level();
        //if(level.isClientSide()) return null;

        double reachDistance = player.getBlockReach(); // Get player's reach distance
        var hitResult = player.pick(reachDistance, 0.0F, false);

        if(!(hitResult instanceof BlockHitResult blockHitResult)) return null;

        BlockPos blockPos = blockHitResult.getBlockPos();
        BlockEntity blockEntity = level.getBlockEntity(blockPos);

        if (!(blockEntity instanceof ReplicationDeviceBlockEntity replicationDeviceBlockEntity)) return null;

        if(!replicationDeviceBlockEntity.getOwnerUUID().equals(player.getUUID())) return null;

        return replicationDeviceBlockEntity;
    }
    private static ReplicationDeviceBlockEntity getReplicationDeviceFromPlayerPersistentData(Player player) {
        CompoundTag persistentData = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if(!persistentData.contains("replicationDeviceCoordinates")) return null;

        CompoundTag replicationDeviceCoordinatesTag = persistentData.getCompound("replicationDeviceCoordinates");
        String levelId = replicationDeviceCoordinatesTag.getString("level");
        ResourceKey<Level> levelKey = ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.parse(levelId));

        BlockPos replicationDevicePos = new BlockPos(
                replicationDeviceCoordinatesTag.getInt("x"),
                replicationDeviceCoordinatesTag.getInt("y"),
                replicationDeviceCoordinatesTag.getInt("z"));

        LevelAccessor level = Objects.requireNonNull(player.getServer()).getLevel(levelKey);
        if(level == null) return null;

        BlockEntity blockEntity = level.getBlockEntity(replicationDevicePos);

        if (!(blockEntity instanceof ReplicationDeviceBlockEntity replicationDeviceBlockEntity)) {
            player.sendSystemMessage(Component.translatable("idleify.error.stored_replication_device_not_found"));
            return null;
        }
        return replicationDeviceBlockEntity;
    }
    public static ReplicationDeviceBlockEntity getReplicationDeviceFromRaycastOrPersistentData(Player player) {
        ReplicationDeviceBlockEntity replicationDeviceBlockEntity = getReplicationFromWherePlayerDirectlyLooks(player);
        if(replicationDeviceBlockEntity != null) return replicationDeviceBlockEntity;

        replicationDeviceBlockEntity = getReplicationDeviceFromPlayerPersistentData(player);
        if(replicationDeviceBlockEntity != null) return replicationDeviceBlockEntity;

        return null;
    }
    /// ///
}
