package com.anionianonion.idleify.network.packets;

import com.anionianonion.idleify.screen.ReplicationDeviceMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

//ty DeepWiki - https://deepwiki.com/MinecraftForge/MinecraftForge
public class SyncItemStoragePacket {
    private final Map<String, Integer> itemStorage;

    public SyncItemStoragePacket(Map<String, Integer> itemStorage) {
        this.itemStorage = itemStorage;
    }

    public static void encode(SyncItemStoragePacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.itemStorage.size());
        for (Map.Entry<String, Integer> entry : packet.itemStorage.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeInt(entry.getValue());
        }
    }

    public static SyncItemStoragePacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        Map<String, Integer> itemStorage = new HashMap<>();
        for (int i = 0; i < size; i++) {
            String key = buf.readUtf();
            int value = buf.readInt();
            itemStorage.put(key, value);
        }
        return new SyncItemStoragePacket(itemStorage);
    }

    public static void handle(SyncItemStoragePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            //clientside
            Player player = Minecraft.getInstance().player;
            if (player != null && player.containerMenu instanceof ReplicationDeviceMenu menu) {
                // Update the menu's item storage with the synced data
                menu.updateItemStorage((HashMap<String, Integer>) packet.getItemStorage());
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public Map<String, Integer> getItemStorage() {
        return itemStorage;
    }
}