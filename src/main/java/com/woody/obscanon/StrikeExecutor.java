package com.woody.obscanon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.Random;

/**
 * Responsible for actually spawning the different orbital strike effects.
 */
public final class StrikeExecutor {

    private static final Random RANDOM = new Random();

    private StrikeExecutor() {}

    public static void fire(ServerPlayer player, ServerLevel level, BlockPos target, ShotType type) {
        switch (type) {
            case NUKE -> fireNuke(level, target);
            case STAB -> fireStab(level, target);
            case WITHER -> fireWither(level, target);
            case WOLF -> fireWolf(level, target, player);
        }

        ObsCanonMod.LOGGER.info("{} fired {} at {}", player.getName().getString(), type.getDisplayName(), target);
    }

    /**
     * Classic-ish nuke: several rings of TNT above the target.
     * Kept relatively light so it doesn't lag too hard on first test.
     */
    private static void fireNuke(ServerLevel level, BlockPos target) {
        int centerX = target.getX();
        int centerZ = target.getZ();
        int baseY = Math.min(level.getMaxY() - 10, target.getY() + 60);

        // Center charge
        spawnTnt(level, centerX + 0.5, baseY, centerZ + 0.5, 80);

        // A few rings
        int[] radii = {6, 12, 18, 25};
        int[] counts = {12, 20, 28, 36};

        for (int r = 0; r < radii.length; r++) {
            int radius = radii[r];
            int count = counts[r];
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                double x = centerX + 0.5 + radius * Math.cos(angle);
                double z = centerZ + 0.5 + radius * Math.sin(angle);
                // Slight height variation
                double y = baseY + RANDOM.nextInt(5) - 2;
                spawnTnt(level, x, y, z, 70 + RANDOM.nextInt(30));
            }
        }
    }

    /**
     * Stab shot: vertical column of TNT from high up down toward the target.
     */
    private static void fireStab(ServerLevel level, BlockPos target) {
        int x = target.getX();
        int z = target.getZ();
        int topY = Math.min(level.getMaxY() - 5, target.getY() + 80);
        int bottomY = Math.max(level.getMinY() + 5, target.getY() - 5);

        for (int y = topY; y >= bottomY; y -= 3) {
            double offsetX = (RANDOM.nextDouble() - 0.5) * 1.5;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 1.5;
            spawnTnt(level, x + 0.5 + offsetX, y, z + 0.5 + offsetZ, 40 + (topY - y) / 4);
        }
    }

    /**
     * Wither-style: shoots several wither skulls that explode on impact / after short time.
     */
    private static void fireWither(ServerLevel level, BlockPos target) {
        Vec3 targetPos = Vec3.atCenterOf(target);

        for (int i = 0; i < 12; i++) {
            double angle = 2 * Math.PI * i / 12.0;
            double spawnX = target.getX() + 0.5 + Math.cos(angle) * 4;
            double spawnZ = target.getZ() + 0.5 + Math.sin(angle) * 4;
            double spawnY = target.getY() + 25 + RANDOM.nextInt(10);

            WitherSkull skull = EntityType.WITHER_SKULL.create(level);
            if (skull == null) continue;

            skull.setPos(spawnX, spawnY, spawnZ);
            Vec3 direction = targetPos.subtract(spawnX, spawnY, spawnZ).normalize().scale(1.4);
            skull.setDeltaMovement(direction);
            skull.setOwner(null); // dangerous skulls
            level.addFreshEntity(skull);
        }
    }

    /**
     * Spawns a pack of strong wolves at the target that are angry at nearby hostiles / friendly to the shooter.
     */
    private static void fireWolf(ServerLevel level, BlockPos target, ServerPlayer owner) {
        for (int i = 0; i < 18; i++) {
            double offsetX = (RANDOM.nextDouble() - 0.5) * 8;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 8;

            Wolf wolf = EntityType.WOLF.create(level);
            if (wolf == null) continue;

            wolf.setPos(target.getX() + 0.5 + offsetX, target.getY() + 1, target.getZ() + 0.5 + offsetZ);
            wolf.setTame(true, true);
            wolf.setOwner(owner);
            wolf.setHealth(40.0f);

            // Buffs so they are actually useful
            wolf.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 60 * 5, 1)); // Strength II
            wolf.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 60 * 5, 1)); // Speed II
            wolf.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 60 * 5, 1));
            wolf.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 60 * 5, 0));

            level.addFreshEntity(wolf);
        }
    }

    private static void spawnTnt(ServerLevel level, double x, double y, double z, int fuseTicks) {
        PrimedTnt tnt = EntityType.TNT.create(level);
        if (tnt == null) return;

        tnt.setPos(x, y, z);
        tnt.setFuse(fuseTicks);
        // Little random velocity so they don't all sit perfectly stacked
        tnt.setDeltaMovement(
                (RANDOM.nextDouble() - 0.5) * 0.15,
                -0.05,
                (RANDOM.nextDouble() - 0.5) * 0.15
        );
        level.addFreshEntity(tnt);
    }
}
