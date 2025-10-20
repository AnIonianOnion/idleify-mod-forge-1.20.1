package com.anionianonion.idleify.item;

import com.anionianonion.idleify.IdleifyMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    //ty Kaupenjoe: from his 1.20 Forge modding tutorials: https://www.youtube.com/watch?v=o6Xbp2dTEGA&list=PLKGarocXCE1H9Y21-pxjt5Pt8bW14twa-&index=2
    public static final DeferredRegister<Item> ITEMS_REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, IdleifyMod.MOD_ID);

    public static final RegistryObject<Item> REPLICATION_WRENCH = ITEMS_REGISTRY.register("replication_wrench", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> EXTRAPOLATOR_MODULE = ITEMS_REGISTRY.register("extrapolator_module", () -> new Item(new Item.Properties().stacksTo(1).defaultDurability(1)));

    public static void register(IEventBus eventBus) {
        ITEMS_REGISTRY.register(eventBus);
    }
}
