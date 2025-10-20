package com.anionianonion.idleify.network.packets;

import com.anionianonion.idleify.block.entity.ReplicationDeviceBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

//DeepWiki - https://deepwiki.com/MinecraftForge/MinecraftForge
public class RequestItemPacket {
    private final String itemId;
    private final int amount;

    public RequestItemPacket(String itemId, int amount) {
        this.itemId = itemId;
        this.amount = amount;
    }

    public static void encode(RequestItemPacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.itemId);
        buf.writeInt(packet.amount);
    }

    public static RequestItemPacket decode(FriendlyByteBuf buf) {
        String itemId = buf.readUtf();
        int amount = buf.readInt();
        return new RequestItemPacket(itemId, amount);
    }

    public static void handle(RequestItemPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Server-side handling
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                // Process the item request on the server
                // For example, transfer items from storage to player inventory
                handleItemRequest(player, packet.itemId, packet.amount);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    //my code
    private static void handleItemRequest(ServerPlayer player, String itemId, int amount) {

        ReplicationDeviceBlockEntity replicationDeviceBlockEntity = ReplicationDeviceBlockEntity.getReplicationDeviceFromRaycastOrPersistentData(player);
        if(replicationDeviceBlockEntity == null) return;

        replicationDeviceBlockEntity.withdraw(player, ResourceLocation.parse(itemId), amount);
    }

    public String getItemId() {
        return itemId;
    }

    public int getAmount() {
        return amount;
    }
}