package org.eggwars_game.eggwars_mod.Commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.ServerCommandSource;

public class Eggwars_Commands {
    private Eggwars_Commands() {
        /* This utility class should not be instantiated */
    }


    public static void register(
            CommandDispatcher<ServerCommandSource> dispatcher,
            CommandRegistryAccess registryAccess
    ) {
        EggwarsMatchCommands.register(dispatcher);
        EggwarsSpotCommands.register(dispatcher);
        GiveDataCommand.register(dispatcher, registryAccess);
        CheckItemDataCommand.register(dispatcher);
        CheckEntityDataCommand.register(dispatcher);
        GiveModifierCommand.register(dispatcher);
        EggwarsTeamCommands.register(dispatcher);
        EggwarsSetupCommand.register(dispatcher);
        EggwarsDragonCommand.register(dispatcher);

    }


}