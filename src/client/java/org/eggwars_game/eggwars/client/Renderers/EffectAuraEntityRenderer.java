package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.EffectAuraEntity;

public class EffectAuraEntityRenderer extends EntityRenderer<EffectAuraEntity> {

    public EffectAuraEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        shadowRadius = 0;
    }

    @Override
    public void render(
            EffectAuraEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {
        float radius = entity.getRange();

        if (radius <= 0) return;

        matrices.push();

        ModifierShapeRenderer.renderSphere(
                matrices,
                ModifierShapeRenderer.getVertices(vertexConsumers),
                radius,
                entity.getTeamColor()
        );

        matrices.pop();
    }

    private static void drawLine(
            VertexConsumer vertices,
            MatrixStack.Entry entry,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            int red, int green, int blue, int alpha
    ) {
        vertices.vertex(entry, x1, y1, z1)
                .color(red, green, blue, alpha)
                .normal(entry, 0, 1, 0);

        vertices.vertex(entry, x2, y2, z2)
                .color(red, green, blue, alpha)
                .normal(entry, 0, 1, 0);
    }

    @Override
    public boolean shouldRender(
            EffectAuraEntity entity,
            Frustum frustum,
            double x,
            double y,
            double z
    ) {
        return frustum.isVisible(
                entity.getBoundingBox().expand(entity.getRange())
        );
    }

    @Override
    public Identifier getTexture(EffectAuraEntity entity) {
        return Identifier.ofVanilla("textures/entity/experience_orb.png");
    }
}