package org.eggwars_game.eggwars.client.Renderers;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsMatch;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsTeam;
import org.eggwars_game.eggwars.client.Gameplay.ClientEndRod;
import org.eggwars_game.eggwars.client.EggwarsClient;
import org.eggwars_game.eggwars_mod.modThings.Blocks.ModBlocks;

public class ForceFieldRenderer {
    private ForceFieldRenderer() {
        /* This utility class should not be instantiated */
    }


    public static void register() {
        ColorProviderRegistry.BLOCK.register(
                (state, world, pos, tintIndex) -> {

                    if (world == null || pos == null || tintIndex != 0)
                        return 0xFFFFFF;

                    ClientEggwarsMatch match = EggwarsClient.getMatch();
                    if (match == null) return 0xFFFFFF;

                    ClientEndRod rod = match.getEndRods().stream()
                            .filter(r -> r.position().equals(pos))
                            .findFirst()
                            .orElse(null);

                    if (rod == null) return 0xFFFFFF;

                    ClientEggwarsTeam team = match.getTeam(rod.teamId());

                    if (team == null || team.colour().getColorValue() == null) {
                        return 0xFFFFFF;
                    }

                    return team.colour().getColorValue();
                },
                ModBlocks.FORCE_FIELD_BLOCK

        );
    }
}