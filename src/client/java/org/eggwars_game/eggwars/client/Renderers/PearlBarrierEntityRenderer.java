
package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.PearlBarrierEntity;



public class PearlBarrierEntityRenderer extends EntityRenderer<PearlBarrierEntity> {

    public PearlBarrierEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(PearlBarrierEntity entity) {
        return Identifier.ofVanilla("textures/misc/forcefield.png");
    }

    @Override
    public boolean shouldRender(
            PearlBarrierEntity entity,
            Frustum frustum,
            double x, double y, double z
    ) {
        if (!entity.shouldRender()) return false;

        float size = entity.getSize();
        BlockPos pos = entity.getCrystalPos();

        Box bounds = new Box(
                pos.getX() - size, pos.getY() - size, pos.getZ() - size,
                pos.getX() + 1 + size, pos.getY() + 1 + size, pos.getZ() + 1 + size
        );

        return frustum.isVisible(bounds);
    }

    @Override
    public void render(
            PearlBarrierEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider consumers,
            int light
    ) {
        super.render(entity, yaw, tickDelta, matrices, consumers, light);

        if (!entity.shouldRender()) return;

        matrices.push();

        CuboidBarrierRenderer.render(
                entity, matrices, consumers,
                entity.getWorld().getTime(), light
        );

        matrices.pop();
    }

    // ==================================================
    // Cuboid barrier
    // ==================================================

    public static class CuboidBarrierRenderer {

        private CuboidBarrierRenderer() {}

        public static void render(
                PearlBarrierEntity entity,
                MatrixStack matrices,
                VertexConsumerProvider consumers,
                long time,
                int light
        ) {
            PearlBarrierEdgeRenderer.render(entity, matrices, consumers, time);
            PearlBarrierWallRenderer.render(entity, matrices, consumers, time, light);
        }

        // Shared cuboid vertices, relative to entity position
        private static Vec3d[] getVertices(PearlBarrierEntity entity) {
            float size = entity.getSize();
            BlockPos pos = entity.getCrystalPos();
            Vec3d entityPos = entity.getPos();

            double minX = pos.getX() - size - entityPos.x;
            double minY = pos.getY() - size - entityPos.y;
            double minZ = pos.getZ() - size - entityPos.z;

            double maxX = pos.getX() + 1 + size - entityPos.x;
            double maxY = pos.getY() + 1 + size - entityPos.y;
            double maxZ = pos.getZ() + 1 + size - entityPos.z;

            return new Vec3d[] {
                    new Vec3d(minX, minY, minZ),
                    new Vec3d(maxX, minY, minZ),
                    new Vec3d(maxX, minY, maxZ),
                    new Vec3d(minX, minY, maxZ),
                    new Vec3d(minX, maxY, minZ),
                    new Vec3d(maxX, maxY, minZ),
                    new Vec3d(maxX, maxY, maxZ),
                    new Vec3d(minX, maxY, maxZ)
            };
        }

        // ==================================================
        // Edges
        // ==================================================

        public static class PearlBarrierEdgeRenderer {

            private static final int[][] EDGES = {
                    {0, 1}, {1, 2}, {2, 3}, {3, 0},
                    {4, 5}, {5, 6}, {6, 7}, {7, 4},
                    {0, 4}, {1, 5}, {2, 6}, {3, 7}
            };

            private PearlBarrierEdgeRenderer() {}

            private static void render(
                    PearlBarrierEntity barrier,
                    MatrixStack matrices,
                    VertexConsumerProvider consumers,
                    long time
            ) {
                VertexConsumer vertices =
                        consumers.getBuffer(RenderLayer.getLines());

                Vec3d[] p = getVertices(barrier);
                MatrixStack.Entry entry = matrices.peek();

                int color = barrier.getBarrierColour();
                float red = ((color >> 16) & 255) / 255f;
                float green = ((color >> 8) & 255) / 255f;
                float blue = (color & 255) / 255f;

                float pulse = 0.65f + 0.35f *
                        (float) Math.sin(time * 0.08);

                for (int[] edge : EDGES) {
                    Vec3d a = p[edge[0]];
                    Vec3d b = p[edge[1]];

                    vertices.vertex(entry.getPositionMatrix(),
                                    (float) a.x, (float) a.y, (float) a.z)
                            .color(red, green, blue, pulse)
                            .normal(entry, 0, 1, 0);

                    vertices.vertex(entry.getPositionMatrix(),
                                    (float) b.x, (float) b.y, (float) b.z)
                            .color(red, green, blue, pulse)
                            .normal(entry, 0, 1, 0);
                }
            }
        }

        // ==================================================
        // Walls
        // ==================================================

        public static class PearlBarrierWallRenderer {

            private static final Identifier FORCEFIELD =
                    Identifier.ofVanilla("textures/misc/forcefield.png");

            private PearlBarrierWallRenderer() {}

            private static void render(
                    PearlBarrierEntity barrier,
                    MatrixStack matrices,
                    VertexConsumerProvider consumers,
                    long time,
                    int light
            ) {
                VertexConsumer buffer = consumers.getBuffer(
                        RenderLayer.getEntityTranslucent(FORCEFIELD)
                );

                Vec3d[] p = getVertices(barrier);

                int color = barrier.getBarrierColour();
                float red = ((color >> 16) & 255) / 255f;
                float green = ((color >> 8) & 255) / 255f;
                float blue = (color & 255) / 255f;

                float animation = (float) (time % 3000L) / 3000f;
                float width = barrier.getSize() * 2 + 1;
                float height = width;

                float u = animation;
                float v = animation;

                quad(buffer, matrices, light, red, green, blue,
                        p[1], p[2], p[6], p[5], u, v, width, height);

                quad(buffer, matrices, light, red, green, blue,
                        p[3], p[0], p[4], p[7], u, v, width, height);

                quad(buffer, matrices, light, red, green, blue,
                        p[2], p[3], p[7], p[6], u, v, width, height);

                quad(buffer, matrices, light, red, green, blue,
                        p[0], p[1], p[5], p[4], u, v, width, height);
            }

            private static void quad(
                    VertexConsumer buffer,
                    MatrixStack matrices,
                    int light,
                    float red, float green, float blue,
                    Vec3d a, Vec3d b, Vec3d c, Vec3d d,
                    float u, float v,
                    float width, float height
            ) {
                MatrixStack.Entry entry = matrices.peek();

                Vec3d normal = b.subtract(a)
                        .crossProduct(c.subtract(a))
                        .normalize();

                vertex(buffer, entry, a, u, v + height,
                        red, green, blue, light, normal);

                vertex(buffer, entry, b, u + width, v + height,
                        red, green, blue, light, normal);

                vertex(buffer, entry, c, u + width, v,
                        red, green, blue, light, normal);

                vertex(buffer, entry, d, u, v,
                        red, green, blue, light, normal);
            }

            private static void vertex(
                    VertexConsumer buffer,
                    MatrixStack.Entry entry,
                    Vec3d pos,
                    float u, float v,
                    float red, float green, float blue,
                    int light,
                    Vec3d normal
            ) {
                buffer.vertex(entry.getPositionMatrix(),
                                (float) pos.x, (float) pos.y, (float) pos.z)
                        .color(red, green, blue, 0.35f)
                        .texture(u, v)
                        .overlay(OverlayTexture.DEFAULT_UV)
                        .light(light)
                        .normal(entry,
                                (float) normal.x,
                                (float) normal.y,
                                (float) normal.z);
            }
        }
    }
}


