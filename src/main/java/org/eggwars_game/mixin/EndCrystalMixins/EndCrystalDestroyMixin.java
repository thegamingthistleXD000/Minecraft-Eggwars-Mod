package org.eggwars_game.mixin.EndCrystalMixins;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.EndCrystalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntity.class)
public class EndCrystalDestroyMixin {

    @Inject(method = "crystalDestroyed", at = @At("HEAD"), cancellable = true)
    private void eggwars$preventCrystalDamage(
            DamageSource source,
            CallbackInfo ci
    ) {
        EndCrystalEntity crystal = (EndCrystalEntity) (Object) this;
        
    }
}