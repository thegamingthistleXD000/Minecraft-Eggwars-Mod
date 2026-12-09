
package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.CrystalConnectEntity;

import org.joml.Vector3f;


public class CrystalConnectRenderer
        extends EntityRenderer<CrystalConnectEntity> {

    private static final double RADIUS = 0.22;


    public CrystalConnectRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(
            CrystalConnectEntity connect,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {
        super.render(
                connect,
                yaw,
                tickDelta,
                matrices,
                vertexConsumers,
                light
        );

        if (!connect.shouldRender()) return;

        switch (connect.getMode()) {
            case Fast_Travel -> {
                VertexConsumer vertices =
                        vertexConsumers.getBuffer(RenderLayer.getLines());

                renderSpiral(vertices, matrices, connect);
            }

            case Control_Zone -> {
                VertexConsumer lines =
                        vertexConsumers.getBuffer(RenderLayer.getLines());

                renderControlZoneRay(lines, matrices, connect);

                VertexConsumer triangles = vertexConsumers.getBuffer(RenderLayer.getEntitySolid(getTeamTexture()));

                Vec3d from = getLocalFrom(connect);
                Vec3d to = getLocalTo(connect);

                renderArrow(
                        matrices,
                        triangles,
                        from,
                        to,
                        0.35f,
                        0.8f,
                        connect.getBeamColor()
                );
            }
        }
    }


    // --------------------------------------------------
    // Fast travel spiral
    // --------------------------------------------------

    private void renderSpiral(
            VertexConsumer vertices,
            MatrixStack matrices,
            CrystalConnectEntity connect
    ) {
        Vec3d start = getLocalFrom(connect);
        Vec3d end = getLocalTo(connect);

        Vec3d direction = end.subtract(start);
        double length = direction.length();

        if (length < 0.001) return;

        direction = direction.normalize();

        Vec3d reference = Math.abs(direction.y) < 0.9
                ? new Vec3d(0, 1, 0)
                : new Vec3d(1, 0, 0);

        Vec3d u = direction.crossProduct(reference).normalize();
        Vec3d v = direction.crossProduct(u).normalize();

        double phase = connect.age * 0.12;

        double frequency = 2 * Math.PI / 2.0; // One rotation per 2 blocks
        int segments = Math.max(1, (int) Math.ceil(length * 12));

        MatrixStack.Entry entry = matrices.peek();
        Vector3f normal = new Vector3f(0, 1, 0);

        int color = connect.getBeamColor();

        int red = (color >> 16) & 255;
        int green = (color >> 8) & 255;
        int blue = color & 255;

        Vec3d previous = null;

        for (int i = 0; i <= segments; i++) {

            double t = (double) i / segments;
            double distance = length * t;

            // Fixed spatial frequency, independent of total ray length
            double angle = distance * frequency + phase;

            Vec3d center = start.add(direction.multiply(distance));

            Vec3d offset = u.multiply(Math.cos(angle) * RADIUS)
                    .add(v.multiply(Math.sin(angle) * RADIUS));

            Vec3d point = center.add(offset);

            if (previous != null) {
                vertices.vertex(
                                entry.getPositionMatrix(),
                                (float) previous.x,
                                (float) previous.y,
                                (float) previous.z
                        ).color(red, green, blue, 255)
                        .normal(normal.x, normal.y, normal.z);

                vertices.vertex(
                                entry.getPositionMatrix(),
                                (float) point.x,
                                (float) point.y,
                                (float) point.z
                        ).color(red, green, blue, 255)
                        .normal(normal.x, normal.y, normal.z);
            }

            previous = point;
        }
    }


    // --------------------------------------------------
    // Control zone ray
    // --------------------------------------------------

    private void renderControlZoneRay(
            VertexConsumer vertices,
            MatrixStack matrices,
            CrystalConnectEntity connect
    ) {
        Vec3d start = getLocalFrom(connect);
        Vec3d end = getLocalTo(connect);

        Vec3d direction = end.subtract(start);

        if (direction.lengthSquared() < 0.000001) return;

        direction = direction.normalize();

        int color = connect.getBeamColor();

        int red = (color >> 16) & 255;
        int green = (color >> 8) & 255;
        int blue = color & 255;

        MatrixStack.Entry entry = matrices.peek();

        vertices.vertex(
                        entry.getPositionMatrix(),
                        (float) start.x,
                        (float) start.y,
                        (float) start.z
                ).color(red, green, blue, 255)
                .normal(
                        (float) direction.x,
                        (float) direction.y,
                        (float) direction.z
                );

        vertices.vertex(
                        entry.getPositionMatrix(),
                        (float) end.x,
                        (float) end.y,
                        (float) end.z
                ).color(red, green, blue, 255)
                .normal(
                        (float) direction.x,
                        (float) direction.y,
                        (float) direction.z
                );
    }

    private void renderArrow(
            MatrixStack matrices,
            VertexConsumer buffer,
            Vec3d from,
            Vec3d to,
            float radius,
            float length,
            int color
    ) {
        Vec3d direction = to.subtract(from).normalize();

        // Move the tip slightly backwards so it doesn't overlap the crystal.
        Vec3d tip = to.subtract(direction.multiply(0.8));

        Vec3d base = tip.subtract(direction.multiply(length));

        Vec3d reference = Math.abs(direction.y) < 0.9
                ? new Vec3d(0, 1, 0)
                : new Vec3d(1, 0, 0);

        Vec3d right = direction.crossProduct(reference).normalize();
        Vec3d up = direction.crossProduct(right).normalize();

        int segments = 12;

        for (int i = 0; i < segments; i++) {
            double a1 = 2 * Math.PI * i / segments;
            double a2 = 2 * Math.PI * (i + 1) / segments;

            Vec3d p1 = base.add(right.multiply(Math.cos(a1) * radius))
                    .add(up.multiply(Math.sin(a1) * radius));

            Vec3d p2 = base.add(right.multiply(Math.cos(a2) * radius))
                    .add(up.multiply(Math.sin(a2) * radius));

            drawTriangle(matrices, buffer, tip, p1, p2, color);
        }
    }

    private void drawTriangle(
            MatrixStack matrices,
            VertexConsumer buffer,
            Vec3d a, Vec3d b, Vec3d c,
            int color
    ) {
        MatrixStack.Entry entry = matrices.peek();

        float r = ((color >> 16) & 255) / 255f;
        float g = ((color >> 8) & 255) / 255f;
        float bl = (color & 255) / 255f;

        Vec3d normal = b.subtract(a).crossProduct(c.subtract(a)).normalize();

        drawArrowVertex(buffer, entry, a, 0.5f, 0f, r, g, bl, normal);
        drawArrowVertex(buffer, entry, b, 0f, 1f, r, g, bl, normal);
        drawArrowVertex(buffer, entry, c, 1f, 1f, r, g, bl, normal);
    }

    private void drawArrowVertex(
            VertexConsumer buffer,
            MatrixStack.Entry entry,
            Vec3d pos,
            float u, float v,
            float r, float g, float b,
            Vec3d normal
    ) {
        buffer.vertex(entry.getPositionMatrix(),
                        (float) pos.x, (float) pos.y, (float) pos.z)
                .color(r, g, b, 1f)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(0xF000F0)
                .normal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
    }


    private Identifier getTeamTexture() {
        return Identifier.ofVanilla("textures/misc/white.png");
    }

    // Endpoint positions relative to entity origin

    private Vec3d getLocalFrom(CrystalConnectEntity connect) {
        return connect.getFromPos()
                .toCenterPos()
                .subtract(connect.getPos());
    }

    private Vec3d getLocalTo(CrystalConnectEntity connect) {
        return connect.getToPos()
                .toCenterPos()
                .subtract(connect.getPos());
    }



    // --------------------------------------------------
    // Frustum culling
    // --------------------------------------------------

    @Override
    public boolean shouldRender(
            CrystalConnectEntity connect,
            Frustum frustum,
            double x,
            double y,
            double z
    ) {


        if (!connect.shouldRender()) {
            return false;
        }

        if (super.shouldRender(connect, frustum, x, y, z)) {
            return true;
        }



        Vec3d from = connect.getFromPos().toCenterPos();
        Vec3d to = connect.getToPos().toCenterPos();

        Box beamBox = new Box(from, to).expand(RADIUS + 1.0);

        return frustum.isVisible(beamBox);
    }


    @Override
    public Identifier getTexture(CrystalConnectEntity entity) {
        return Identifier.of("minecraft", "textures/misc/white.png");
    }
}
