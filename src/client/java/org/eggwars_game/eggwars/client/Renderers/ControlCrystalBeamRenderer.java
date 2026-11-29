
package org.eggwars_game.eggwars.client.Renderers;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import org.eggwars_game.eggwars.client.EggwarsClient;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsMatch;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsTeam;
import org.eggwars_game.eggwars.client.Gameplay.ClientControlCrystal;

import java.util.UUID;

public class ControlCrystalBeamRenderer {

    private static final Identifier BEAM_TEXTURE =
            Identifier.ofVanilla("textures/entity/beacon_beam.png");

    private ControlCrystalBeamRenderer() {
    }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.world == null || client.player == null) return;

            ClientEggwarsMatch match = EggwarsClient.getMatch();
            if (match == null) return;

            MatrixStack matrices = context.matrixStack();
            VertexConsumerProvider consumers = context.consumers();

            if (matrices == null || consumers == null) return;

            Vec3d camera = context.camera().getPos();

            matrices.push();

            for (ClientControlCrystal crystal : EggwarsClient.getMatch().getControlCrystals()) {

                BlockPos pos = crystal.position();

                int color = getTeamColor(match, crystal.teamId());

                matrices.push();

                matrices.translate(
                        pos.getX()  - camera.x,
                        pos.getY() - camera.y,
                        pos.getZ() - camera.z
                );

                BeaconBlockEntityRenderer.renderBeam(
                        matrices,
                        consumers,
                        BEAM_TEXTURE,
                        1.0F,
                        1.0F,
                        client.world.getTime(),
                        0,
                        client.world.getTopY(),
                        color,
                        0.2F,
                        0.25F
                );

                matrices.pop();
            }

            matrices.pop();
        });
    }

    private static int getTeamColor(
            ClientEggwarsMatch match,
            UUID teamId
    ) {
        ClientEggwarsTeam team = match.getTeam(teamId);


        if (team == null || team.colour().getColorValue() == null) {
            return 0xFFFFFF;
        }

        return team.colour().getColorValue();
    }
}
