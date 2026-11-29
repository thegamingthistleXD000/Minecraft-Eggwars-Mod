
package org.eggwars_game.mixin.MinorFeaturesMixins;

import net.minecraft.block.AbstractBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import org.eggwars_game.eggwars_mod.modThings.FloatingPlacementContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public class AbstractFloatingBlockMixin {

    @Inject(method = "canPlaceAt", at = @At("HEAD"), cancellable = true)
    private void floating$allowPlacement(
            WorldView world,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (FloatingPlacementContext.isFloating()) {
            cir.setReturnValue(true);
        }
    }
}
