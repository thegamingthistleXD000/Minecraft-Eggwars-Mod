package org.eggwars_game.mixin.EndCrystalMixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityTouchMixin {

    @Inject(
        method = "onPlayerCollision",
        at = @At("HEAD")
    )
    private void eggwars$onPlayerCollision(
            PlayerEntity player,
            CallbackInfo ci
    ) {
        Entity self = (Entity) (Object) this;

        if (!(self instanceof EndCrystalEntity endCrystal)) return;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return;

        EggwarsMatch match = Eggwars.getMatch(endCrystal);
        if (match == null) return;

        ControlCrystal controlCrystal;
        try {
            controlCrystal = match.getControlCrystal(endCrystal);
        } catch (IllegalArgumentException e) {
            return;
        }

        if (controlCrystal == null) return;

        EggwarsEntity eggwarsPlayer = match.getEggwarsEntity(serverPlayer);
        if (eggwarsPlayer == null) return;

        if (eggwarsPlayer.getTeam() == controlCrystal.getTeam()) return;

        controlCrystal.breakCrystal();
        Eggwars.removeFromMatch(controlCrystal);
        endCrystal.damage(
                serverPlayer.getDamageSources().playerAttack(serverPlayer),
                Float.MAX_VALUE
        );

}
}