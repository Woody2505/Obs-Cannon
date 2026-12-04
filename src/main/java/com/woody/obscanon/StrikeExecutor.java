package com.woody.obscanon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.Random;

/**
 * Responsible for actually spawning the different orbital strike effects.
 * Strength scales by tier using values from ObsCanonConfig.
 */
public final class StrikeExecutor {

    private static final Random RANDOM = new Random();

    private StrikeExecutor() {}

    public static void fire(ServerPlayer player, ServerLevel level, BlockPos target, ShotType type, int tier) {
        int factor = ObsCanonConfig.CONFIG.factorForTier(tier);

        playFireSound(level, target, type);

        switch (type) {
            case NUKE -> fireNuke(level, target, factor);
            case STAB -> fireStab(level, target, factor);
            case SIDEWAYS -> fireSidewaysStab(level, target, player, factor);
            case WITHER -> fireWither(level, target, factor);
            case WOLF -> fireWolf(level, target, player, factor);
            case MINECART -> fireMinecart(level, target, factor);
            case BOSS -> fireBoss(level, target, factor);
            case WITHERNUKE -> fireWitherNuke(level, target, factor);
            case ARROW -> fireArrow(level, target, factor);
            case PORTAL -> firePortalStorm(level, target, factor);
            case STASIS -> {}
        }

        ObsCanonMod.LOGGER.info("{} fired {} (tier {}, factor {}) at {}",
                player.getName().getString(), type.getDisplayName(), tier, factor, target);
    }

    public static void fire(ServerPlayer player, ServerLevel level, BlockPos target, ShotType type) {
        fire(player, level, target, type, 1);
    }

    private static void playFireSound(ServerLevel level, BlockPos target, ShotType type) {
        var sound = switch (type) {
            case NUKE, WITHERNUKE -> SoundEvents.ELDER_GUARDIAN_CURSE;
            case STAB, SIDEWAYS -> SoundEvents.GENERIC_EXPLODE.value();
            case WITHER -> SoundEvents.WITHER_SPAWN;
            case WOLF -> SoundEvents.WOLF_GROWL;
            case MINECART -> SoundEvents.MINECART_RIDING;
            case BOSS -> SoundEvents.WITHER_SPAWN;
            case ARROW -> SoundEvents.ARROW_SHOOT;
            case PORTAL -> SoundEvents.PORTAL_TRAVEL;
            case STASIS -> SoundEvents.ENDERMAN_TELEPORT;
        };

        level.playSound(null, target.getX() + 0.5, target.getY() + 1, target.getZ() + 0.5,
                sound, SoundSource.HOSTILE, 1.8f, 0.9f + RANDOM.nextFloat() * 0.2f);
    }

    private static void fireNuke(ServerLevel level, BlockPos target, int factor) {
        int centerX = target.getX();
        int centerZ = target.getZ();
        int baseY = Math.min(level.getMaxY() - 10, target.getY() + 55);

        spawnTntFixed(level, centerX + 0.5, baseY, centerZ + 0.5, 90);

        int[] radii = {5, 10, 15, 20, 26, 32};
        int[] baseCounts = {16, 24, 32, 40, 48, 56};
        int ringCount = Math.min(radii.length, ObsCanonConfig.CONFIG.nukeRingCount);

        for (int r = 0; r < ringCount; r++) {
            int radius = radii[r];
            int count = baseCounts[r] * factor;
            double ringY = baseY - (r * 1.5);

            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                double x = centerX + 0.5 + radius * Math.cos(angle);
                double z = centerZ + 0.5 + radius * Math.sin(angle);
                double y = ringY + (RANDOM.nextDouble() - 0.5) * 0.8;
                spawnTntFixed(level, x, y, z, 75 + RANDOM.nextInt(25));
            }
        }
    }

    /**
     * Vertical stab: fixed TNT column that drills a hole downward.
     * Tier 1: down to around deepslate (Y=0).
     * Tier 2+: down to near bedrock.
     * TNT does not drift — zero velocity so the column stays tight.
     */
    private static void fireStab(ServerLevel level, BlockPos target, int factor) {
        int x = target.getX();
        int z = target.getZ();
        int topY = Math.min(level.getMaxY() - 5, Math.max(target.getY() + 48, 96));

        int bottomY;
        if (factor <= 1) {
            // Tier 1: stop around deepslate top (Y=0 in the overworld)
            bottomY = Math.max(level.getMinY() + 5, 0);
            if (target.getY() < 16) {
                bottomY = Math.max(level.getMinY() + 5, target.getY() - 40);
            }
        } else {
            // Tier 2+: all the way to near bedrock
            bottomY = level.getMinY() + 2;
        }

        int radius = Math.max(0, factor - 1); // wider shaft at higher tiers

        for (int y = topY; y >= bottomY; y--) {
            int fuse = 35 + (topY - y) / 10;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius + 0.1) continue;
                    spawnTntFixed(level, x + 0.5 + dx, y, z + 0.5 + dz, fuse);
                }
            }
        }
    }

    /**
     * Horizontal stab in the direction the player is looking.
     * Carves a tunnel from the aim point forward.
     */
    private static void fireSidewaysStab(ServerLevel level, BlockPos target, ServerPlayer player, int factor) {
        Vec3 look = player.getViewVector(1.0f);
        // Flatten to horizontal direction
        double lx = look.x;
        double lz = look.z;
        double len = Math.sqrt(lx * lx + lz * lz);
        if (len < 0.001) {
            lx = 1;
            lz = 0;
            len = 1;
        }
        lx /= len;
        lz /= len;

        int length = 40 + factor * 20;
        int radius = factor; // tunnel radius

        double startX = target.getX() + 0.5;
        double startY = target.getY() + 0.5;
        double startZ = target.getZ() + 0.5;

        for (int i = 0; i < length; i++) {
            double cx = startX + lx * i;
            double cz = startZ + lz * i;
            int fuse = 30 + i / 4;

            for (int dy = -radius; dy <= radius; dy++) {
                for (int lat = -radius; lat <= radius; lat++) {
                    if (dy * dy + lat * lat > radius * radius + 0.1) continue;
                    // Perpendicular offset in XZ
                    double ox = -lz * lat;
                    double oz = lx * lat;
                    spawnTntFixed(level, cx + ox, startY + dy, cz + oz, fuse);
                }
            }
        }
    }

    private static void fireWither(ServerLevel level, BlockPos target, int factor) {
        double centerX = target.getX() + 0.5;
        double centerZ = target.getZ() + 0.5;
        double baseY = Math.min(level.getMaxY() - 15, target.getY() + 50.0);

        double radius = 18.0 + factor * 6.5;
        int latSteps = 22 + factor * 5;
        int lonBase = 42 + factor * 16;
        int maxSkulls = Math.min(ObsCanonConfig.CONFIG.maxWitherSkulls, 1200 + factor * 900);

        int spawned = 0;

        for (int lat = 0; lat <= latSteps; lat++) {
            double theta = (Math.PI / 2.0) * (lat / (double) latSteps);
            double ringRadius = radius * Math.cos(theta);
            double ringY = baseY - radius * Math.sin(theta);

            int count = Math.max(14, (int) (lonBase * (0.4 + Math.cos(theta))));
            count = Math.min(count, 160);

            for (int lon = 0; lon < count; lon++) {
                if (spawned >= maxSkulls) break;

                double phi = 2 * Math.PI * lon / count;
                double x = centerX + ringRadius * Math.cos(phi);
                double z = centerZ + ringRadius * Math.sin(phi);

                x += (RANDOM.nextDouble() - 0.5) * 0.5;
                z += (RANDOM.nextDouble() - 0.5) * 0.5;
                double y = ringY + (RANDOM.nextDouble() - 0.5) * 0.3;

                WitherSkull skull = EntityTypes.WITHER_SKULL.create(level, EntitySpawnReason.TRIGGERED);
                if (skull == null) continue;

                skull.setPos(x, y, z);
                skull.setDangerous(true);
                skull.setOwner(null);

                double centerFactor = Math.sin(theta);
                double downward = -0.45 - centerFactor * 0.5 - RANDOM.nextDouble() * 0.18;
                double outward = 0.16 - centerFactor * 0.12 + RANDOM.nextDouble() * 0.05;

                double outX = x - centerX;
                double outZ = z - centerZ;
                double outLen = Math.max(0.1, Math.sqrt(outX * outX + outZ * outZ));

                skull.setDeltaMovement(new Vec3(
                        (outX / outLen) * outward,
                        downward,
                        (outZ / outLen) * outward
                ));

                level.addFreshEntity(skull);
                spawned++;
            }
        }
    }

    private static void fireWolf(ServerLevel level, BlockPos target, ServerPlayer owner, int factor) {
        int wolfCount = ObsCanonConfig.CONFIG.wolfBaseCount * factor;
        int duration = 20 * 60 * 10;

        for (int i = 0; i < wolfCount; i++) {
            double offsetX = (RANDOM.nextDouble() - 0.5) * 8;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 8;

            Wolf wolf = EntityTypes.WOLF.create(level, EntitySpawnReason.TRIGGERED);
            if (wolf == null) continue;

            wolf.setPos(target.getX() + 0.5 + offsetX, target.getY() + 1, target.getZ() + 0.5 + offsetZ);
            wolf.setTame(true, true);
            wolf.setOwner(owner);
            wolf.setHealth(wolf.getMaxHealth());

            wolf.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, 0));
            wolf.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, 0));
            wolf.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 1));

            wolf.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.WOLF_ARMOR));

            level.addFreshEntity(wolf);
        }
    }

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

    private static void fireBoss(ServerLevel level, BlockPos target, int factor) {
        int bossCount = ObsCanonConfig.CONFIG.bossBaseCount * factor;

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

        int creakingCount = Math.min(ObsCanonConfig.CONFIG.maxCreakings, 20 * factor);
        for (int i = 0; i < creakingCount; i++) {
            double offsetX = (RANDOM.nextDouble() - 0.5) * 12;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 12;

            var creaking = EntityTypes.CREAKING.create(level, EntitySpawnReason.TRIGGERED);
            if (creaking == null) continue;

            creaking.setPos(target.getX() + 0.5 + offsetX, target.getY() + 1, target.getZ() + 0.5 + offsetZ);
            level.addFreshEntity(creaking);
        }
    }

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
                spawnTntFixed(level, x, y, z, 60 + RANDOM.nextInt(40));
            }
        }
    }

    private static void fireArrow(ServerLevel level, BlockPos target, int factor) {
        double centerX = target.getX() + 0.5;
        double centerZ = target.getZ() + 0.5;
        double baseY = Math.min(level.getMaxY() - 5, target.getY() + 40.0);

        int arrowCount = ObsCanonConfig.CONFIG.arrowBaseCount * factor;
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

    private static void firePortalStorm(ServerLevel level, BlockPos target, int factor) {
        MinecraftServer server = level.getServer();
        if (server == null) return;

        double centerX = target.getX() + 0.5;
        double centerZ = target.getZ() + 0.5;
        int aimY = target.getY();

        int portalCount = Math.min(ObsCanonConfig.CONFIG.maxPortals, 8 + factor * 3);
        int cartsPerPortal = 3 + factor;
        int delayBetweenTicks = 20;

        int startTick = server.getTickCount();

        for (int p = 0; p < portalCount; p++) {
            final int index = p;
            int runAt = startTick + (p * delayBetweenTicks);

            server.schedule(new TickTask(runAt, () -> {
                if (level.getServer() == null) return;

                double angle = RANDOM.nextDouble() * 2 * Math.PI;
                double radius = 8.0 + RANDOM.nextDouble() * 42.0;

                int px = (int) Math.floor(centerX + Math.cos(angle) * radius);
                int pz = (int) Math.floor(centerZ + Math.sin(angle) * radius);

                int heightOffset = 20 + RANDOM.nextInt(21);
                int py = Math.min(level.getMaxY() - 12, aimY + heightOffset);

                boolean xAxis = (index % 2 == 0);
                placeFloatingPortal(level, px, py, pz, xAxis);

                double portalMidX = px + (xAxis ? 1.5 : 0.5);
                double portalMidZ = pz + (xAxis ? 0.5 : 1.5);
                double portalMidY = py + 2.0;

                double side = (index % 2 == 0) ? 1.0 : -1.0;
                double dirX = xAxis ? 0.0 : side;
                double dirZ = xAxis ? side : 0.0;

                for (int c = 0; c < cartsPerPortal; c++) {
                    double spawnX = portalMidX + dirX * 1.2;
                    double spawnZ = portalMidZ + dirZ * 1.2;
                    double spawnY = portalMidY + (RANDOM.nextDouble() - 0.5) * 0.6;

                    double speed = 0.28 + RANDOM.nextDouble() * 0.14;
                    double vx = dirX * speed + (RANDOM.nextDouble() - 0.5) * 0.06;
                    double vz = dirZ * speed + (RANDOM.nextDouble() - 0.5) * 0.06;
                    double vy = -0.05 - RANDOM.nextDouble() * 0.08;

                    spawnMinecartWithVelocity(level, spawnX, spawnY, spawnZ, vx, vy, vz);
                }
            }));
        }
    }

    private static void placeFloatingPortal(ServerLevel level, int x, int y, int z, boolean xAxis) {
        Direction.Axis axis = xAxis ? Direction.Axis.X : Direction.Axis.Z;

        for (int dy = 0; dy < 5; dy++) {
            for (int d = 0; d < 4; d++) {
                boolean edge = dy == 0 || dy == 4 || d == 0 || d == 3;
                int bx = xAxis ? x + d : x;
                int bz = xAxis ? z : z + d;
                BlockPos pos = new BlockPos(bx, y + dy, bz);

                if (edge) {
                    level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                } else {
                    level.setBlock(pos,
                            Blocks.NETHER_PORTAL.defaultBlockState()
                                    .setValue(NetherPortalBlock.AXIS, axis),
                            3);
                }
            }
        }
    }

    /** TNT that stays in place (no random drift) — used for stab columns. */
    private static void spawnTntFixed(ServerLevel level, double x, double y, double z, int fuseTicks) {
        PrimedTnt tnt = EntityTypes.TNT.create(level, EntitySpawnReason.TRIGGERED);
        if (tnt == null) return;

        tnt.setPos(x, y, z);
        tnt.setFuse(Math.max(1, fuseTicks));
        tnt.setDeltaMovement(0.0, 0.0, 0.0);
        level.addFreshEntity(tnt);
    }

    private static void spawnMinecart(ServerLevel level, double x, double y, double z) {
        spawnMinecartWithVelocity(level, x, y, z,
                (RANDOM.nextDouble() - 0.5) * 0.2,
                -0.1,
                (RANDOM.nextDouble() - 0.5) * 0.2);
    }

    private static void spawnMinecartWithVelocity(ServerLevel level, double x, double y, double z,
                                                 double vx, double vy, double vz) {
        MinecartTNT cart = EntityTypes.TNT_MINECART.create(level, EntitySpawnReason.TRIGGERED);
        if (cart == null) return;

        cart.setPos(x, y, z);
        cart.setDeltaMovement(vx, vy, vz);
        level.addFreshEntity(cart);
    }
}
