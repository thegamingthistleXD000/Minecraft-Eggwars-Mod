package org.eggwars_game.eggwars.client.Gameplay;

import java.util.UUID;

public record ClientEnderSpiritBeam(
        UUID spiritId,
        UUID targetEntityId
) {}