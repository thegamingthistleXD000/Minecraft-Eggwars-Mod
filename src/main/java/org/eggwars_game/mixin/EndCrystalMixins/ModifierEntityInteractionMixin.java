package org.eggwars_game.mixin.EndCrystalMixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

import org.eggwars_game.GUI.ControlCrystalMenu;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.modThings.Items.ModifierItems.ModifierItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class ModifierEntityInteractionMixin {

    @Inject(
            method = "interact",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eggwars$handleInteraction(
            PlayerEntity player,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        Entity entity = (Entity) (Object) this;

        if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
        if (hand != Hand.MAIN_HAND) return;

        // Control Crystal menu
        if (entity instanceof EndCrystalEntity endCrystal
                && serverPlayer.isSneaking()) {

            EggwarsMatch match = Eggwars.getMatch(endCrystal);
            if (match == null) return;

            ControlCrystal crystal;

            try {
                crystal = match.getControlCrystal(endCrystal);
            } catch (IllegalArgumentException exception) {
                return;
            }

            if (crystal == null) return;

            ControlCrystalMenu.open(serverPlayer, crystal);
            cir.setReturnValue(ActionResult.SUCCESS);
            return;
        }

        // Modifier item interaction
        ItemStack stack = serverPlayer.getStackInHand(hand);

        if (!(stack.getItem() instanceof ModifierItem modifierItem)) return;

        EggwarsMatch match = Eggwars.getMatch(serverPlayer);
        if (match == null) return;

        EggwarsPlayer eggwarsPlayer = match.getEggwarsPlayer(serverPlayer);
        if (eggwarsPlayer == null) return;

        ActionResult result = modifierItem.useOnEntity(
                stack,
                eggwarsPlayer,
                entity,
                hand
        );

        if (result != ActionResult.PASS) {
            cir.setReturnValue(result);
        }
    }
}