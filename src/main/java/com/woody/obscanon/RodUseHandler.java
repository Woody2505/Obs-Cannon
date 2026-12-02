package com.woody.obscanon;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

    private static final double MAX_RANGE = 200.0;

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

        // ===== STASIS ROD (special behavior) =====
        if (type == ShotType.STASIS) {
            return handleStasis(serverPlayer, serverLevel, stack);
        }

        // ===== Normal strike rods =====
        BlockHitResult hit = raycast(serverPlayer, MAX_RANGE);

        if (hit.getType() != HitResult.Type.BLOCK) {
            serverPlayer.sendSystemMessage(
                    Component.literal("§cNo valid target in range (max " + (int) MAX_RANGE + " blocks)."),
                    true
            );
            return InteractionResult.FAIL;
        }

        BlockPos target = hit.getBlockPos();
        int tier = ShotType.getTierFromStack(stack);

        // Consume the rod (one-time use)
        stack.shrink(1);

        String tierSuffix = tier > 1 ? " (Tier " + tier + ")" : "";
        serverPlayer.sendSystemMessage(
                Component.literal("§eFiring " + type.getDisplayName() + tierSuffix + "..."),
                true
        );

        StrikeExecutor.fire(serverPlayer, serverLevel, target, type, tier);

        return InteractionResult.SUCCESS;
    }

    /**
     * Stasis Rod logic:
     * - First use: save the player's current position on the rod.
     * - Second use: teleport back to the saved point and consume the rod.
     */
    private static InteractionResult handleStasis(ServerPlayer player, ServerLevel level, ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = customData != null ? customData.copyTag() : new CompoundTag();

        boolean hasPos = tag.contains("stasis_x");

        if (!hasPos) {
            // Save current player position
            tag.putDouble("stasis_x", player.getX());
            tag.putDouble("stasis_y", player.getY());
            tag.putDouble("stasis_z", player.getZ());
            tag.putString("stasis_dim", level.dimension().identifier().toString());

            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

            // Update the name so you can see it's set
            stack.set(DataComponents.CUSTOM_NAME,
                    Component.literal("§3Stasis Rod §7(Set)"));

            player.sendSystemMessage(
                    Component.literal("§aStasis point saved at your current location!"),
                    true
            );
            return InteractionResult.SUCCESS;
        } else {
            // Teleport back and break the rod
            double x = tag.getDoubleOr("stasis_x", 0.0);
            double y = tag.getDoubleOr("stasis_y", 0.0);
            double z = tag.getDoubleOr("stasis_z", 0.0);

            player.teleportTo(x, y, z);

            // Consume the rod after teleporting
            stack.shrink(1);

            player.sendSystemMessage(
                    Component.literal("§bTeleported to stasis point!"),
                    true
            );
            return InteractionResult.SUCCESS;
        }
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
