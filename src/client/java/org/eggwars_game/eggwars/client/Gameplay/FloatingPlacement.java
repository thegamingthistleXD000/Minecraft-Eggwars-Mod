package org.eggwars_game.eggwars.client.Gameplay;

import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FloatingPlacement {

    private static final double RANGE = 1.5;

    private static final Logger LOGGER =
            LoggerFactory.getLogger("Eggwars/Floating");


    public static BlockHitResult getPlacementTarget(
            MinecraftClient client,
            ItemStack stack
    ) {
        if (client.player == null || client.world == null ||
                !(stack.getItem() instanceof BlockItem)) {
            return null;
        }

        RegistryEntry<Enchantment> floating = client.world
                .getRegistryManager()
                .get(RegistryKeys.ENCHANTMENT)
                .getEntry(Identifier.of("eggwars", "floating"))
                .orElse(null);

        if (floating == null ||
                EnchantmentHelper.getLevel(floating, stack) <= 0) {
            return null;
        }

        Vec3d eyePos = client.player.getEyePos();
        Vec3d look = client.player.getRotationVec(1.0F);
        Vec3d end = eyePos.add(look.multiply(RANGE));

        BlockHitResult hit = client.world.raycast(
                new RaycastContext(
                        eyePos,
                        end,
                        RaycastContext.ShapeType.OUTLINE,
                        RaycastContext.FluidHandling.NONE,
                        client.player
                )
        );

        BlockPos targetPos;
        Direction face;

        if (hit.getType() == HitResult.Type.BLOCK) {
            face = hit.getSide();
            targetPos = hit.getBlockPos().offset(face);
        } else {
            targetPos = BlockPos.ofFloored(end);
            face = Direction.getFacing(-look.x, -look.y, -look.z);
        }

        if (!client.world.getBlockState(targetPos).isReplaceable()) {
            return null;
        }

        BlockPos clickedPos = targetPos.offset(face.getOpposite());

        return new BlockHitResult(
                Vec3d.ofCenter(clickedPos),
                face,
                clickedPos,
                false
        );
    }
}
