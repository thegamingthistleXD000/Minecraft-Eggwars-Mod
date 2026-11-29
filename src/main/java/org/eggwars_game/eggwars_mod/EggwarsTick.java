package org.eggwars_game.eggwars_mod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;

public class EggwarsTick {
    private EggwarsTick() {
        /* This utility class should not be instantiated */
    }


    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (EggwarsMatch match : Eggwars.getMatches().keySet()) {
                match.tick();
                
            }
        });
    }
}