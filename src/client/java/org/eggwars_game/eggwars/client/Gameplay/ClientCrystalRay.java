package org.eggwars_game.eggwars.client.Gameplay;

import java.util.UUID;

public record ClientCrystalRay(
        UUID connectionId,
        UUID fromCrystalId,
        UUID toCrystalId
) {}