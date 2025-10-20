package com.anionianonion.idleify.network;

import com.anionianonion.idleify.IdleifyMod;
import com.anionianonion.idleify.network.packets.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

//ty Kaupenjoe: 1.19 Forge modding tutorial, episode 15
//https://www.youtube.com/watch?v=1QbQuwWa85g
public class ModMessages {
    private static SimpleChannel INSTANCE;

    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(IdleifyMod.MOD_ID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE = net;

        net.messageBuilder(SetReplicationDeviceStatePacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(SetReplicationDeviceStatePacket::new)
                .encoder(SetReplicationDeviceStatePacket::toBytes)
                .consumerMainThread(SetReplicationDeviceStatePacket::handle)
                .add();

        net.messageBuilder(ReplicationDeviceReRecordPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ReplicationDeviceReRecordPacket::new)
                .encoder(ReplicationDeviceReRecordPacket::toBytes)
                .consumerMainThread(ReplicationDeviceReRecordPacket::handle)
                .add();

        net.messageBuilder(SkipToGenerationPhasePacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(SkipToGenerationPhasePacket::new)
                .encoder(SkipToGenerationPhasePacket::toBytes)
                .consumerMainThread(SkipToGenerationPhasePacket::handle)
                .add();

        net.messageBuilder(SyncItemStoragePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncItemStoragePacket::encode)
                .decoder(SyncItemStoragePacket::decode)
                .consumerMainThread(SyncItemStoragePacket::handle)
                .add();

        net.messageBuilder(RequestItemPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(RequestItemPacket::encode)
                .decoder(RequestItemPacket::decode)
                .consumerMainThread(RequestItemPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer serverPlayer) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> serverPlayer), message);
    }
}
