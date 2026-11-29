package org.eggwars_game.eggwars.client.Gameplay;

import java.util.UUID;

public record ClientPearlBarrier(
        UUID id,
        UUID crystalId,
        UUID teamId,

        float size
) {}
