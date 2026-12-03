package com.woody.obscanon;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Unstable-style: when a player kills another player, play the Wither death sound.
 */
public final class PlayerKillSoundHandler {

    private PlayerKillSoundHandler() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register(PlayerKillSoundHandler::onDeath);
    }

    private static void onDeath(LivingEntity entity, DamageSource source) {
        // Only when a player dies
        if (!(entity instanceof ServerPlayer victim)) {
            return;
        }

        // Only when killed by another player (PvP)
        if (!(source.getEntity() instanceof ServerPlayer)) {
            return;
        }

        // Play Wither death sound at the victim's position (audible for everyone nearby)
        victim.level().playSound(
                null,
                victim.getX(),
                victim.getY(),
                victim.getZ(),
                SoundEvents.WITHER_DEATH,
                SoundSource.HOSTILE,
                1.5f,
                1.0f
        );
    }
}
