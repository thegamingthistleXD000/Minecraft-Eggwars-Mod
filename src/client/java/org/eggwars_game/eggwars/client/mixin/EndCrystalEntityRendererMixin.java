package org.eggwars_game.eggwars.client.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.Identifier;
import org.eggwars_game.eggwars.client.Renderers.ControlCrystalBeamRenderer;
import org.eggwars_game.eggwars_mod.Utils.TeamCrystal;
import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntityRenderer.class)
public abstract class EndCrystalEntityRendererMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void eggwars$renderTeamBeam(
            EndCrystalEntity crystal,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider consumers,
            int light,
            CallbackInfo ci
    ) {
        TeamCrystal teamCrystal = (TeamCrystal) crystal;


        if (teamCrystal.eggwars$getTeamId().isEmpty()) return;

        ControlCrystalBeamRenderer.render(
                matrices,
                consumers,
                light,
                crystal.getWorld().getTime(),
                teamCrystal.eggwars$getBeamColor(),
                crystal.getWorld().getTopY()
        );
    }
}