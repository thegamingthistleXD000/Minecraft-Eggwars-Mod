package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.ChorusWarpEntity;

public class ChorusWarpEntityRenderer
        extends EntityRenderer<ChorusWarpEntity> {

    public ChorusWarpEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ChorusWarpEntity entity) {
        return null;
    }

    @Override
    public void render(
            ChorusWarpEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {
        // Intentionally empty
    }
}