package com.anionianonion.idleify;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;

public class Helper {

    //ty DeepWiki for both of these functions.
    public static List<ItemEntity> getNearbyItems(Level level, Vec3 centerPos, double radius) {
        //cube
        AABB searchArea = new AABB(
                centerPos.x - radius, centerPos.y - radius, centerPos.z - radius,
                centerPos.x + radius, centerPos.y + radius, centerPos.z + radius
        );

        //changes search "area" to that of a sphere instead of cube
        assert level != null;
        List<ItemEntity> nearbyItemEntities = level.getEntitiesOfClass(ItemEntity.class, searchArea).stream()
                .filter(itemEntity -> itemEntity.position().distanceToSqr(centerPos) <= radius * radius)
                .toList();

        return nearbyItemEntities;
    }

    public static <K, V> K getKeyByIndex(Map<K, V> map, int index) {
        if (index < 0 || index >= map.size()) {
            throw new IndexOutOfBoundsException("Index out of range");
        }

        int i = 0;
        for (K key : map.keySet()) {
            if (i == index) {
                return key;
            }
            i++;
        }
        return null; // Shouldn't reach here if index is valid
    }

    public static int calculateXPPerMinute(ServerPlayer serverPlayer) {

        int killsNeeded = Config.numHostileKillsNeededToIncreaseXPperMinuteByXPincrement;
        int xpPerMinute = 0;
        StatsCounter statsCounter = serverPlayer.getStats();
        for(EntityType<?> entityType : ForgeRegistries.ENTITY_TYPES) {

            if(entityType.getCategory() == MobCategory.MONSTER) {
                int kills = statsCounter.getValue(Stats.ENTITY_KILLED.get(entityType));
                xpPerMinute += kills * Config.xpIncrement / killsNeeded;
            }
        }

        return xpPerMinute;
    }

    public static int getDaysFromTicks(int ticks) {
        return ticks / 1728000;
    }

    public static int getHoursFromTicks(int ticks) {
        return (ticks % 1728000) / 72000;
    }

    public static int getMinutesFromTicks(int ticks) {
        return (ticks % 72000) / 1200;
    }

    public static int getSecondsFromTicks(int ticks) {
        return (ticks % 1200) / 20;
    }

    public static Component getBurnTimeComponentFromTicks(int ticks) {

        return Component.translatable("duration.format",
                getDaysFromTicks(ticks),
                getHoursFromTicks(ticks),
                getMinutesFromTicks(ticks),
                getSecondsFromTicks(ticks));
    }
}
