package ru.permasha.defender.events;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.RecipeBook;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.RecipeBookManager;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.permission.PermissionAPI;
import ru.permasha.defender.Defender;
import ru.permasha.defender.common.PermissionUtils;
import ru.permasha.defender.common.Permissions;
import ru.permasha.defender.data.PlayerData;
import ru.permasha.defender.data.PlayerDataCapabilityProvider;
import ru.permasha.defender.networking.packet.SyncPacket;
import ru.permasha.defender.networking.packet.TogglePacket;
import ru.permasha.defender.ui.ToggleButton;

public class ClientModEvents {

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen inventoryScreen) {
            // Создаём текстуры
            ResourceLocation backgroundTexture = new ResourceLocation(Defender.MODID, "textures/switch_background.png");
            ResourceLocation toggleTexture = new ResourceLocation(Defender.MODID, "textures/switch.png");
            ResourceLocation toggleTextureLight = new ResourceLocation(Defender.MODID, "textures/switch_highlighted.png");

            int buttonX = inventoryScreen.getGuiLeft() + 138;
            // Check if the recipe book is open

            int buttonY = inventoryScreen.getGuiTop() + 60;  // Смещение от верхнего края GUI
            int buttonWidth = 20;
            int buttonHeight = 18;

            Player player = Minecraft.getInstance().player;

            if (player == null) {
                return;
            }

            player.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(data -> {
                ToggleButton toggleButton = new ToggleButton(buttonX, buttonY, buttonWidth, buttonHeight, backgroundTexture, toggleTexture, toggleTextureLight, (button) -> {
                    // Логика при нажатии
                    boolean newState = !data.isStateActive();

                    button.setState(newState);
                    Defender.sendMSGToServer(new TogglePacket(newState));

                });

                toggleButton.setState(data.isStateActive());

                // Добавляем кнопку на экран
                event.addListener(toggleButton);

                toggleButton.setOnUpdate(() -> {
                    player.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(datas -> {
                        toggleButton.setState(datas.isStateActive());
                    });
                    toggleButton.x = inventoryScreen.getGuiLeft() + 148;
                });
            });

        }
    }

}
