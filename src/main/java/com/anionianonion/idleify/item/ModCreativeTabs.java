package com.anionianonion.idleify.item;

import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

//ty Kaupenjoe: from his 1.20 Forge modding tutorials: https://www.youtube.com/watch?v=o6Xbp2dTEGA&list=PLKGarocXCE1H9Y21-pxjt5Pt8bW14twa-&index=2
public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, IdleifyMod.MOD_ID);

    //it says it's not used, this isn't true, don't worry about it
    public static final RegistryObject<CreativeModeTab> IDLEIFY_TAB = CREATIVE_MODE_TABS.register("idleify_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.REPLICATION_DEVICE.get()))
                .title(Component.translatable("creativetab.idleify_tab"))
                .displayItems((p_270258_, p_259752_) ->
                {
                    p_259752_.accept(ModBlocks.REPLICATION_DEVICE.get());
                    p_259752_.accept(ModItems.REPLICATION_WRENCH.get());
                    p_259752_.accept(ModItems.EXTRAPOLATOR_MODULE.get());
                })
                .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
