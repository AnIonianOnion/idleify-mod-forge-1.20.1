package com.anionianonion.idleify.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BestiaryCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> register() {
        return Commands.literal("bestiary")
                .requires(cs -> cs.hasPermission(0))
                .then(Commands.literal("hostile")
                        .executes(ctx -> listEntitiesByCategory(ctx.getSource(), "hostile")))
                .then(Commands.literal("neutral")
                        .executes(ctx -> listEntitiesByCategory(ctx.getSource(), "neutral")))
                .then(Commands.literal("passive")
                        .executes(ctx -> listEntitiesByCategory(ctx.getSource(), "passive")));
    }

    private static int listEntitiesByCategory(CommandSourceStack source, String categoryStr) throws CommandSyntaxException {
        MobCategory category = parseCategoryString(categoryStr);

        Set<EntityType<?>> entityTypes = ForgeRegistries.ENTITY_TYPES.getValues().stream()
                .filter(entityType -> entityType.getCategory() == category)
                .collect(Collectors.toSet());

        source.sendSuccess(() -> Component.translatable("idleify.bestiary_command",
                entityTypes.size(), categoryStr), false);

        entityTypes.forEach(entityType -> {
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
            source.sendSuccess(() -> Component.literal("  " + key.toString()), false);
        });

        return entityTypes.size();
    }

    private static MobCategory parseCategoryString(String categoryStr) throws CommandSyntaxException {
        return switch (categoryStr.toLowerCase()) {
            case "hostile" -> MobCategory.MONSTER;
            case "neutral" -> MobCategory.AMBIENT;
            case "passive" -> MobCategory.CREATURE;
            default -> throw new SimpleCommandExceptionType(
                    Component.literal("Invalid category: " + categoryStr +
                            ". Valid options: hostile, neutral, passive")).create();
        };
    }
}
