package org.eggwars_game.eggwars.client.Renderers;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars.client.EggwarsClient;
import org.eggwars_game.eggwars.client.Gameplay.ClientChorusWarp;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsMatch;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsPlayer;

import java.util.OptionalDouble;
import java.util.UUID;

public class ChorusWarpRenderer {

    private ChorusWarpRenderer() {}

    private static final BufferAllocator WARP_ALLOCATOR =
            new BufferAllocator(2048);

    private static final VertexConsumerProvider.Immediate WARP_CONSUMERS =
            VertexConsumerProvider.immediate(WARP_ALLOCATOR);

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(
                ChorusWarpRenderer::render
        );
    }

    private static void render(WorldRenderContext context) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) return;

        ClientEggwarsPlayer player = EggwarsClient.getPlayer();
        if (player == null) return;

        ClientEggwarsMatch match = EggwarsClient.getMatch();
        if (match == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        Vec3d cameraPos = context.camera().getPos();

        matrices.push();
        matrices.translate(
                -cameraPos.x,
                -cameraPos.y,
                -cameraPos.z
        );

        // PASS 1: Filled faces
        VertexConsumer fill =
                WARP_CONSUMERS.getBuffer(RenderLayers.FILL);

        for (UUID warpId : player.getHighlightedChorusWarps()) {

            ClientChorusWarp warp = match.getChorusWarps()
                    .stream()
                    .filter(w -> w.warpId().equals(warpId))
                    .findFirst()
                    .orElse(null);

            if (warp == null) continue;

            drawFilledBox(
                    matrices,
                    fill,
                    new Box(warp.pos()),
                    0.2f, 0.8f, 1.0f, 0.20f
            );
        }

        WARP_CONSUMERS.draw();

        // PASS 2: Outlines
        VertexConsumer lines =
                WARP_CONSUMERS.getBuffer(RenderLayers.OUTLINE);

        for (UUID warpId : player.getHighlightedChorusWarps()) {

            ClientChorusWarp warp = match.getChorusWarps()
                    .stream()
                    .filter(w -> w.warpId().equals(warpId))
                    .findFirst()
                    .orElse(null);

            if (warp == null) continue;

            WorldRenderer.drawBox(
                    matrices,
                    lines,
                    new Box(warp.pos()),
                    0.2f, 0.8f, 1.0f, 1.0f
            );
        }

        WARP_CONSUMERS.draw();

        matrices.pop();
    }

    private static void drawFilledBox(
            MatrixStack matrices,
            VertexConsumer consumer,
            Box box,
            float red,
            float green,
            float blue,
            float alpha
    ) {
        MatrixStack.Entry entry = matrices.peek();

        // Bottom face
        quad(consumer, entry, box.minX, box.minY, box.minZ,
                box.maxX, box.minY, box.minZ,
                box.maxX, box.minY, box.maxZ,
                box.minX, box.minY, box.maxZ,
                red, green, blue, alpha);

        // Top face
        quad(consumer, entry, box.minX, box.maxY, box.minZ,
                box.minX, box.maxY, box.maxZ,
                box.maxX, box.maxY, box.maxZ,
                box.maxX, box.maxY, box.minZ,
                red, green, blue, alpha);

        // North face
        quad(consumer, entry, box.minX, box.minY, box.minZ,
                box.minX, box.maxY, box.minZ,
                box.maxX, box.maxY, box.minZ,
                box.maxX, box.minY, box.minZ,
                red, green, blue, alpha);

        // South face
        quad(consumer, entry, box.minX, box.minY, box.maxZ,
                box.maxX, box.minY, box.maxZ,
                box.maxX, box.maxY, box.maxZ,
                box.minX, box.maxY, box.maxZ,
                red, green, blue, alpha);

        // West face
        quad(consumer, entry, box.minX, box.minY, box.minZ,
                box.minX, box.minY, box.maxZ,
                box.minX, box.maxY, box.maxZ,
                box.minX, box.maxY, box.minZ,
                red, green, blue, alpha);

        // East face
        quad(consumer, entry, box.maxX, box.minY, box.minZ,
                box.maxX, box.maxY, box.minZ,
                box.maxX, box.maxY, box.maxZ,
                box.maxX, box.minY, box.maxZ,
                red, green, blue, alpha);
    }

    private static void quad(
            VertexConsumer consumer,
            MatrixStack.Entry entry,
            double x1, double y1, double z1,
            double x2, double y2, double z2,
            double x3, double y3, double z3,
            double x4, double y4, double z4,
            float red, float green, float blue, float alpha
    ) {
        vertex(consumer, entry, x1, y1, z1, red, green, blue, alpha);
        vertex(consumer, entry, x2, y2, z2, red, green, blue, alpha);
        vertex(consumer, entry, x3, y3, z3, red, green, blue, alpha);
        vertex(consumer, entry, x4, y4, z4, red, green, blue, alpha);
    }

    private static void vertex(
            VertexConsumer consumer,
            MatrixStack.Entry entry,
            double x, double y, double z,
            float red, float green, float blue, float alpha
    ) {
        consumer.vertex(entry.getPositionMatrix(), (float) x, (float) y, (float) z)
                .color(red, green, blue, alpha);
    }

    private static class RenderLayers {

        private static final RenderLayer.MultiPhaseParameters FILL_PHASES =
                RenderLayer.MultiPhaseParameters.builder()
                        .program(RenderPhase.COLOR_PROGRAM)
                        .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                        .depthTest(RenderPhase.ALWAYS_DEPTH_TEST)
                        .cull(RenderPhase.DISABLE_CULLING)
                        .lightmap(RenderPhase.DISABLE_LIGHTMAP)
                        .writeMaskState(RenderPhase.COLOR_MASK)
                        .build(false);

        private static final RenderLayer.MultiPhaseParameters LINE_PHASES =
                RenderLayer.MultiPhaseParameters.builder()
                        .program(RenderPhase.LINES_PROGRAM)
                        .transparency(RenderPhase.TRANSLUCENT_TRANSPARENCY)
                        .depthTest(RenderPhase.ALWAYS_DEPTH_TEST)
                        .cull(RenderPhase.DISABLE_CULLING)
                        .lightmap(RenderPhase.DISABLE_LIGHTMAP)
                        .lineWidth(new RenderPhase.LineWidth(OptionalDouble.of(2.0)))
                        .build(false);

        private static final RenderLayer FILL =
                RenderLayer.of(
                        "chorus_warp_fill",
                        VertexFormats.POSITION_COLOR,
                        VertexFormat.DrawMode.QUADS,
                        256,
                        false,
                        true,
                        FILL_PHASES
                );

        private static final RenderLayer OUTLINE =
                RenderLayer.of(
                        "chorus_warp_outline",
                        VertexFormats.LINES,
                        VertexFormat.DrawMode.LINES,
                        256,
                        false,
                        true,
                        LINE_PHASES
                );
    }}