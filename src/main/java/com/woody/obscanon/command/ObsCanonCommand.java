package com.woody.obscanon.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.woody.obscanon.ShotType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.Collection;

public class ObsCanonCommand {

    private static final SuggestionProvider<CommandSourceStack> SHOT_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(
                    Arrays.stream(ShotType.values()).map(ShotType::getId),
                    builder
            );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("obs")
                        .requires(source -> source.getEntity() instanceof ServerPlayer)
                        .then(Commands.literal("give")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .then(Commands.argument("type", StringArgumentType.word())
                                                .suggests(SHOT_SUGGESTIONS)
                                                .executes(ctx -> give(ctx, 1))
                                                .then(Commands.argument("tier", IntegerArgumentType.integer(1, 3))
                                                        .executes(ctx -> give(ctx, IntegerArgumentType.getInteger(ctx, "tier")))
                                                )
                                        )
                                )
                                // Convenience: /obs give <type> [tier] (gives to self)
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .suggests(SHOT_SUGGESTIONS)
                                        .executes(ctx -> giveSelf(ctx, 1))
                                        .then(Commands.argument("tier", IntegerArgumentType.integer(1, 3))
                                                .executes(ctx -> giveSelf(ctx, IntegerArgumentType.getInteger(ctx, "tier")))
                                        )
                                )
                        )
                        .then(Commands.literal("list")
                                .executes(ctx -> {
                                    StringBuilder sb = new StringBuilder("Available shots: ");
                                    for (ShotType t : ShotType.values()) {
                                        sb.append(t.getId()).append(" ");
                                    }
                                    sb.append("| Use /obs give <type> [1|2|3] (tier 2=3x, tier 3=9x)");
                                    ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                                    return 1;
                                })
                        )
        );
    }

    private static int giveSelf(CommandContext<CommandSourceStack> ctx, int tier) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            ctx.getSource().sendFailure(Component.literal("Only players can use this command this way."));
            return 0;
        }
        return giveToPlayers(ctx, java.util.List.of(player), tier);
    }

    private static int give(CommandContext<CommandSourceStack> ctx, int tier) {
        try {
            Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
            return giveToPlayers(ctx, targets, tier);
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.literal("Error resolving targets: " + e.getMessage()));
            return 0;
        }
    }

    private static int giveToPlayers(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, int tier) {
        String typeId = StringArgumentType.getString(ctx, "type");
        ShotType type = ShotType.fromId(typeId);

        if (type == null) {
            ctx.getSource().sendFailure(Component.literal("Unknown type: " + typeId + " — use /obs list"));
            return 0;
        }

        if (type == ShotType.STASIS) tier = 1; // stasis has no tiers

        int count = 0;
        for (ServerPlayer player : targets) {
            ItemStack rod = type.createRod(tier);
            if (player.getInventory().add(rod)) {
                String tierInfo = (type != ShotType.STASIS && tier > 1) ? " (Tier " + tier + ")" : "";
                player.sendSystemMessage(Component.literal("You received a " + type.getColoredName() + tierInfo + "§r!"), true);
                count++;
            } else {
                player.drop(rod, false, Prediction.SERVER_ONLY);
                count++;
            }
        }

        final int given = count;
        final int finalTier = tier;
        ctx.getSource().sendSuccess(() -> Component.literal("Gave " + given + "x " + type.getDisplayName() +
                (type != ShotType.STASIS && finalTier > 1 ? " (Tier " + finalTier + ")" : "")), true);
        return given;
    }
}
