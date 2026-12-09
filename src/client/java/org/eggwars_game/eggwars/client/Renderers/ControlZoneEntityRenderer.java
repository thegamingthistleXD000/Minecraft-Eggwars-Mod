package org.eggwars_game.eggwars.client.Renderers;

import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Frustum;
import org.eggwars_game.eggwars_mod.modThings.Entities.ControlZoneEntity;

import java.util.HashSet;
import java.util.Set;


public class ControlZoneEntityRenderer extends EntityRenderer<ControlZoneEntity> {

    public ControlZoneEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(
            ControlZoneEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {

        if (!entity.shouldRender()) return;

        Set<BlockPos> covered = new HashSet<>(entity.getCoveredBlocks());

        VertexConsumer buffer =
                vertexConsumers.getBuffer(RenderLayer.getLines());

        int color = entity.getTeamColor();

        float red = ((color >> 16) & 255) / 255f;
        float green = ((color >> 8) & 255) / 255f;
        float blue = (color & 255) / 255f;

        matrices.push();

        Vec3d entityPos = entity.getPos();

        for (BlockPos pos : covered) {
            double x = pos.getX() - entityPos.x;
            double y = pos.getY() - entityPos.y;
            double z = pos.getZ() - entityPos.z;

            // Draw only faces whose neighbouring block isn't covered.
            // UP
            if (!covered.contains(pos.up()))
                drawFace(matrices, buffer, new double[][]{
                        {x, y+1, z}, {x+1, y+1, z},
                        {x+1, y+1, z+1}, {x, y+1, z+1}
                }, red, green, blue);

// DOWN
            if (!covered.contains(pos.down()))
                drawFace(matrices, buffer, new double[][]{
                        {x, y, z}, {x+1, y, z},
                        {x+1, y, z+1}, {x, y, z+1}
                }, red, green, blue);

// NORTH
            if (!covered.contains(pos.north()))
                drawFace(matrices, buffer, new double[][]{
                        {x, y, z}, {x+1, y, z},
                        {x+1, y+1, z}, {x, y+1, z}
                }, red, green, blue);

// SOUTH
            if (!covered.contains(pos.south()))
                drawFace(matrices, buffer, new double[][]{
                        {x, y, z+1}, {x+1, y, z+1},
                        {x+1, y+1, z+1}, {x, y+1, z+1}
                }, red, green, blue);

// EAST
            if (!covered.contains(pos.east()))
                drawFace(matrices, buffer, new double[][]{
                        {x+1, y, z}, {x+1, y, z+1},
                        {x+1, y+1, z+1}, {x+1, y+1, z}
                }, red, green, blue);

// WEST
            if (!covered.contains(pos.west()))
                drawFace(matrices, buffer, new double[][]{
                        {x, y, z}, {x, y, z+1},
                        {x, y+1, z+1}, {x, y+1, z}
                }, red, green, blue);
        }

        matrices.pop();

        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(ControlZoneEntity entity) {
        return Identifier.of("minecraft", "textures/misc/white.png");
    }

    @Override
    public boolean shouldRender(
            ControlZoneEntity entity,
            Frustum frustum,
            double x,
            double y,
            double z
    ) {

        if (!entity.shouldRender()) {
            return false;
        }

        var blocks = entity.getCoveredBlocks();
        if (blocks.isEmpty()) {
            return false;
        }

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;

        for (BlockPos pos : blocks) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());

            maxX = Math.max(maxX, pos.getX() + 1);
            maxY = Math.max(maxY, pos.getY() + 1);
            maxZ = Math.max(maxZ, pos.getZ() + 1);
        }

        return frustum.isVisible(new Box(minX, minY, minZ, maxX, maxY, maxZ));
    }

    private void drawFace(
            MatrixStack matrices,
            VertexConsumer buffer,
            double[][] p,
            float r, float g, float b
    ) {
        drawLine(matrices, buffer, p[0], p[1], r, g, b);
        drawLine(matrices, buffer, p[1], p[2], r, g, b);
        drawLine(matrices, buffer, p[2], p[3], r, g, b);
        drawLine(matrices, buffer, p[3], p[0], r, g, b);
    }

    private void drawLine(
            MatrixStack matrices,
            VertexConsumer buffer,
            double[] a, double[] b,
            float r, float g, float blue
    ) {
        MatrixStack.Entry entry = matrices.peek();

        buffer.vertex(entry.getPositionMatrix(), (float) a[0], (float) a[1], (float) a[2])
                .color(r, g, blue, 1f)
                .normal(entry, 0, 1, 0);

        buffer.vertex(entry.getPositionMatrix(), (float) b[0], (float) b[1], (float) b[2])
                .color(r, g, blue, 1f)
                .normal(entry, 0, 1, 0);
    }


}