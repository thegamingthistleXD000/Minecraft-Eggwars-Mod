package org.eggwars_game.eggwars.client.Gameplay;

import java.util.UUID;

public record ClientEnderSpirit(
        UUID id,
        UUID crystalId,
        int mode
) {}