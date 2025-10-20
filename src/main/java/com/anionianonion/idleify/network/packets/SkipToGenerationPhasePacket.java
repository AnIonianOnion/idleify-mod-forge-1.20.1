package com.anionianonion.idleify.network.packets;

import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

//ty Kaupenjoe - based on https://www.youtube.com/watch?v=1QbQuwWa85g
// or https://github.com/Tutorials-By-Kaupenjoe/Forge-Tutorial-1.19/blob/15-networking/src/main/java/net/kaupenjoe/tutorialmod/networking/packet/ExampleC2SPacket.java
public class SkipToGenerationPhasePacket {

    public SkipToGenerationPhasePacket() {

    }

    public SkipToGenerationPhasePacket(FriendlyByteBuf buf) {

    }

    public void toBytes(FriendlyByteBuf buf) {

    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() ->
        {
            //serverside
            ServerPlayer serverPlayer = context.getSender();
            ServerLevel serverLevel = (ServerLevel) serverPlayer.level();

            ReplicationDeviceBlockEntity replicationDeviceBlockEntity = ReplicationDeviceBlockEntity.getReplicationDeviceFromRaycastOrPersistentData(serverPlayer);
            if(replicationDeviceBlockEntity != null) replicationDeviceBlockEntity.skipToGenerationState();
        });

        context.setPacketHandled(true);
        return true;
    }
}
