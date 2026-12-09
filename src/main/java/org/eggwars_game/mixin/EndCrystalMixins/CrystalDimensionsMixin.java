package org.eggwars_game.mixin.EndCrystalMixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class CrystalDimensionsMixin {

    @Inject(
            method = "calculateBoundingBox",
            at = @At("RETURN"),
            cancellable = true
    )
    private void eggwars$reduceEndCrystalHitbox(
            CallbackInfoReturnable<Box> cir
    ) {

        if (!((Object) this instanceof EndCrystalEntity crystal)) return;

        Vec3d crystalPos = crystal.getPos();
        Vec3d pos = crystalPos.add(0, 0.5, 0);
        cir.setReturnValue(
                new Box(
                        pos.x - 0.4, pos.y - 0.5, pos.z - 0.4,
                        pos.x + 0.4, pos.y + 0.8, pos.z + 0.4
                )
        );

    }
}