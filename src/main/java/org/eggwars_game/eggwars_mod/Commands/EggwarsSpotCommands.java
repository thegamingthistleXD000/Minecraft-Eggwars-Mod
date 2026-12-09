package org.eggwars_game.eggwars_mod.Commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;

import org.eggwars_game.eggwars_mod.control_point_crystals.SpecialSpots.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class EggwarsSpotCommands {
    private EggwarsSpotCommands() {
        /* This utility class should not be instantiated */
    }


    public static void register(
            CommandDispatcher<ServerCommandSource> dispatcher
    ) {

        dispatcher.register(
                CommandManager.literal("eggwars")
                        .then(CommandManager.literal("spot")

                                // ADD
                                .then(CommandManager.literal("add")
                                        .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())

                                                .then(CommandManager.literal("control")
                                                        .then(CommandManager.argument("radius", FloatArgumentType.floatArg(0.1f))
                                                                .then(CommandManager.argument("height", FloatArgumentType.floatArg(0.1f))
                                                                        .executes(context -> addControlSpot(context, false, false))
                                                                        .then(CommandManager.argument("home", BoolArgumentType.bool())
                                                                                .then(CommandManager.argument("spawn", BoolArgumentType.bool())
                                                                                        .executes(context -> addControlSpot(context,
                                                                                                BoolArgumentType.getBool(context, "home"),
                                                                                                BoolArgumentType.getBool(context, "spawn")))
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )

                                                .then(CommandManager.literal("resource")
                                                        .then(CommandManager.argument("resources", StringArgumentType.greedyString())
                                                                .suggests((context, builder) -> {
                                                                    builder.suggest("iron");
                                                                    builder.suggest("gold");
                                                                    builder.suggest("diamond");
                                                                    builder.suggest("emerald");
                                                                    builder.suggest("iron,gold");
                                                                    builder.suggest("iron,gold,diamond");
                                                                    return builder.buildFuture();
                                                                })
                                                                .executes(EggwarsSpotCommands::addResourceSpot)
                                                        )
                                                )

                                                .then(CommandManager.literal("game")
                                                        .executes(context -> addSimpleSpot(context, SpecialSpot.Spots.Game))
                                                )

                                                .then(CommandManager.literal("illegal")
                                                        .executes(context -> addSimpleSpot(context, SpecialSpot.Spots.Illegal))
                                                )
                                        )
                                )

                                // REMOVE
                                .then(CommandManager.literal("remove")
                                        .then(CommandManager.argument(
                                                                "pos",
                                                                BlockPosArgumentType.blockPos()
                                                        )
                                                        .executes(EggwarsSpotCommands::removeAllAtPosition)
                                                        .then(CommandManager.argument(
                                                                                "type",
                                                                                StringArgumentType.word()
                                                                        )
                                                                        .suggests(EggwarsSpotCommands::suggestSpotTypes)
                                                                        .executes(EggwarsSpotCommands::removeByType)
                                                        )
                                        )
                                )

                                // LIST
                                .then(CommandManager.literal("list")
                                        .then(CommandManager.argument(
                                                                "pos",
                                                                BlockPosArgumentType.blockPos()
                                                        )
                                                        .executes(EggwarsSpotCommands::listAllAtPosition)
                                                        .then(CommandManager.argument(
                                                                                "type",
                                                                                StringArgumentType.word()
                                                                        )
                                                                        .suggests(EggwarsSpotCommands::suggestSpotTypes)
                                                                        .executes(EggwarsSpotCommands::listByType)
                                                        )
                                        )
                                )

                                // CLEAR ALL
                                .then(CommandManager.literal("clearAll")
                                        .executes(EggwarsSpotCommands::clearAll)
                                )
                        )
        );
    }


    // --------------------------------------------------
    // ADD
    // --------------------------------------------------

    private static int addSimpleSpot(
            CommandContext<ServerCommandSource> context,
            SpecialSpot.Spots type
    ) throws CommandSyntaxException {
        BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");
        return addSpot(context.getSource(), pos, new MiscSpot(type));
    }

    private static int addControlSpot(
            CommandContext<ServerCommandSource> context,
            boolean home,
            boolean spawn
    ) throws CommandSyntaxException {
        BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");
        float radius = FloatArgumentType.getFloat(context, "radius");
        float height = FloatArgumentType.getFloat(context, "height");

        return addSpot(context.getSource(), pos,
                new ControlSpot(radius, height, home, spawn));
    }

    private static int addResourceSpot(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");

        String input = StringArgumentType.getString(context, "resources");

        ArrayList<ResourceSpot.Resources> resources = new ArrayList<>();

        try {
            for (String resource : input.split(",")) {
                ResourceSpot.Resources parsed = ResourceSpot.Resources.valueOf(
                        resource.trim().substring(0, 1).toUpperCase()
                                + resource.trim().substring(1).toLowerCase()
                );

                if (!resources.contains(parsed)) {
                    resources.add(parsed);
                }
            }
        } catch (IllegalArgumentException | StringIndexOutOfBoundsException e) {
            context.getSource().sendError(
                    Text.literal("Invalid resource. Use iron, gold, diamond or emerald.")
            );
            return 0;
        }

        if (resources.isEmpty()) {
            context.getSource().sendError(
                    Text.literal("You must specify at least one resource.")
            );
            return 0;
        }

        ResourceSpot spot = new ResourceSpot(resources);

        return addSpot(context.getSource(), pos, spot);
    }


    private static int addSpot(
            ServerCommandSource source,
            BlockPos pos,
            SpecialSpot spot
    ) throws CommandSyntaxException {

        EggwarsMatch match = getMatch(source);

        if (match == null) {
            source.sendError(Text.literal("You are not in a match."));
            return 0;
        }

        match.addSpot(pos, spot);

        source.sendFeedback(
                () -> Text.literal(
                        "Added " + spot.getSpotType() + " spot at " + pos
                ),
                false
        );

        return 1;
    }


    // --------------------------------------------------
    // REMOVE
    // --------------------------------------------------

    private static int removeAllAtPosition(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null) {
            source.sendError(Text.literal("You are not in a match."));
            return 0;
        }

        BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");

        Set<SpecialSpot> spots = new HashSet<>(match.getSpots(pos));

        if (spots.isEmpty()) {
            source.sendFeedback(
                    () -> Text.literal("No spots at " + pos),
                    false
            );
            return 0;
        }

        for (SpecialSpot spot : spots) {
            match.removeSpot(pos, spot);
        }

        source.sendFeedback(
                () -> Text.literal("Removed " + spots.size() + " spots at " + pos),
                false
        );

        return spots.size();
    }


    private static int removeByType(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null) {
            source.sendError(Text.literal("You are not in a match."));
            return 0;
        }

        BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");

        SpecialSpot.Spots type = parseSpotType(
                StringArgumentType.getString(context, "type")
        );

        if (type == null) {
            source.sendError(Text.literal("Unknown spot type."));
            return 0;
        }

        Set<SpecialSpot> spots = new HashSet<>(match.getSpots(pos));

        int removed = 0;

        for (SpecialSpot spot : spots) {
            if (spot.getSpotType() == type) {
                match.removeSpot(pos, spot);
                removed++;
            }
        }

        int finalRemoved = removed;

        source.sendFeedback(
                () -> Text.literal(
                        "Removed " + finalRemoved + " " + type + " spots at " + pos
                ),
                false
        );

        return removed;
    }


    // --------------------------------------------------
    // LIST
    // --------------------------------------------------

    private static int listAllAtPosition(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null) {
            source.sendError(Text.literal("You are not in a match."));
            return 0;
        }

        BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");

        return listSpots(source, match, pos, null);
    }


    private static int listByType(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null) {
            source.sendError(Text.literal("You are not in a match."));
            return 0;
        }

        BlockPos pos = BlockPosArgumentType.getBlockPos(context, "pos");

        SpecialSpot.Spots type = parseSpotType(
                StringArgumentType.getString(context, "type")
        );

        if (type == null) {
            source.sendError(Text.literal("Unknown spot type."));
            return 0;
        }

        return listSpots(source, match, pos, type);
    }


    private static int listSpots(
            ServerCommandSource source,
            EggwarsMatch match,
            BlockPos pos,
            SpecialSpot.Spots type
    ) {

        Set<SpecialSpot> found = match.getSpots(pos).stream()
                .filter(spot -> type == null || spot.getSpotType() == type)
                .collect(Collectors.toSet());

        if (found.isEmpty()) {
            source.sendFeedback(
                    () -> Text.literal("No spots found at " + pos),
                    false
            );
            return 0;
        }

        source.sendFeedback(
                () -> Text.literal(
                        "Spots at " + pos + ": " +
                                found.stream()
                                        .map(spot -> spot.getSpotType().name())
                                        .collect(Collectors.joining(", "))
                ),
                false
        );

        return found.size();
    }


    // --------------------------------------------------
    // CLEAR ALL
    // --------------------------------------------------

    private static int clearAll(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null) {
            source.sendError(Text.literal("You are not in a match."));
            return 0;
        }

        match.clearAllSpots();

        source.sendFeedback(
                () -> Text.literal("Cleared all spots in this match."),
                false
        );

        return 1;
    }


    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private static SpecialSpot.Spots parseSpotType(String type) {

        return switch (type.toLowerCase()) {
            case "control" -> SpecialSpot.Spots.Control;
            case "resource" -> SpecialSpot.Spots.Resource;
            case "game" -> SpecialSpot.Spots.Game;
            case "illegal" -> SpecialSpot.Spots.Illegal;
            default -> null;
        };
    }


    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions>
    suggestSpotTypes(
            CommandContext<ServerCommandSource> context,
            com.mojang.brigadier.suggestion.SuggestionsBuilder builder
    ) {
        builder.suggest("control");
        builder.suggest("resource");
        builder.suggest("game");
        builder.suggest("illegal");

        return builder.buildFuture();
    }


    private static EggwarsMatch getMatch(
            ServerCommandSource source
    ) throws CommandSyntaxException {

        return Eggwars.getMatch(source.getPlayer());
    }
}
