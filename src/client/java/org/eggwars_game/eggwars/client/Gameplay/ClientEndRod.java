package org.eggwars_game.eggwars.client.Gameplay;

import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public record ClientEndRod(
        BlockPos position,
        UUID teamId,
        UUID rodId
) {}