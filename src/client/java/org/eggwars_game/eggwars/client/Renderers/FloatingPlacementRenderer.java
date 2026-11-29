package org.eggwars_game.eggwars.client.Renderers;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars.client.Gameplay.FloatingPlacement;

public class FloatingPlacementRenderer {

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.world == null) {
                return;
            }

            BlockHitResult hit = null;

            for (Hand hand : Hand.values()) {
                hit = FloatingPlacement.getPlacementTarget(
                        client,
                        client.player.getStackInHand(hand)
                );

                if (hit != null) {
                    break;
                }
            }

            if (hit == null) {
                return;
            }

            BlockPos pos = hit.getBlockPos();

            Box box = new Box(pos).expand(0.002);

            Vec3d cameraPos = context.camera().getPos();

            MatrixStack matrices = context.matrixStack();
            matrices.push();

            matrices.translate(
                    -cameraPos.x,
                    -cameraPos.y,
                    -cameraPos.z
            );

            VertexConsumer vertices = context.consumers()
                    .getBuffer(RenderLayer.getLines());

            net.minecraft.client.render.WorldRenderer.drawBox(
                    matrices,
                    vertices,
                    box,
                    0.0F,
                    0.8F,
                    1.0F,
                    1.0F
            );

            matrices.pop();
        });
    }
}
