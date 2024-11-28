package ru.permasha.defender.common;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Optional;

public class PermissionUtils {

    public static boolean hasPermission(ServerPlayer player, String permission) {
        LuckPerms luckPerms = LuckPermsProvider.get();

        @Nullable User user = luckPerms.getUserManager().getUser(player.getUUID());
        if (user != null) {
            return user.getCachedData().getPermissionData().checkPermission(permission).asBoolean();
        }
        return false;
    }

}
