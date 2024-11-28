package ru.permasha.defender.networking.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import ru.permasha.defender.client.ClientPacketHandler;
import ru.permasha.defender.data.PlayerDataCapabilityProvider;

import java.util.function.Supplier;

public class SyncPacket {
    public final boolean value;

    public SyncPacket(boolean value) {
        this.value = value;
    }

    public static void encode(SyncPacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.value);
    }

    public static SyncPacket decode(FriendlyByteBuf buf) {
        return new SyncPacket(buf.readBoolean());
    }

    public static void handle(SyncPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Определяем, на какой стороне выполняется обработка
            if (ctx.get().getDirection().getReceptionSide() == LogicalSide.CLIENT) {
                ClientPacketHandler.handle(packet);
            } else if (ctx.get().getDirection().getReceptionSide() == LogicalSide.SERVER) {

                ServerPlayer player = ctx.get().getSender();
                if (player != null) {
                    player.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(cap -> {

                        cap.setStateActive(packet.value);
                    });
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
