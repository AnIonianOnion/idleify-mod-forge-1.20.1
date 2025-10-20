package com.anionianonion.idleify.block;

import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.block.custom.ReplicationDeviceBlock;
import com.anionianonion.idleify.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

//https://www.youtube.com/watch?v=C_VO6tD6Y1g&list=PLKGarocXCE1H9Y21-pxjt5Pt8bW14twa-&index=3
public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS_REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, IdleifyMod.MOD_ID);

    public static final RegistryObject<Block> REPLICATION_DEVICE = registerFireResistantBlock("replication_device",
            () -> new ReplicationDeviceBlock(BlockBehaviour.Properties.copy(Blocks.BARRIER).noOcclusion().noParticlesOnBreak()));


    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS_REGISTRY.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    //my own method
    private static <T extends Block> RegistryObject<T> registerFireResistantBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS_REGISTRY.register(name, block);
        registerFireResistantBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS_REGISTRY.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static <T extends Block> RegistryObject<Item> registerFireResistantBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS_REGISTRY.register(name, () -> new BlockItem(block.get(), new Item.Properties().fireResistant()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS_REGISTRY.register(eventBus);
    }
}
