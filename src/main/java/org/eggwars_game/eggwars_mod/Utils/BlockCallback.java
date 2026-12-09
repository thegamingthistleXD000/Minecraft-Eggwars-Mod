package org.eggwars_game.eggwars_mod.Utils;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import org.eggwars_game.GUI.ModifierMenu;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;

public class BlockCallback {

    public void register(){
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!player.isSneaking()) {
                return ActionResult.PASS;
            }

            if (world.isClient) {
                return ActionResult.SUCCESS;
            }

            if (!(player instanceof ServerPlayerEntity serverPlayer)) {
                return ActionResult.PASS;
            }

            BlockPos pos = hitResult.getBlockPos();

            EggwarsMatch match = Eggwars.getMatch(serverPlayer);

            if (match == null) {
                return ActionResult.PASS;
            }

            Modifier modifier = match.modManager.getModifierAt(pos);

            if (modifier == null) {
                return ActionResult.PASS;
            }

            ModifierMenu.open(serverPlayer, modifier);

            return ActionResult.SUCCESS;
        });
    }
}
