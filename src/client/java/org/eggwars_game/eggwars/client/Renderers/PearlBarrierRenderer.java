package org.eggwars_game.eggwars.client.Renderers;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars.client.*;
import org.eggwars_game.eggwars.client.Gameplay.ClientControlCrystal;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsMatch;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsTeam;
import org.eggwars_game.eggwars.client.Gameplay.ClientPearlBarrier;

import java.util.Objects;

public class PearlBarrierRenderer {

    private PearlBarrierRenderer() {
    }

    public static void register() {
        CuboidBarrierRenderer.register();
    }


    public static class CuboidBarrierRenderer {
        private CuboidBarrierRenderer() {
            /* This utility class should not be instantiated */
        }


        public static void register() {
            PearlBarrierEdgeRenderer.register();
            PearlBarrierWallRenderer.register();
        }

        public static class PearlBarrierEdgeRenderer {

            private PearlBarrierEdgeRenderer() {
            }

            public static void register() {
                WorldRenderEvents.AFTER_ENTITIES.register(context -> {

                    MinecraftClient client = MinecraftClient.getInstance();

                    if (client.world == null || client.player == null) return;
                    if (EggwarsClient.getMatch() == null) return;

                    MatrixStack matrices = context.matrixStack();
                    if (matrices == null || context.consumers() == null) return;

                    Vec3d camera = context.camera().getPos();

                    matrices.push();
                    matrices.translate(-camera.x, -camera.y, -camera.z);

                    VertexConsumer vertices =
                            Objects.requireNonNull(context.consumers()).getBuffer(RenderLayer.getLines());

                    long time = client.world.getTime();

                    for (ClientPearlBarrier barrier :
                            EggwarsClient.getMatch().getPearlBarriers()) {

                        renderEdges(vertices, matrices, barrier, time);
                    }

                    matrices.pop();
                });
            }

            private static void renderEdges(
                    VertexConsumer vertices,
                    MatrixStack matrices,
                    ClientPearlBarrier barrier,
                    long time
            ) {

                float size = barrier.size();
                ClientEggwarsMatch match = EggwarsClient.getMatch();
                ClientControlCrystal crystal = match.getControlCrystal(barrier.crystalId());

                double minX = crystal.position().getX() - size;
                double minY = crystal.position().getY() - size;
                double minZ = crystal.position().getZ() - size;

                double maxX = crystal.position().getX() + 1 + size;
                double maxY = crystal.position().getY() + 1 + size;
                double maxZ = crystal.position().getZ() + 1 + size;

                int color = barrierColor(barrier);

                float red = ((color >> 16) & 255) / 255f;
                float green = ((color >> 8) & 255) / 255f;
                float blue = (color & 255) / 255f;

                float pulse = 0.65f + 0.35f *
                        (float) Math.sin(time * 0.08);

                MatrixStack.Entry entry = matrices.peek();

                Vec3d[] p = {
                        new Vec3d(minX, minY, minZ),
                        new Vec3d(maxX, minY, minZ),
                        new Vec3d(maxX, minY, maxZ),
                        new Vec3d(minX, minY, maxZ),

                        new Vec3d(minX, maxY, minZ),
                        new Vec3d(maxX, maxY, minZ),
                        new Vec3d(maxX, maxY, maxZ),
                        new Vec3d(minX, maxY, maxZ)
                };

                int[][] edges = {
                        {0, 1}, {1, 2}, {2, 3}, {3, 0},
                        {4, 5}, {5, 6}, {6, 7}, {7, 4},
                        {0, 4}, {1, 5}, {2, 6}, {3, 7}
                };

                for (int[] edge : edges) {
                    Vec3d a = p[edge[0]];
                    Vec3d b = p[edge[1]];

                    vertices.vertex(
                                    entry.getPositionMatrix(),
                                    (float) a.x, (float) a.y, (float) a.z
                            ).color(red, green, blue, pulse)
                            .normal(0, 1, 0);

                    vertices.vertex(
                                    entry.getPositionMatrix(),
                                    (float) b.x, (float) b.y, (float) b.z
                            ).color(red, green, blue, pulse)
                            .normal(0, 1, 0);
                }
            }

            private static int barrierColor(ClientPearlBarrier barrier) {
                ClientEggwarsMatch match = EggwarsClient.getMatch();
                if (match == null) return 0xFFFFFF;

                ClientEggwarsTeam team = match.getTeam(barrier.teamId());

                if (team == null || team.colour().getColorValue() == null) {
                    return 0xFFFFFF;
                }

                return team.colour().getColorValue();
            }
        }

        public static class PearlBarrierWallRenderer {

            private static final Identifier FORCEFIELD =
                    Identifier.ofVanilla("textures/misc/forcefield.png");

            private PearlBarrierWallRenderer() {
            }

            public static void register() {
                WorldRenderEvents.AFTER_ENTITIES.register(context -> {

                    MinecraftClient client = MinecraftClient.getInstance();

                    if (client.world == null || client.player == null) return;
                    if (EggwarsClient.getMatch() == null) return;

                    Vec3d camera = context.camera().getPos();

                    long time = client.world.getTime();

                    for (ClientPearlBarrier barrier :
                            EggwarsClient.getMatch().getPearlBarriers()) {

                        renderFaces(barrier, camera, time);
                    }
                });
            }

            private static void renderFaces(
                    ClientPearlBarrier barrier,
                    Vec3d camera,
                    long time
            ) {
                float size = barrier.size();
                ClientEggwarsMatch match = EggwarsClient.getMatch();
                ClientControlCrystal crystal = match.getControlCrystal(barrier.crystalId());

                double minX = crystal.position().getX() - size;
                double minY = crystal.position().getY() - size;
                double minZ = crystal.position().getZ() - size;

                double maxX = crystal.position().getX() + 1 + size;
                double maxY = crystal.position().getY() + 1 + size;
                double maxZ = crystal.position().getZ() + 1 + size;

                double width = maxX - minX;
                double depth = maxZ - minZ;
                double height = maxY - minY;

                int color = barrierColor(barrier);

                float red = ((color >> 16) & 255) / 255f;
                float green = ((color >> 8) & 255) / 255f;
                float blue = (color & 255) / 255f;

                float animation = (float) (time % 3000L) / 3000f;

                double x1 = minX - camera.x;
                double x2 = maxX - camera.x;
                double y1 = minY - camera.y;
                double y2 = maxY - camera.y;
                double z1 = minZ - camera.z;
                double z2 = maxZ - camera.z;

                RenderSystem.enableBlend();
                RenderSystem.enableDepthTest();

                RenderSystem.blendFuncSeparate(
                        GlStateManager.SrcFactor.SRC_ALPHA,
                        GlStateManager.DstFactor.ONE,
                        GlStateManager.SrcFactor.ONE,
                        GlStateManager.DstFactor.ZERO
                );

                RenderSystem.setShaderTexture(0, FORCEFIELD);
                RenderSystem.depthMask(false);

                RenderSystem.setShaderColor(red, green, blue, 0.35f);
                RenderSystem.setShader(GameRenderer::getPositionTexProgram);

                RenderSystem.disableCull();

                BufferBuilder buffer = Tessellator.getInstance().begin(
                        VertexFormat.DrawMode.QUADS,
                        VertexFormats.POSITION_TEXTURE
                );

                float u = animation;
                float v = animation;

                // East wall
                quad(buffer,
                        x2, y1, z1,
                        x2, y1, z2,
                        x2, y2, z2,
                        x2, y2, z1,
                        u, v, (float) depth, (float) height
                );

                // West wall
                quad(buffer,
                        x1, y1, z2,
                        x1, y1, z1,
                        x1, y2, z1,
                        x1, y2, z2,
                        u, v, (float) depth, (float) height
                );

                // South wall
                quad(buffer,
                        x2, y1, z2,
                        x1, y1, z2,
                        x1, y2, z2,
                        x2, y2, z2,
                        u, v, (float) width, (float) height
                );

                // North wall
                quad(buffer,
                        x1, y1, z1,
                        x2, y1, z1,
                        x2, y2, z1,
                        x1, y2, z1,
                        u, v, (float) width, (float) height
                );

                BuiltBuffer builtBuffer = buffer.endNullable();

                if (builtBuffer != null) {
                    BufferRenderer.drawWithGlobalProgram(builtBuffer);
                }

                // Restore rendering state.
                RenderSystem.enableCull();
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                RenderSystem.depthMask(true);
            }

            private static void quad(
                    BufferBuilder buffer,
                    double x1, double y1, double z1,
                    double x2, double y2, double z2,
                    double x3, double y3, double z3,
                    double x4, double y4, double z4,
                    float u, float v,
                    float width, float height
            ) {
                buffer.vertex((float) x1, (float) y1, (float) z1)
                        .texture(u, v + height);

                buffer.vertex((float) x2, (float) y2, (float) z2)
                        .texture(u + width, v + height);

                buffer.vertex((float) x3, (float) y3, (float) z3)
                        .texture(u + width, v);

                buffer.vertex((float) x4, (float) y4, (float) z4)
                        .texture(u, v);
            }

            private static int barrierColor(ClientPearlBarrier barrier) {
                ClientEggwarsMatch match = EggwarsClient.getMatch();
                if (match == null) return 0xFFFFFF;

                ClientEggwarsTeam team = match.getTeams().stream()
                        .filter(t -> t.id().equals(barrier.teamId()))
                        .findFirst()
                        .orElse(null);

                if (team == null || team.colour().getColorValue() == null) {
                    return 0xFFFFFF;
                }

                return team.colour().getColorValue();
            }
        }
    }
}
