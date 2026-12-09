package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class ControlCrystalBeamRenderer {

    private static final Identifier BEAM_TEXTURE =
            Identifier.ofVanilla("textures/entity/beacon_beam.png");

    private ControlCrystalBeamRenderer() {}

    public static void render(
            MatrixStack matrices,
            VertexConsumerProvider consumers,
            int light,
            long worldTime,
            int beamColor,
            int height
    ) {
        matrices.push();
        matrices.translate(-0.5, 0, -0.5);

        BeaconBlockEntityRenderer.renderBeam(
                matrices,
                consumers,
                BEAM_TEXTURE,
                1.0F,
                1.0F,
                worldTime,
                0,
                height,
                beamColor,
                0.2F,
                0.25F
        );

        matrices.pop();
    }
}