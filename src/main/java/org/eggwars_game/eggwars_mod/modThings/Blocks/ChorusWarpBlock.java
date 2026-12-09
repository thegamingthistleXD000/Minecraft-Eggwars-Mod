package org.eggwars_game.eggwars_mod.modThings.Blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.eggwars_game.GUI.ModifierMenu;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;

public class ChorusWarpBlock extends Block {
    public ChorusWarpBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(
            BlockState state,
            World world,
            BlockPos pos,
            PlayerEntity player,
            BlockHitResult hit
    ) {
        if (!player.isSneaking()) {
            return ActionResult.PASS;
        }

        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        if (!(player instanceof ServerPlayerEntity serverPlayer)) {
            return ActionResult.PASS;
        }

        EggwarsMatch match = Eggwars.getMatch(serverPlayer);

        if (match == null) {
            return ActionResult.PASS;
        }

        Modifier modifier = match.warpManager.getModifierAt(pos);

        if (modifier == null) {
            return ActionResult.PASS;
        }

        ModifierMenu.open(serverPlayer, modifier);

        return ActionResult.SUCCESS;
    }
}