package org.eggwars_game.mixin.ModifierMixins;

import net.minecraft.block.AbstractBlock;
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
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ChorusWarp.ChorusWarp;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ForceField.ForceField;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;


import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.class)
public abstract class ModifierBlockInteractionMixin {

    @Inject(
            method = "onUse",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eggwars$openModifierMenu(
            BlockState state,
            World world,
            BlockPos pos,
            PlayerEntity player,
            BlockHitResult hit,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (world.isClient()) return;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
        if (!serverPlayer.isSneaking()) return;

        EggwarsMatch match = Eggwars.getMatch(pos);
        if (match == null) return;

        Modifier modifier = null;

        for (ChorusWarp warp : match.warpManager.getModifiers()) {
            if (pos.equals(match.warpManager.getPosition(warp))) {
                modifier = warp;
                break;
            }
        }

        if (modifier == null) {
            for (ForceField field : match.fieldManager.getModifiers()) {
                if (pos.equals(match.fieldManager.getPosition(field))) {
                    modifier = field;
                    break;
                }
            }
        }

        if (modifier == null) return;

        ModifierMenu.open(serverPlayer, modifier);
        cir.setReturnValue(ActionResult.SUCCESS);
    }
}