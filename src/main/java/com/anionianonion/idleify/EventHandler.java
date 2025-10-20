package com.anionianonion.idleify;

import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import com.anionianonion.idleify.commands.BestiaryCommand;
import com.anionianonion.idleify.commands.ReplicationDeviceCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IdleifyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EventHandler {

    private static int tickCounter = 0;

    @SubscribeEvent
    public static void playerLogIn(PlayerEvent.PlayerLoggedInEvent e) {

        Player player = e.getEntity();
        ServerPlayer serverPlayer = (ServerPlayer) player;
        CompoundTag actuallyPersistentData = serverPlayer.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
;
        if (!actuallyPersistentData.contains("LastLoggedOut")) return;

        long lastLoggedOut = actuallyPersistentData.getLong("LastLoggedOut");
        long currentTime = System.currentTimeMillis();

        long timeDifferenceInMilliseconds = currentTime - lastLoggedOut;

        //to enable time traveling shenanigans.
        if(timeDifferenceInMilliseconds < 0) timeDifferenceInMilliseconds = -timeDifferenceInMilliseconds;

        //ratios for converting
        double timeDifferenceInSeconds = (double) timeDifferenceInMilliseconds / 1000;
        int timeDifferenceInTicks = (int) timeDifferenceInSeconds * 20;
        double timeDifferenceInMinutes = timeDifferenceInSeconds / 60;
        double timeDifferenceInHours = timeDifferenceInMinutes / 60;

        //truncating to units that makes sense for time.
        int timeDifferenceInMinutesFloored = (int) Math.floor(timeDifferenceInMinutes);
        int timeDifferenceInHoursFLoored = (int) Math.floor(timeDifferenceInHours);

        //the remainder for minutes when converting the total minutes into hours
        int modulusMinutes = timeDifferenceInMinutesFloored % 60;

        serverPlayer.sendSystemMessage(Component.translatable("idleify.login.message", timeDifferenceInHoursFLoored, modulusMinutes));

        int xpPerMinute = actuallyPersistentData.getInt("xpPerMinute");
        serverPlayer.giveExperiencePoints(timeDifferenceInMinutesFloored * xpPerMinute);

        ReplicationDeviceBlockEntity replicationDeviceBlockEntity = ReplicationDeviceBlockEntity.getReplicationDeviceFromRaycastOrPersistentData(player);
        if(replicationDeviceBlockEntity != null) replicationDeviceBlockEntity.fastForward(timeDifferenceInTicks);
    }

    @SubscribeEvent
    public static void playerLogOut(PlayerEvent.PlayerLoggedOutEvent e) {

        Player player = e.getEntity();
        CompoundTag actuallyPersistentData = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);

        long currentTime = System.currentTimeMillis();
        actuallyPersistentData.putLong("LastLoggedOut", currentTime);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, actuallyPersistentData);

    }

    //simplified thanks to Forge DeepWiki
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        tickCounter++;

        // Check if we should give XP this tick
        boolean isMinuteMark = tickCounter >= 1200;
        boolean isSecondMark = tickCounter % 20 == 0;

        if (!isMinuteMark && !isSecondMark) return;

        // Process all players
        event.getServer().getPlayerList().getPlayers().forEach(player -> {
            givePlayerXP(player, isMinuteMark);
        });

        if (isMinuteMark) tickCounter = 0;
    }

    private static void givePlayerXP(ServerPlayer player, boolean isMinuteMark) {
        CompoundTag persistedData = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!persistedData.contains("xpPerMinute")) return;

        int xpPerMinute = persistedData.getInt("xpPerMinute");

        if (isMinuteMark && xpPerMinute < 60) {
            player.giveExperiencePoints(xpPerMinute);
        } else if (!isMinuteMark && xpPerMinute >= 60) {
            player.giveExperiencePoints(xpPerMinute / 60);
        }
    }

    @SubscribeEvent
    public static void onKillHostile(LivingDeathEvent e) {

        if(e.getSource().getEntity() instanceof Player player) {
            int xpPerMinute = Helper.calculateXPPerMinute((ServerPlayer) player); //takes into account hostile entity kills

            CompoundTag actuallyPersistentData = player.getPersistentData().getCompound(ServerPlayer.PERSISTED_NBT_TAG);
            actuallyPersistentData.putInt("xpPerMinute", xpPerMinute);
            player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, actuallyPersistentData);

        }
    }

    @SubscribeEvent
    public static void onPlaceBlock(BlockEvent.EntityPlaceEvent e) {

        if(!(e.getEntity() instanceof ServerPlayer serverPlayer)) return;

        BlockPos blockPos = e.getPos();
        BlockEntity blockEntity = e.getLevel().getBlockEntity(blockPos);
        if (!(blockEntity instanceof ReplicationDeviceBlockEntity replicationDeviceBlockEntity)) return;

        CompoundTag actuallyPersistentData = serverPlayer.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);

        if(actuallyPersistentData.contains("replicationDeviceCoordinates")) {
            e.setCanceled(true);
            return;
        }

        replicationDeviceBlockEntity.setOwnerUUID(serverPlayer.getUUID());

        CompoundTag replicationDeviceCoord = new CompoundTag();
        replicationDeviceCoord.putString("level", serverPlayer.level().dimension().location().toString()); //yes, this is what is needed. We want the dimension the player is in.
        replicationDeviceCoord.putInt("x", blockPos.getX());
        replicationDeviceCoord.putInt("y", blockPos.getY());
        replicationDeviceCoord.putInt("z", blockPos.getZ());
        actuallyPersistentData.put("replicationDeviceCoordinates", replicationDeviceCoord);

        serverPlayer.getPersistentData().put(Player.PERSISTED_NBT_TAG, actuallyPersistentData);
    }
    //to avoid redundant data, while still having the generator running even when the player is offline
    //I will save the xyz coords of generator/factory marble into the player's persistent data.
    //if the player has it when they login, we get the BlockEntity based off the coord, and simulate time passing on the block.

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register((LiteralArgumentBuilder<CommandSourceStack>) BestiaryCommand.register());
        event.getDispatcher().register((LiteralArgumentBuilder<CommandSourceStack>) ReplicationDeviceCommand.register());

    }
}
