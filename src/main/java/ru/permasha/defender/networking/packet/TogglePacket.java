package ru.permasha.defender.networking.packet;

import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ru.permasha.defender.Defender;
import ru.permasha.defender.common.PermissionUtils;
import ru.permasha.defender.common.Permissions;
import ru.permasha.defender.data.PlayerDataCapabilityProvider;

import java.util.function.Supplier;

public class TogglePacket {
    private final boolean state;

    public TogglePacket(boolean state) {
        this.state = state;
    }

    public static void encode(TogglePacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.state);
    }

    public static TogglePacket decode(FriendlyByteBuf buf) {
        return new TogglePacket(buf.readBoolean());
    }

    public static void handle(TogglePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer serverPlayer = ctx.get().getSender();
            if (serverPlayer != null) {
                serverPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(cap -> {

                    if (!PermissionUtils.hasPermission(serverPlayer, Permissions.PVP_TOGGLE)) {

                        serverPlayer.displayClientMessage(Component
                                .literal("Недостаточно прав!")
                                .withStyle(ChatFormatting.RED), true);

                        cap.setStateActive(false);
                        Defender.sendNonLocal(new SyncPacket(false), serverPlayer);
                        return;
                    }

                    cap.setStateActive(packet.state);
                    Defender.sendNonLocal(new SyncPacket(packet.state), serverPlayer);
                });
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
