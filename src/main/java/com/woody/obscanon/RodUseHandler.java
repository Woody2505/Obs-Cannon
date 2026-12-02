package com.woody.obscanon;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Detects when a player right-clicks with one of our special fishing rods
 * and fires the corresponding orbital strike at the looked-at block.
 */
public final class RodUseHandler {

    private static final double MAX_RANGE = 200.0; // blocks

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
            return InteractionResult.PASS; // normal fishing rod
        }

        // Only server players
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        ServerLevel serverLevel = (ServerLevel) level;

        // Raycast where the player is looking
        BlockHitResult hit = raycast(serverPlayer, MAX_RANGE);

        if (hit.getType() != HitResult.Type.BLOCK) {
            serverPlayer.displayClientMessage(
                    Component.literal("§cNo valid target in range (max " + (int) MAX_RANGE + " blocks)."),
                    true
            );
            return InteractionResult.FAIL;
        }

        BlockPos target = hit.getBlockPos();

        // Consume the rod (one-time use)
        stack.shrink(1);

        // Fire!
        serverPlayer.displayClientMessage(
                Component.literal("§eFiring " + type.getDisplayName() + "..."),
                true
        );

        StrikeExecutor.fire(serverPlayer, serverLevel, target, type);

        // Prevent normal fishing rod behavior
        return InteractionResult.SUCCESS;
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
