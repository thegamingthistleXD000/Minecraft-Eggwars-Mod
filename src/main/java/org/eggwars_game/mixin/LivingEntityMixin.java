package org.eggwars_game.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(
            method = "isPushable()Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eggwars$disableMarkerPushable(
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity.getCommandTags().contains("eggwars:path_node_marker")) {
            cir.setReturnValue(false);
        }
    }
}