package org.eggwars_game.eggwars_mod.Commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsDragon;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class EggwarsDragonCommand {

    private EggwarsDragonCommand() {
        /* This utility class should not be instantiated */
    }

    public static void register(
            CommandDispatcher<ServerCommandSource> dispatcher
    ) {
        dispatcher.register(
                literal("eggwars")
                        .then(literal("dragon")

                                // CREATE
                                .then(literal("create")
                                        .then(argument("pos", BlockPosArgumentType.blockPos())
                                                .then(argument("length", IntegerArgumentType.integer(1))
                                                        .then(argument("breadth", IntegerArgumentType.integer(1))
                                                                .then(argument("height", IntegerArgumentType.integer(1))
                                                                        .executes(EggwarsDragonCommand::createDragon)
                                                                )
                                                        )
                                                )
                                        )
                                )

                                // FIGHT
                                .then(literal("fight")

                                        // START
                                        .then(literal("start")
                                                .then(argument("dragon", EntityArgumentType.entity())
                                                        .executes(EggwarsDragonCommand::startFight)
                                                )
                                        )

                                        // PAUSE
                                        .then(literal("pause")
                                                .executes(EggwarsDragonCommand::pauseFight)
                                        )

                                        // STOP
                                        .then(literal("stop")
                                                .executes(EggwarsDragonCommand::stopFight)
                                        )
                                )
                        )
        );
    }

    // --------------------------------------------------
    // CREATE
    // --------------------------------------------------

    private static int createDragon(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null)
            return 0;

        BlockPos origin = BlockPosArgumentType.getBlockPos(
                context, "pos"
        );

        int length = IntegerArgumentType.getInteger(
                context, "length"
        );

        int breadth = IntegerArgumentType.getInteger(
                context, "breadth"
        );

        int height = IntegerArgumentType.getInteger(
                context, "height"
        );

        EggwarsDragon dragon = match.addDragonEntity(
                source.getWorld(),
                origin,
                length,
                breadth,
                height
        );

        if (dragon == null) {
            source.sendError(
                    Text.literal("Failed to create EggWars dragon.")
            );
            return 0;
        }

        source.sendFeedback(
                () -> Text.literal("EggWars dragon created."),
                true
        );

        return 1;
    }

    // --------------------------------------------------
    // START FIGHT
    // --------------------------------------------------

    private static int startFight(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null)
            return 0;

        Entity entity = EntityArgumentType.getEntity(
                context, "dragon"
        );

        if (!(entity instanceof EnderDragonEntity dragon)) {
            source.sendError(
                    Text.literal("Selected entity is not an Ender Dragon.")
            );
            return 0;
        }

        EggwarsEntity eggwarsEntity = match.getEntities()
                .get(dragon.getUuid());

        if (!(eggwarsEntity instanceof EggwarsDragon eggwarsDragon)) {
            source.sendError(
                    Text.literal(
                            "This dragon is not registered as an EggWars dragon in your match."
                    )
            );
            return 0;
        }

        boolean success = match.startDragonFight(eggwarsDragon);

        if (!success) {
            source.sendError(
                    Text.literal("Failed to start EggWars dragon fight.")
            );
            return 0;
        }

        source.sendFeedback(
                () -> Text.literal("EggWars dragon fight started."),
                true
        );

        return 1;
    }

    // --------------------------------------------------
    // PAUSE FIGHT
    // --------------------------------------------------

    private static int pauseFight(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null)
            return 0;

        // TODO: Implement match.pauseDragonFight().

        source.sendError(
                Text.literal("Pausing dragon fights is not implemented yet.")
        );

        return 0;
    }

    // --------------------------------------------------
    // STOP FIGHT
    // --------------------------------------------------

    private static int stopFight(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {

        ServerCommandSource source = context.getSource();

        EggwarsMatch match = getMatch(source);

        if (match == null)
            return 0;

        boolean success = match.stopDragonFight();

        if (!success) {
            source.sendError(
                    Text.literal("Failed to stop EggWars dragon fight.")
            );
            return 0;
        }

        source.sendFeedback(
                () -> Text.literal("EggWars dragon fight stopped."),
                true
        );

        return 1;
    }

    // --------------------------------------------------
    // HELPERS
    // --------------------------------------------------

    private static EggwarsMatch getMatch(
            ServerCommandSource source
    ) throws CommandSyntaxException {

        ServerPlayerEntity player = source.getPlayerOrThrow();

        EggwarsMatch match = Eggwars.getMatch(player);

        if (match == null) {
            source.sendError(
                    Text.literal("You are not in a match.")
            );
        }

        return match;
    }
}