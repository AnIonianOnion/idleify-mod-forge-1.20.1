package com.anionianonion.idleify.network.packets;

import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

//DeepWiki - https://deepwiki.com/MinecraftForge/MinecraftForge
public class SetReplicationDeviceStatePacket {

    private ReplicationDeviceBlockEntity.FactoryState state;

    public SetReplicationDeviceStatePacket(ReplicationDeviceBlockEntity.FactoryState state) {
        this.state = state;
    }

    public SetReplicationDeviceStatePacket(FriendlyByteBuf buf) {
        this.state = buf.readEnum(ReplicationDeviceBlockEntity.FactoryState.class);
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(this.state);
    }


    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() ->
        {
            //my code
            //serverside
            ServerPlayer serverPlayer = context.getSender();
            ServerLevel serverLevel = (ServerLevel) serverPlayer.level();

            ReplicationDeviceBlockEntity replicationDeviceBlockEntity = ReplicationDeviceBlockEntity.getReplicationDeviceFromRaycastOrPersistentData(serverPlayer);
            if(replicationDeviceBlockEntity != null) replicationDeviceBlockEntity.setCurrentState(this.state);
        });

        context.setPacketHandled(true);
        return true;
    }
}
