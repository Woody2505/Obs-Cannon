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
     * Spoke-style Orbital Wither Cannon (Unstable SMP):
     * Spawns a large dome of blue (dangerous) wither skulls high above the target.
     * They rain / expand downward, destroy obsidian/water/lava and apply wither.
     */
    private static void fireWither(ServerLevel level, BlockPos target) {
        double centerX = target.getX() + 0.5;
        double centerZ = target.getZ() + 0.5;
        double originY = Math.min(level.getMaxY() - 5, target.getY() + 45.0);

        // Number of skulls – not too crazy for performance, still looks like a real barrage
        int skullCount = 80;

        // Golden-angle distribution for even dome coverage (Fibonacci sphere style)
        double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0)); // ~2.399

        for (int i = 0; i < skullCount; i++) {
            // y goes from ~0.15 (near top of lower hemisphere) to ~0.85
            double t = (double) i / (skullCount - 1);
            double yOffset = 0.15 + t * 0.7;           // 0.15 → 0.85
            double radiusAtY = Math.sqrt(1.0 - yOffset * yOffset) * 18.0; // max radius ~18 blocks

            double theta = i * goldenAngle;

            double spawnX = centerX + radiusAtY * Math.cos(theta);
            double spawnZ = centerZ + radiusAtY * Math.sin(theta);
            double spawnY = originY - yOffset * 12.0; // dome hangs a bit below originY

            // Small random jitter so it doesn't look perfectly regular
            spawnX += (RANDOM.nextDouble() - 0.5) * 1.8;
            spawnY += (RANDOM.nextDouble() - 0.5) * 1.5;
            spawnZ += (RANDOM.nextDouble() - 0.5) * 1.8;

            WitherSkull skull = EntityType.WITHER_SKULL.create(level);
            if (skull == null) continue;

            skull.setPos(spawnX, spawnY, spawnZ);

            // Make them blue / dangerous (breaks more blocks, stronger explosion)
            skull.setDangerous(true);

            // Direction: mostly downward + slight outward expansion
            Vec3 toTarget = new Vec3(centerX - spawnX, (target.getY() + 1) - spawnY, centerZ - spawnZ);
            Vec3 direction = toTarget.normalize().scale(0.9 + RANDOM.nextDouble() * 0.4);

            // Extra downward push
            direction = direction.add(0, -0.35, 0);

            skull.setDeltaMovement(direction);
            skull.setOwner(null);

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
