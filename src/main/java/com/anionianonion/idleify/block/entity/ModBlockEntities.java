package com.anionianonion.idleify.block.entity;

import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

//based on https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/block/entity/ModBlockEntities.java
public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES_REGISTRY =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, IdleifyMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<ReplicationDeviceBlockEntity>> REPLICATION_DEVICE_BE =
            BLOCK_ENTITIES_REGISTRY.register("replication_device_be", () ->
                    BlockEntityType.Builder.of(ReplicationDeviceBlockEntity::new,
                            ModBlocks.REPLICATION_DEVICE.get()).build(null));


    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES_REGISTRY.register(eventBus);
    }
}