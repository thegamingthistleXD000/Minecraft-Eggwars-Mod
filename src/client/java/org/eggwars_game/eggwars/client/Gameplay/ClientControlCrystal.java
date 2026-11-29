package org.eggwars_game.eggwars.client.Gameplay;

import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public record ClientControlCrystal(
        UUID id,
        BlockPos position,
        UUID teamId
) {}

