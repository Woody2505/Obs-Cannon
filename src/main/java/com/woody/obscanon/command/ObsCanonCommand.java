package com.woody.obscanon.command;

import com.mojang.brigadier.CommandDispatcher;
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
                        .requires(source -> source.getEntity() instanceof ServerPlayer) // basic player check (adjust if needed for OP)
                        .then(Commands.literal("give")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .then(Commands.argument("type", StringArgumentType.word())
                                                .suggests(SHOT_SUGGESTIONS)
                                                .executes(ObsCanonCommand::give)
                                        )
                                )
                                // Convenience: /obs give <type> (gives to self)
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .suggests(SHOT_SUGGESTIONS)
                                        .executes(ObsCanonCommand::giveSelf)
                                )
                        )
                        .then(Commands.literal("list")
                                .executes(ctx -> {
                                    StringBuilder sb = new StringBuilder("Available shots: ");
                                    for (ShotType t : ShotType.values()) {
                                        sb.append(t.getId()).append(" ");
                                    }
                                    ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                                    return 1;
                                })
                        )
        );
    }

    private static int giveSelf(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            ctx.getSource().sendFailure(Component.literal("Only players can use this command this way."));
            return 0;
        }
        return giveToPlayers(ctx, java.util.List.of(player));
    }

    private static int give(CommandContext<CommandSourceStack> ctx) {
        try {
            Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
            return giveToPlayers(ctx, targets);
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.literal("Error resolving targets: " + e.getMessage()));
            return 0;
        }
    }

    private static int giveToPlayers(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        String typeId = StringArgumentType.getString(ctx, "type");
        ShotType type = ShotType.fromId(typeId);

        if (type == null) {
            ctx.getSource().sendFailure(Component.literal("Unknown type: " + typeId + " — use /obs list"));
            return 0;
        }

        int count = 0;
        for (ServerPlayer player : targets) {
            ItemStack rod = type.createRod();
            if (player.getInventory().add(rod)) {
                player.sendSystemMessage(Component.literal("You received a " + type.getColoredName() + "§r!"), true);
                count++;
            } else {
                player.drop(rod, false, Prediction.SERVER_ONLY);
                count++;
            }
        }

        final int given = count;
        ctx.getSource().sendSuccess(() -> Component.literal("Gave " + given + "x " + type.getDisplayName()), true);
        return given;
    }
}
