package org.eggwars_game.eggwars.client.Gameplay;

import net.minecraft.util.Formatting;

import java.util.UUID;

public record ClientEggwarsTeam (

    ClientEggwarsMatch match,
    Formatting colour,
    String name,
    UUID id
            )
{

}
