package com.woody.obscanon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.Random;

/**
 * Responsible for actually spawning the different orbital strike effects.
 * Tier 1 = 1x, Tier 2 = 3x, Tier 3 = 9x strength (more entities / stronger effects).
 */
public final class StrikeExecutor {

    private static final Random RANDOM = new Random();

    private StrikeExecutor() {}

    public static void fire(ServerPlayer player, ServerLevel level, BlockPos target, ShotType type, int tier) {
        int factor = switch (Math.max(1, Math.min(3, tier))) {
            case 2 -> 3;
            case 3 -> 9;
            default -> 1;
        };

        switch (type) {
            case NUKE -> fireNuke(level, target, factor);
            case STAB -> fireStab(level, target, factor);
            case WITHER -> fireWither(level, target, factor);
            case WOLF -> fireWolf(level, target, player, factor);
            case MINECART -> fireMinecart(level, target, factor);
            case BOSS -> fireBoss(level, target, factor);
            case WITHERNUKE -> fireWitherNuke(level, target, factor);
            case ARROW -> fireArrow(level, target, factor);
            case STASIS -> {} // handled specially in RodUseHandler
        }

        ObsCanonMod.LOGGER.info("{} fired {} (tier {}, factor {}) at {}",
                player.getName().getString(), type.getDisplayName(), tier, factor, target);
    }

    // Backward compatible overload (tier 1)
    public static void fire(ServerPlayer player, ServerLevel level, BlockPos target, ShotType type) {
        fire(player, level, target, type, 1);
    }

    /** Classic nuke: several rings of TNT above the target. */
    private static void fireNuke(ServerLevel level, BlockPos target, int factor) {
        int centerX = target.getX();
        int centerZ = target.getZ();
        int baseY = Math.min(level.getMaxY() - 10, target.getY() + 60);

        spawnTnt(level, centerX + 0.5, baseY, centerZ + 0.5, 80);

        int[] radii = {6, 12, 18, 25};
        int[] counts = {12, 20, 28, 36};

        for (int r = 0; r < radii.length; r++) {
            int radius = radii[r];
            int count = counts[r] * factor;
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                double x = centerX + 0.5 + radius * Math.cos(angle);
                double z = centerZ + 0.5 + radius * Math.sin(angle);
                double y = baseY + RANDOM.nextInt(5) - 2;
                spawnTnt(level, x, y, z, 70 + RANDOM.nextInt(30));
            }
        }
    }

    /** Stab shot: vertical column of TNT. */
    private static void fireStab(ServerLevel level, BlockPos target, int factor) {
        int x = target.getX();
        int z = target.getZ();
        int topY = Math.min(level.getMaxY() - 5, target.getY() + 80);
        int bottomY = Math.max(level.getMinY() + 5, target.getY() - 5);

        int step = Math.max(1, 3 - factor / 3); // denser for higher tiers
        for (int y = topY; y >= bottomY; y -= step) {
            for (int extra = 0; extra < factor; extra++) {
                double offsetX = (RANDOM.nextDouble() - 0.5) * 1.5;
                double offsetZ = (RANDOM.nextDouble() - 0.5) * 1.5;
                spawnTnt(level, x + 0.5 + offsetX, y, z + 0.5 + offsetZ, 40 + (topY - y) / 4);
            }
        }
    }

    /** Spoke-style orbital wither cannon (blue skulls dome). */
    private static void fireWither(ServerLevel level, BlockPos target, int factor) {
        double centerX = target.getX() + 0.5;
        double centerZ = target.getZ() + 0.5;
        double originY = Math.min(level.getMaxY() - 5, target.getY() + 45.0);

        int skullCount = 80 * factor;
        double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));

        for (int i = 0; i < skullCount; i++) {
            double t = (double) i / (skullCount - 1);
            double yOffset = 0.15 + t * 0.7;
            double radiusAtY = Math.sqrt(1.0 - yOffset * yOffset) * (18.0 + factor * 2);

            double theta = i * goldenAngle;

            double spawnX = centerX + radiusAtY * Math.cos(theta) + (RANDOM.nextDouble() - 0.5) * 1.8;
            double spawnZ = centerZ + radiusAtY * Math.sin(theta) + (RANDOM.nextDouble() - 0.5) * 1.8;
            double spawnY = originY - yOffset * 12.0 + (RANDOM.nextDouble() - 0.5) * 1.5;

            WitherSkull skull = EntityTypes.WITHER_SKULL.create(level, EntitySpawnReason.TRIGGERED);
            if (skull == null) continue;

            skull.setPos(spawnX, spawnY, spawnZ);
            skull.setDangerous(true);

            Vec3 toTarget = new Vec3(centerX - spawnX, (target.getY() + 1) - spawnY, centerZ - spawnZ);
            Vec3 direction = toTarget.normalize().scale(0.9 + RANDOM.nextDouble() * 0.4).add(0, -0.35, 0);

            skull.setDeltaMovement(direction);
            skull.setOwner(null);
            level.addFreshEntity(skull);
        }
    }

    /** Pack of buffed wolves. */
    private static void fireWolf(ServerLevel level, BlockPos target, ServerPlayer owner, int factor) {
        int wolfCount = 18 * factor;
        int amplifier = Math.min(4, factor); // higher tier = stronger effects

        for (int i = 0; i < wolfCount; i++) {
            double offsetX = (RANDOM.nextDouble() - 0.5) * 8;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 8;

            Wolf wolf = EntityTypes.WOLF.create(level, EntitySpawnReason.TRIGGERED);
            if (wolf == null) continue;

            wolf.setPos(target.getX() + 0.5 + offsetX, target.getY() + 1, target.getZ() + 0.5 + offsetZ);
            wolf.setTame(true, true);
            wolf.setOwner(owner);
            wolf.setHealth(40.0f + factor * 10);

            wolf.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 20 * 60 * 5, amplifier));
            wolf.addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 60 * 5, amplifier));
            wolf.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 60 * 5, amplifier));
            wolf.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 60 * 5, 0));

            level.addFreshEntity(wolf);
        }
    }

    /** TNT Minecart Shot – rings of primed TNT minecarts. */
    private static void fireMinecart(ServerLevel level, BlockPos target, int factor) {
        int centerX = target.getX();
        int centerZ = target.getZ();
        int baseY = Math.min(level.getMaxY() - 10, target.getY() + 55);

        spawnMinecart(level, centerX + 0.5, baseY, centerZ + 0.5);

        int[] radii = {5, 10, 16, 22};
        int[] counts = {8, 14, 20, 26};

        for (int r = 0; r < radii.length; r++) {
            int radius = radii[r];
            int count = counts[r] * factor;
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                double x = centerX + 0.5 + radius * Math.cos(angle);
                double z = centerZ + 0.5 + radius * Math.sin(angle);
                double y = baseY + RANDOM.nextInt(4) - 1;
                spawnMinecart(level, x, y, z);
            }
        }
    }

    /** Boss Cannon – spawns Withers + Wardens at the target. */
    private static void fireBoss(ServerLevel level, BlockPos target, int factor) {
        int bossCount = 2 * factor;

        for (int i = 0; i < bossCount; i++) {
            double offsetX = (RANDOM.nextDouble() - 0.5) * 6;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 6;

            WitherBoss wither = EntityTypes.WITHER.create(level, EntitySpawnReason.TRIGGERED);
            if (wither == null) continue;

            wither.setPos(target.getX() + 0.5 + offsetX, target.getY() + 3, target.getZ() + 0.5 + offsetZ);
            level.addFreshEntity(wither);
        }

        for (int i = 0; i < bossCount; i++) {
            double offsetX = (RANDOM.nextDouble() - 0.5) * 8;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 8;

            Warden warden = EntityTypes.WARDEN.create(level, EntitySpawnReason.TRIGGERED);
            if (warden == null) continue;

            warden.setPos(target.getX() + 0.5 + offsetX, target.getY() + 1, target.getZ() + 0.5 + offsetZ);
            level.addFreshEntity(warden);
        }
    }

    /** Wither Nuke – big blue skull dome + TNT rings. */
    private static void fireWitherNuke(ServerLevel level, BlockPos target, int factor) {
        fireWither(level, target, factor);

        int centerX = target.getX();
        int centerZ = target.getZ();
        int baseY = Math.min(level.getMaxY() - 10, target.getY() + 50);

        int[] radii = {8, 15, 22};
        int[] counts = {16, 24, 32};

        for (int r = 0; r < radii.length; r++) {
            int radius = radii[r];
            int count = counts[r] * factor;
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                double x = centerX + 0.5 + radius * Math.cos(angle);
                double z = centerZ + 0.5 + radius * Math.sin(angle);
                double y = baseY + RANDOM.nextInt(6) - 2;
                spawnTnt(level, x, y, z, 60 + RANDOM.nextInt(40));
            }
        }
    }

    /**
     * Arrow Shot – dense rain of arrows from above the target.
     * High velocity + critical for good damage and totem-piercing feel.
     */
    private static void fireArrow(ServerLevel level, BlockPos target, int factor) {
        double centerX = target.getX() + 0.5;
        double centerZ = target.getZ() + 0.5;
        double baseY = Math.min(level.getMaxY() - 5, target.getY() + 40.0);

        int arrowCount = 120 * factor;
        double damage = 6.0 * factor;

        for (int i = 0; i < arrowCount; i++) {
            double angle = RANDOM.nextDouble() * 2 * Math.PI;
            double radius = Math.sqrt(RANDOM.nextDouble()) * (12.0 + factor * 2);

            double spawnX = centerX + Math.cos(angle) * radius;
            double spawnZ = centerZ + Math.sin(angle) * radius;
            double spawnY = baseY + RANDOM.nextDouble() * 8.0;

            Arrow arrow = EntityTypes.ARROW.create(level, EntitySpawnReason.TRIGGERED);
            if (arrow == null) continue;

            arrow.setPos(spawnX, spawnY, spawnZ);
            arrow.setOwner(null);
            arrow.setBaseDamage(damage);
            arrow.setCritArrow(true);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;

            double vx = (RANDOM.nextDouble() - 0.5) * 0.15;
            double vz = (RANDOM.nextDouble() - 0.5) * 0.15;
            arrow.setDeltaMovement(vx, -2.8 - RANDOM.nextDouble() * 0.6, vz);

            level.addFreshEntity(arrow);
        }
    }

    private static void spawnTnt(ServerLevel level, double x, double y, double z, int fuseTicks) {
        PrimedTnt tnt = EntityTypes.TNT.create(level, EntitySpawnReason.TRIGGERED);
        if (tnt == null) return;

        tnt.setPos(x, y, z);
        tnt.setFuse(fuseTicks);
        tnt.setDeltaMovement(
                (RANDOM.nextDouble() - 0.5) * 0.15,
                -0.05,
                (RANDOM.nextDouble() - 0.5) * 0.15
        );
        level.addFreshEntity(tnt);
    }

    private static void spawnMinecart(ServerLevel level, double x, double y, double z) {
        MinecartTNT cart = EntityTypes.TNT_MINECART.create(level, EntitySpawnReason.TRIGGERED);
        if (cart == null) return;

        cart.setPos(x, y, z);
        cart.setDeltaMovement(
                (RANDOM.nextDouble() - 0.5) * 0.2,
                -0.1,
                (RANDOM.nextDouble() - 0.5) * 0.2
        );
        level.addFreshEntity(cart);
    }
}
