package org.eggwars_game.eggwars.client.Gameplay;

import java.util.UUID;

public record RevealedEntity(
        UUID entityUuid,
        double x,
        double y,
        double z,
        int color
) {}