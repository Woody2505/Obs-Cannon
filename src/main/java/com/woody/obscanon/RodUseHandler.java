package com.woody.obscanon;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Detects when a player right-clicks with one of our special fishing rods
 * and either fires a strike or handles the Stasis Rod logic.
 */
public final class RodUseHandler {

    private RodUseHandler() {}

    public static void register() {
        UseItemCallback.EVENT.register(RodUseHandler::onUseItem);
    }

    private static InteractionResult onUseItem(Player player, Level level, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        ShotType type = ShotType.fromStack(stack);

        if (type == null) {
            return InteractionResult.PASS;
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        ServerLevel serverLevel = (ServerLevel) level;

        if (type == ShotType.STASIS) {
            return handleStasis(serverPlayer, serverLevel, stack);
        }

        double maxRange = ObsCanonConfig.CONFIG.maxRange;
        BlockHitResult hit = raycast(serverPlayer, maxRange);

        if (hit.getType() != HitResult.Type.BLOCK) {
            serverPlayer.sendSystemMessage(
                    Component.literal("§cNo valid target in range (max " + (int) maxRange + " blocks)."),
                    true
            );
            return InteractionResult.FAIL;
        }

        BlockPos target = hit.getBlockPos();
        int tier = ShotType.getTierFromStack(stack);

        if (ObsCanonConfig.CONFIG.rodsBreak) {
            stack.shrink(1);
            playRodBreakSound(serverLevel, serverPlayer);
        }

        String tierSuffix = tier > 1 ? " (Tier " + tier + ")" : "";
        serverPlayer.sendSystemMessage(
                Component.literal("§eFiring " + type.getDisplayName() + tierSuffix + "..."),
                true
        );

        StrikeExecutor.fire(serverPlayer, serverLevel, target, type, tier);

        return InteractionResult.SUCCESS;
    }

    private static InteractionResult handleStasis(ServerPlayer player, ServerLevel level, ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = customData != null ? customData.copyTag() : new CompoundTag();

        boolean hasPos = tag.contains("stasis_x");

        if (!hasPos) {
            tag.putDouble("stasis_x", player.getX());
            tag.putDouble("stasis_y", player.getY());
            tag.putDouble("stasis_z", player.getZ());
            tag.putString("stasis_dim", level.dimension().identifier().toString());

            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

            stack.set(DataComponents.CUSTOM_NAME,
                    Component.literal("§3Stasis Rod §7(Set)"));

            player.sendSystemMessage(
                    Component.literal("§aStasis point saved at your current location!"),
                    true
            );
            return InteractionResult.SUCCESS;
        } else {
            double x = tag.getDoubleOr("stasis_x", 0.0);
            double y = tag.getDoubleOr("stasis_y", 0.0);
            double z = tag.getDoubleOr("stasis_z", 0.0);

            player.teleportTo(x, y, z);

            stack.shrink(1);
            playRodBreakSound(level, player);

            player.sendSystemMessage(
                    Component.literal("§bTeleported to stasis point!"),
                    true
            );
            return InteractionResult.SUCCESS;
        }
    }

    /** Vanilla sound when a tool/fishing rod breaks. */
    private static void playRodBreakSound(ServerLevel level, ServerPlayer player) {
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ITEM_BREAK,
                SoundSource.PLAYERS,
                1.0f,
                0.9f + player.getRandom().nextFloat() * 0.2f
        );
    }

    private static BlockHitResult raycast(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition(1.0f);
        Vec3 look = player.getViewVector(1.0f);
        Vec3 end = eye.add(look.scale(range));

        return player.level().clip(new ClipContext(
                eye,
                end,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player
        ));
    }
}
