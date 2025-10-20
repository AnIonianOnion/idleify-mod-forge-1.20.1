package com.anionianonion.idleify.commands;

import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class ReplicationDeviceCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> register() {

            return Commands.literal("replicationdevice")
                    .executes(ctx -> {
                            // No arguments - send custom message
                            ctx.getSource().sendSuccess(() -> Component.translatable("idleify.command.help"), false);
                            return 0;
                    })
                    .then(Commands.literal("fastforward")
                        .requires(cs -> cs.hasPermission(2))
                        .then(Commands.argument("ticks", IntegerArgumentType.integer())
                            .executes(ctx -> {
                                try {
                                    Player p = ctx.getSource().getPlayerOrException();
                                    int ticks = IntegerArgumentType.getInteger(ctx, "ticks");

                                    ReplicationDeviceBlockEntity replicationDeviceBlockEntity = ReplicationDeviceBlockEntity.getReplicationDeviceFromRaycastOrPersistentData(p);
                                    if(replicationDeviceBlockEntity != null) {
                                        replicationDeviceBlockEntity.fastForward(ticks);
                                        return 0;
                                    }

                                    ctx.getSource().sendFailure(Component.translatable("idleify.error.stored_or_raytraced_device_not_found"));
                                    return 0;
                                }
                                catch (CommandSyntaxException e) {
                                    ctx.getSource().sendFailure(Component.translatable("generic.error_message.player_not_found"));
                                    return 0;
                                }
                            })
                        )
                    )
                    .then(Commands.literal("withdraw")
                        .then(Commands.argument("itemId", ResourceLocationArgument.id())
                            .then(Commands.argument("amount", IntegerArgumentType.integer())
                                .executes(ctx -> {
                                    try {
                                        ResourceLocation resourceLocation = ResourceLocationArgument.getId(ctx, "itemId");
                                        int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                        Player p = ctx.getSource().getPlayerOrException();

                                        ReplicationDeviceBlockEntity replicationDeviceBlockEntity = ReplicationDeviceBlockEntity.getReplicationDeviceFromRaycastOrPersistentData(p);
                                        if(replicationDeviceBlockEntity != null) {
                                            replicationDeviceBlockEntity.withdraw(p, resourceLocation, amount);
                                            return 0;
                                        }
                                        ctx.getSource().sendFailure(Component.translatable("idleify.error.stored_or_raytraced_device_not_found"));

                                        return 0;
                                    }
                                    catch (CommandSyntaxException e) {
                                        ctx.getSource().sendFailure(Component.translatable("generic.error_message.player_not_found"));
                                        return 0;
                                    }
                                    catch (NullPointerException e) {
                                        ctx.getSource().sendFailure(Component.literal(e.getMessage()));
                                        return 0;
                                    }
                                })
                            )
                        )
                    );
    }
}
