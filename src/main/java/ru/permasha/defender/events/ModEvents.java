package ru.permasha.defender.events;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import ru.permasha.defender.Defender;
import ru.permasha.defender.common.PermissionUtils;
import ru.permasha.defender.common.Permissions;
import ru.permasha.defender.data.PlayerData;
import ru.permasha.defender.data.PlayerDataCapabilityProvider;
import ru.permasha.defender.networking.packet.SyncPacket;
import ru.permasha.defender.networking.packet.TogglePacket;

public class ModEvents {

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).isPresent()) {
                event.addCapability(new ResourceLocation(Defender.MODID, "properties"), new PlayerDataCapabilityProvider());
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(PlayerData.class);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(data -> {

                if (!PermissionUtils.hasPermission(serverPlayer, Permissions.PVP_TOGGLE)) {
                    data.setStateActive(false);
                }

                Defender.sendNonLocal(new SyncPacket(data.isStateActive()), serverPlayer);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(data -> {
                Defender.sendNonLocal(new SyncPacket(data.isStateActive()), serverPlayer);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event) {

        ServerPlayer original = (ServerPlayer) event.getOriginal();
        ServerPlayer player = (ServerPlayer) event.getEntity();

        original.reviveCaps();
        original.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(oldCap -> {

            player.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(newCap -> {
                newCap.setStateActive(oldCap.isStateActive());

            });
        });

        original.invalidateCaps();
    }


    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(data -> {
                Defender.sendNonLocal(new SyncPacket(data.isStateActive()), serverPlayer);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerHurt(LivingAttackEvent event) {

        if (event.getEntity() instanceof ServerPlayer targetPlayer) {

            DamageSource source = event.getSource();
            if (source.getEntity() instanceof ServerPlayer attackerPlayer) {

                targetPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(targetCap -> {
                    attackerPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(attackerCap -> {

                        if (attackerCap.isStateActive()) {
                            attackerPlayer.displayClientMessage(Component
                                    .literal("У вас включен режим защиты!")
                                    .withStyle(ChatFormatting.RED), true);
                            event.setCanceled(true);
                            return;
                        }

                        if (targetCap.isStateActive()) {
                            attackerPlayer.displayClientMessage(Component
                                    .literal("У игрока включен режим защиты!")
                                    .withStyle(ChatFormatting.RED), true);
                            event.setCanceled(true);
                            return;
                        }
                    });
                });

            } else if (source.isProjectile()) {
                // Снаряды (луки, трезубцы)
                if (source.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof ServerPlayer shooter) {

                    targetPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(targetCap -> {
                        shooter.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(attackerCap -> {

                            if (attackerCap.isStateActive()) {
                                shooter.displayClientMessage(Component
                                        .literal("У вас включен режим защиты!")
                                        .withStyle(ChatFormatting.RED), true);
                                event.setCanceled(true);
                                return;
                            }

                            if (targetCap.isStateActive()) {
                                shooter.displayClientMessage(Component
                                        .literal("У игрока включен режим защиты!")
                                        .withStyle(ChatFormatting.RED), true);
                                event.setCanceled(true);
                                return;
                            }
                        });
                    });
                }
            } else if (source.getEntity() instanceof TamableAnimal pet) {
                // Питомцы
                if (pet.getOwner() instanceof ServerPlayer owner) {
                    targetPlayer.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(targetCap -> {

                        owner.getCapability(PlayerDataCapabilityProvider.PLAYER_DATA).ifPresent(attackerCap -> {

                            if (attackerCap.isStateActive()) {
                                owner.displayClientMessage(Component
                                        .literal("У вас включен режим защиты!")
                                        .withStyle(ChatFormatting.RED), true);
                                event.setCanceled(true);
                                return;
                            }

                            if (targetCap.isStateActive()) {
                                owner.displayClientMessage(Component
                                        .literal("У игрока включен режим защиты!")
                                        .withStyle(ChatFormatting.RED), true);
                                event.setCanceled(true);
                                return;
                            }
                        });
                    });

                }
            }
        }
    }

}
