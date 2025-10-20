package com.anionianonion.idleify;

import com.anionianonion.idleify.block.ModBlocks;
import com.anionianonion.idleify.block.entity.ModBlockEntities;
import com.anionianonion.idleify.item.ModCreativeTabs;
import com.anionianonion.idleify.item.ModItems;
import com.anionianonion.idleify.network.ModMessages;
import com.anionianonion.idleify.screen.ModMenuTypes;
import com.anionianonion.idleify.screen.screens.ReplicationDeviceScreen;
import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(IdleifyMod.MOD_ID)
public class IdleifyMod {
    public static final String MOD_ID = "idleify";
    public static final Logger LOGGER = LogUtils.getLogger();

    public IdleifyMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        ModCreativeTabs.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::commonSetUp);

        MinecraftForge.EVENT_BUS.register(this);
    }

    //Kaupenjoe's 1.20 Modding Tutorial, Episode 2
    //https://www.youtube.com/watch?v=o6Xbp2dTEGA&list=PLKGarocXCE1H9Y21-pxjt5Pt8bW14twa-&index=2
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModBlocks.REPLICATION_DEVICE);
        }
        else if(event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.REPLICATION_WRENCH);
            event.accept(ModItems.EXTRAPOLATOR_MODULE);
        }
    }

    private void commonSetUp(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModMessages.register();
        });
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {

            MenuScreens.register(ModMenuTypes.REPLICATION_DEVICE_MENU.get(), ReplicationDeviceScreen::new);
        }
    }
}
