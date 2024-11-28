package ru.permasha.defender.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import ru.permasha.defender.data.PlayerDataCapabilityProvider;
import ru.permasha.defender.networking.packet.SyncPacket;

public class ClientPacketHandler {

    public static void handle(SyncPacket packet) {
        Player player = Minecraft.getInstance().player; // Локальный игрок
        if (player != null) {
            player.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(cap -> {
                cap.setStateActive(packet.value);
            });
        }
    }

}
