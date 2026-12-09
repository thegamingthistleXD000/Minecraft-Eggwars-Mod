package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.ForceFieldEntity;
import org.joml.Quaternionf;

public class ForceFieldEntityRenderer extends EntityRenderer<ForceFieldEntity> {

    private static final int SEGMENTS = 32;

    public ForceFieldEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        shadowRadius = 0;
    }

    @Override
    public void render(
            ForceFieldEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {
        float range = entity.getRange();
        float radius = entity.getRadius();

        if (range <= 0 || radius <= 0) return;

        matrices.push();

        // Apply entity rotation

        Vec3d facing = entity.getRotationVec(tickDelta);

        // Rotate the cylinder's local +Y axis to that direction
        matrices.multiply(new Quaternionf().rotationTo(
                0.0f, 1.0f, 0.0f,
                (float) facing.x,
                (float) facing.y,
                (float) facing.z
        ));

        ModifierShapeRenderer.renderCylinder(
                matrices,
                ModifierShapeRenderer.getVertices(vertexConsumers),
                radius,
                range,
                entity.getTeamColor()
        );

        matrices.pop();
    }

    private static void drawLine(
            VertexConsumer vertices,
            MatrixStack.Entry entry,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            int red, int green, int blue
    ) {
        vertices.vertex(entry, x1, y1, z1)
                .color(red, green, blue, 180)
                .normal(entry, 0, 1, 0);

        vertices.vertex(entry, x2, y2, z2)
                .color(red, green, blue, 180)
                .normal(entry, 0, 1, 0);
    }

    @Override
    public boolean shouldRender(
            ForceFieldEntity entity,
            Frustum frustum,
            double x,
            double y,
            double z
    ) {
        return frustum.isVisible(
                entity.getBoundingBox().expand(entity.getRange() + entity.getRadius())
        );
    }

    @Override
    public Identifier getTexture(ForceFieldEntity entity) {
        return Identifier.ofVanilla("textures/entity/experience_orb.png");
    }
}