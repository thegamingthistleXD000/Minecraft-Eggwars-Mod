package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

public class ModifierShapeRenderer {

    private static final int SPHERE_LATITUDE = 16;
    private static final int SPHERE_LONGITUDE = 32;
    private static final int CYLINDER_SEGMENTS = 32;

    private ModifierShapeRenderer() {}

    public static void renderSphere(
            MatrixStack matrices,
            VertexConsumer vertices,
            float radius,
            int color
    ) {
        MatrixStack.Entry entry = matrices.peek();

        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        int alpha = 60;

        for (int i = 0; i < SPHERE_LATITUDE; i++) {
            double lat1 = Math.PI * i / SPHERE_LATITUDE;
            double lat2 = Math.PI * (i + 1) / SPHERE_LATITUDE;

            for (int j = 0; j < SPHERE_LONGITUDE; j++) {
                double lon1 = 2 * Math.PI * j / SPHERE_LONGITUDE;
                double lon2 = 2 * Math.PI * (j + 1) / SPHERE_LONGITUDE;

                float[] p1 = spherePoint(radius, lat1, lon1);
                float[] p2 = spherePoint(radius, lat1, lon2);
                float[] p3 = spherePoint(radius, lat2, lon2);
                float[] p4 = spherePoint(radius, lat2, lon1);

                drawQuad(vertices, entry,
                        p1, p2, p3, p4,
                        red, green, blue, alpha);
            }
        }
    }

    private static float[] spherePoint(
            float radius,
            double latitude,
            double longitude
    ) {
        return new float[]{
                (float) (radius * Math.sin(latitude) * Math.cos(longitude)),
                (float) (radius * Math.cos(latitude)),
                (float) (radius * Math.sin(latitude) * Math.sin(longitude))
        };
    }

    public static void renderCylinder(
            MatrixStack matrices,
            VertexConsumer vertices,
            float radius,
            float height,
            int color
    ) {
        MatrixStack.Entry entry = matrices.peek();

        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        int alpha = 80;

        for (int i = 0; i < CYLINDER_SEGMENTS; i++) {
            double a1 = 2 * Math.PI * i / CYLINDER_SEGMENTS;
            double a2 = 2 * Math.PI * (i + 1) / CYLINDER_SEGMENTS;

            float x1 = (float) (radius * Math.cos(a1));
            float z1 = (float) (radius * Math.sin(a1));

            float x2 = (float) (radius * Math.cos(a2));
            float z2 = (float) (radius * Math.sin(a2));

            float[] bottom1 = {x1, 0, z1};
            float[] bottom2 = {x2, 0, z2};
            float[] top2 = {x2, height, z2};
            float[] top1 = {x1, height, z1};

            drawQuad(vertices, entry,
                    bottom1, bottom2, top2, top1,
                    red, green, blue, alpha);
        }
    }

    private static void drawQuad(
            VertexConsumer vertices,
            MatrixStack.Entry entry,
            float[] p1,
            float[] p2,
            float[] p3,
            float[] p4,
            int red,
            int green,
            int blue,
            int alpha
    ) {
        drawVertex(vertices, entry, p1, red, green, blue, alpha);
        drawVertex(vertices, entry, p2, red, green, blue, alpha);
        drawVertex(vertices, entry, p3, red, green, blue, alpha);
        drawVertex(vertices, entry, p4, red, green, blue, alpha);
    }

    private static void drawVertex(
            VertexConsumer vertices,
            MatrixStack.Entry entry,
            float[] pos,
            int red,
            int green,
            int blue,
            int alpha
    ) {
        vertices.vertex(entry, pos[0], pos[1], pos[2])
                .color(red, green, blue, alpha);
    }

    public static VertexConsumer getVertices(
            net.minecraft.client.render.VertexConsumerProvider provider
    ) {
        return provider.getBuffer(RenderLayer.getDebugQuads());
    }
}