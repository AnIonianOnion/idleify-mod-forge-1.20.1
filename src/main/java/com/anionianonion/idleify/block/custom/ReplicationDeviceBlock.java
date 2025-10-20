package com.anionianonion.idleify.block.custom;

import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import com.anionianonion.idleify.block.entity.ModBlockEntities;
import com.anionianonion.idleify.item.ModItems;
import com.anionianonion.idleify.network.ModMessages;
import com.anionianonion.idleify.network.packets.SyncItemStoragePacket;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class ReplicationDeviceBlock extends BaseEntityBlock {

    public static final VoxelShape SHAPE = ReplicationDeviceBlock.box(0, 0, 0, 16, 16, 16);

    public ReplicationDeviceBlock(Properties p_49224_) {
        super(p_49224_);
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState p_49232_) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (!pLevel.isClientSide()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
            if(blockEntity instanceof ReplicationDeviceBlockEntity replicationDeviceBlockEntity) {

                if(pPlayer.getUUID().equals(replicationDeviceBlockEntity.getOwnerUUID())) {

                    if(pPlayer.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.REPLICATION_WRENCH.get())) {

                        playerDestroy(pLevel, pPlayer, pPos, pState, replicationDeviceBlockEntity, pPlayer.getItemInHand(InteractionHand.MAIN_HAND));
                        if(pLevel instanceof ServerLevel serverLevel) {
                            serverLevel.removeBlock(pPos, true);
                        }
                    }
                    else {
                        NetworkHooks.openScreen(((ServerPlayer)pPlayer), replicationDeviceBlockEntity, pPos);
                        ModMessages.sendToPlayer(new SyncItemStoragePacket(replicationDeviceBlockEntity.getItemsInStorage()), (ServerPlayer) pPlayer);
                    }
                }
            }
            else {
                throw new IllegalStateException("Our Container provider is missing!");
            }
        }

        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }

    /// ///
    /// stops x-raying through this block. By Forge DeepWiki https://deepwiki.com/MinecraftForge/MinecraftForge
    @Override
    public boolean supportsExternalFaceHiding(BlockState state) {
        return true;
    }
    /// ///

    @Override
    public void initializeClient(Consumer<IClientBlockExtensions> consumer) {
        consumer.accept(new IClientBlockExtensions() {

            @Override
            public boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
                // Return true to prevent default particles
                // Return false to allow default particles
                return true;
            }
        });
    }

    //DeepWiki Forge: https://deepwiki.com/MinecraftForge/MinecraftForge
    @Override
    public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) {
            level.addParticle(ParticleTypes.END_ROD,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    0.0, 0.0, 0.0);
        }

        // Return true to prevent default particles
        // Return false to allow default particles
        return true;
    }

    /// ///



    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (pState.getBlock() != pNewState.getBlock()) {
            BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
            if (blockEntity instanceof ReplicationDeviceBlockEntity replicationDeviceBlockEntity) {
                Player player = pLevel.getPlayerByUUID(replicationDeviceBlockEntity.getOwnerUUID());
                if(player != null) player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).remove("replicationDeviceCoordinates");
            }
        }

        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }

    //DeepWiki Forge: https://deepwiki.com/MinecraftForge/MinecraftForge
    @Override
    public void playerDestroy(Level pLevel, Player pPlayer, BlockPos pPos, BlockState pBlockState,
                              @Nullable BlockEntity pBlockEntity, ItemStack tool) {

        // Don't call super - we're handling drops ourselves

        if (pLevel instanceof ServerLevel serverLevel && pBlockEntity instanceof ReplicationDeviceBlockEntity replicationDeviceBlockEntity) {
            ItemStack stack = new ItemStack(this);

            // Save block entity data to the item
            pBlockEntity.saveToItem(stack);

            // Drop the item with NBT
            popResource(pLevel, pPos, stack);

            // Handle experience separately if needed
            pBlockState.spawnAfterBreak(serverLevel, pPos, tool, true);

            CompoundTag actuallyPersistentData = pPlayer.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);

            if(actuallyPersistentData.contains("replicationDeviceCoordinates")
                    && replicationDeviceBlockEntity.getOwnerUUID().equals(pPlayer.getUUID())) {

                actuallyPersistentData.remove("replicationDeviceCoordinates");
                pPlayer.getPersistentData().put(Player.PERSISTED_NBT_TAG, actuallyPersistentData);
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos p_153215_, BlockState p_153216_) {
        return new ReplicationDeviceBlockEntity(p_153215_, p_153216_);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        if(pLevel.isClientSide()) {
            return null;
        }

        return createTickerHelper(pBlockEntityType, ModBlockEntities.REPLICATION_DEVICE_BE.get(),
                (pLevel1, pPos, pState1, pBlockEntity) -> pBlockEntity.tick(pLevel1, pPos, pState1));
    }
}
