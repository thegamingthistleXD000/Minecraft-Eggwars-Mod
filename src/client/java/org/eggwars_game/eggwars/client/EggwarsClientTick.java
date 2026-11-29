package org.eggwars_game.eggwars.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class EggwarsClientTick {

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());

    }

    public static void tick() {

    }
}