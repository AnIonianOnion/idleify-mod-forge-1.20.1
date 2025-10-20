package com.anionianonion.idleify.datagen;

import com.anionianonion.idleify.IdleifyMod;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


@Mod.EventBusSubscriber(modid = IdleifyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    //https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.20.X/blob/30-blockEntity/src/main/java/net/kaupenjoe/tutorialmod/datagen/DataGenerators.java
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();

        generator.addProvider(event.includeServer(), new ModRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), ModLootTableProvider.create(packOutput));

        //note to self: remember to ./gradlew runData after modifying data generators
    }
}
