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
                        .requires(source -> source.hasPermission(2)) // op level 2
                        .then(Commands.literal("give")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .then(Commands.argument("type", StringArgumentType.word())
                                                .suggests(SHOT_SUGGESTIONS)
                                                .executes(ObsCanonCommand::give)
                                        )
                                )
                                // Convenience: /obs give <type>  (gives to self)
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .suggests(SHOT_SUGGESTIONS)
                                        .executes(ctx -> giveSelf(ctx))
                                )
                        )
                        .then(Commands.literal("list")
                                .executes(ctx -> {
                                    StringBuilder sb = new StringBuilder("Verfügbare Shots: ");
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
            ctx.getSource().sendFailure(Component.literal("Nur Spieler können diesen Befehl so benutzen."));
            return 0;
        }
        return giveToPlayers(ctx, java.util.List.of(player));
    }

    private static int give(CommandContext<CommandSourceStack> ctx) throws Exception {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
        return giveToPlayers(ctx, targets);
    }

    private static int giveToPlayers(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        String typeId = StringArgumentType.getString(ctx, "type");
        ShotType type = ShotType.fromId(typeId);

        if (type == null) {
            ctx.getSource().sendFailure(Component.literal("Unbekannter Typ: " + typeId + " — nutze /obs list"));
            return 0;
        }

        int count = 0;
        for (ServerPlayer player : targets) {
            ItemStack rod = type.createRod();
            if (player.getInventory().add(rod)) {
                player.displayClientMessage(Component.literal("Du hast einen " + type.getColoredName() + "§r erhalten!"), true);
                count++;
            } else {
                player.drop(rod, false);
                count++;
            }
        }

        final int given = count;
        ctx.getSource().sendSuccess(() -> Component.literal("Gegeben: " + given + "x " + type.getDisplayName()), true);
        return given;
    }
}
