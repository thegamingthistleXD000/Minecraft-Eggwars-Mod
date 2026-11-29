package org.eggwars_game.eggwars.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.eggwars_game.eggwars.client.Gameplay.FloatingPlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow
    public HitResult crosshairTarget;

    @ModifyExpressionValue(
            method = "doItemUse",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/MinecraftClient;crosshairTarget:Lnet/minecraft/util/hit/HitResult;"
            )
    )
    private HitResult floating$replaceTarget(HitResult original) {
        MinecraftClient client = (MinecraftClient) (Object) this;

        if (client.player == null) {
            return original;
        }

        for (Hand hand : Hand.values()) {
            BlockHitResult floatingHit = FloatingPlacement.getPlacementTarget(
                    client,
                    client.player.getStackInHand(hand)
            );

            if (floatingHit != null) {
                return floatingHit;
            }
        }

        return original;
    }
}