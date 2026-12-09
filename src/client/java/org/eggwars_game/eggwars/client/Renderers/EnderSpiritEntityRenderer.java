
package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars_mod.Utils.BeamTargetData;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.EnderSpiritEntity;


public class EnderSpiritEntityRenderer
        extends EntityRenderer<EnderSpiritEntity> {

    private static final Identifier BEAM_TEXTURE =
            Identifier.of(
                    "minecraft",
                    "textures/entity/guardian_beam.png"
            );

    private static final RenderLayer BEAM_LAYER =
            RenderLayer.getEntityTranslucent(BEAM_TEXTURE);

    public EnderSpiritEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(
            EnderSpiritEntity spirit,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {
        super.render(
                spirit,
                yaw,
                tickDelta,
                matrices,
                vertexConsumers,
                light
        );

        var beamTargets = spirit.getBeamData();

        if (beamTargets.isEmpty()) {
            return;
        }

        float animationTicks = spirit.age + tickDelta;

        float q = animationTicks * 0.05F * -1.5F;
        float k = animationTicks * 0.5F % 1.0F;

        float l = spirit.getStandingEyeHeight();

        // Guardian beam geometry.
        float x = MathHelper.cos(q + 2.3561945F) * 0.282F;
        float y = MathHelper.sin(q + 2.3561945F) * 0.282F;

        float z = MathHelper.cos(q + ((float) Math.PI / 4F)) * 0.282F;
        float aa = MathHelper.sin(q + ((float) Math.PI / 4F)) * 0.282F;

        float ab = MathHelper.cos(q + 3.926991F) * 0.282F;
        float ac = MathHelper.sin(q + 3.926991F) * 0.282F;

        float ad = MathHelper.cos(q + 5.4977875F) * 0.282F;
        float ae = MathHelper.sin(q + 5.4977875F) * 0.282F;

        float af = MathHelper.cos(q + (float) Math.PI) * 0.2F;
        float ag = MathHelper.sin(q + (float) Math.PI) * 0.2F;

        float ah = MathHelper.cos(q) * 0.2F;
        float ai = MathHelper.sin(q) * 0.2F;

        float aj = MathHelper.cos(q + ((float) Math.PI / 2F)) * 0.2F;
        float ak = MathHelper.sin(q + ((float) Math.PI / 2F)) * 0.2F;

        float al = MathHelper.cos(q + ((float) Math.PI * 1.5F)) * 0.2F;
        float am = MathHelper.sin(q + ((float) Math.PI * 1.5F)) * 0.2F;

        float aq = -1.0F + k;

        VertexConsumer consumer = vertexConsumers.getBuffer(BEAM_LAYER);

        // Resolve every target and render its independent beam.
        for (BeamTargetData targetData : beamTargets) {

            Entity entity = spirit.getWorld().getEntityById(
                    targetData.entityId()
            );

            if (!(entity instanceof LivingEntity target)
                    || !target.isAlive()) {
                continue;
            }

            // Individual charge progress.
            float progress = spirit.getBeamProgress(
                    target,
                    tickDelta,
                    spirit.getBeamWarmupTime()
            );

            // Smoothstep fade-in.
            progress = MathHelper.clamp(progress, 0.0F, 1.0F);

            if (progress <= 0.0F) {
                continue;
            }


            // Team colour, supplied by EnderSpiritEntity.
            int color = spirit.getBeamColor();

            int red = (color >> 16) & 255;
            int green = (color >> 8) & 255;
            int blue = color & 255;


            // Smooth fade-in
            int alpha = (int) (255.0F * progress);

            // Interpolated world-space positions.
            Vec3d targetPosition = target.getLerpedPos(tickDelta)
                    .add(0.0, target.getHeight() * 0.5, 0.0);

            Vec3d spiritPosition = spirit.getLerpedPos(tickDelta)
                    .add(0.0, l, 0.0);

            Vec3d direction = targetPosition.subtract(spiritPosition);

            float length = (float) (direction.length() + 1.0);

            direction = direction.normalize();

            float n = (float) Math.acos(
                    MathHelper.clamp(direction.y, -1.0, 1.0)
            );

            float o = (float) Math.atan2(direction.z, direction.x);

            matrices.push();

            // Move to the spirit's beam origin.
            matrices.translate(0.0F, l, 0.0F);

            matrices.multiply(
                    RotationAxis.POSITIVE_Y.rotationDegrees(
                            (((float) Math.PI / 2F) - o)
                                    * (180F / (float) Math.PI)
                    )
            );

            matrices.multiply(
                    RotationAxis.POSITIVE_X.rotationDegrees(
                            n * (180F / (float) Math.PI)
                    )
            );

            float ar = length * 2.5F + aq;

            MatrixStack.Entry entry = matrices.peek();

            // Guardian outer beam - first face.
            vertex(consumer, entry, af, length, ag,
                    red, green, blue, alpha, 0.4999F, ar);

            vertex(consumer, entry, af, 0.0F, ag,
                    red, green, blue, alpha, 0.4999F, aq);

            vertex(consumer, entry, ah, 0.0F, ai,
                    red, green, blue, alpha, 0.0F, aq);

            vertex(consumer, entry, ah, length, ai,
                    red, green, blue, alpha, 0.0F, ar);

            // Guardian outer beam - second face.
            vertex(consumer, entry, aj, length, ak,
                    red, green, blue, alpha, 0.4999F, ar);

            vertex(consumer, entry, aj, 0.0F, ak,
                    red, green, blue, alpha, 0.4999F, aq);

            vertex(consumer, entry, al, 0.0F, am,
                    red, green, blue, alpha, 0.0F, aq);

            vertex(consumer, entry, al, length, am,
                    red, green, blue, alpha, 0.0F, ar);

            // Guardian inner beam.
            vertex(consumer, entry, x, length, y,
                    red, green, blue, alpha, 0.5F, 1.0F);

            vertex(consumer, entry, z, length, aa,
                    red, green, blue, alpha, 1.0F, 1.0F);

            vertex(consumer, entry, ad, length, ae,
                    red, green, blue, alpha, 1.0F, 0.5F);

            vertex(consumer, entry, ab, length, ac,
                    red, green, blue, alpha, 0.5F, 0.5F);


            matrices.pop();
        }
    }

    private void vertex(
            VertexConsumer consumer,
            MatrixStack.Entry entry,
            float x, float y, float z,
            int red, int green, int blue, int alpha,
            float u, float v
    ) {
        consumer.vertex(entry.getPositionMatrix(), x, y, z)
                .color(red, green, blue, alpha)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(entry, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public Identifier getTexture(EnderSpiritEntity entity) {
        return BEAM_TEXTURE;
    }


    @Override
    public boolean shouldRender(
            EnderSpiritEntity spirit,
            Frustum frustum,
            double x,
            double y,
            double z
    ) {
        if (super.shouldRender(spirit, frustum, x, y, z)) {
            return true;
        }

        for (BeamTargetData data : spirit.getBeamData()) {
            Entity entity = spirit.getWorld().getEntityById(data.entityId());

            if (entity instanceof LivingEntity target && target.isAlive()) {
                Box box = spirit.getBoundingBox()
                        .stretch(target.getPos().subtract(spirit.getPos()))
                        .expand(1.0);

                if (frustum.isVisible(box)) {
                    return true;
                }
            }
        }

        return false;
    }
}
