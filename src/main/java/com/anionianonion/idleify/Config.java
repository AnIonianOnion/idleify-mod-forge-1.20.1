package com.anionianonion.idleify;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = IdleifyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue NUM_HOSTILE_KILLS_NEEDED_TO_INCREASE_XP_PER_MINUTE_BY_XP_INCREMENT;
    private static final ForgeConfigSpec.IntValue XP_INCREMENT;


    static
    {
        BUILDER.push("Experience Gain");
        NUM_HOSTILE_KILLS_NEEDED_TO_INCREASE_XP_PER_MINUTE_BY_XP_INCREMENT =
                BUILDER.defineInRange("numHostileKillsNeededToIncreaseXP_perMinuteByXP_increment", 100, 1, Integer.MAX_VALUE);
        XP_INCREMENT = BUILDER.defineInRange("XP_increment", 1, 1, Integer.MAX_VALUE);
        BUILDER.pop();
    }

    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static int numHostileKillsNeededToIncreaseXPperMinuteByXPincrement, xpIncrement;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        numHostileKillsNeededToIncreaseXPperMinuteByXPincrement = NUM_HOSTILE_KILLS_NEEDED_TO_INCREASE_XP_PER_MINUTE_BY_XP_INCREMENT.get();
        xpIncrement = XP_INCREMENT.get();
    }
}
