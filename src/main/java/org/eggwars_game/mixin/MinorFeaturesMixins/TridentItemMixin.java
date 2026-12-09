package org.eggwars_game.mixin.MinorFeaturesMixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.Utils.NBTUtils;
import org.eggwars_game.eggwars_mod.simple_item_changes.TemporaryRiptide;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {

    @Unique
    private static boolean eggwars$canUseTemporaryRiptide(
            LivingEntity entity
    ) {
        if (!(entity instanceof ServerPlayerEntity player))
            return false;

        if (Eggwars.getMatch(player) == null
                && !NBTUtils.has(player, "eggwars_god"))
            return false;

        return TemporaryRiptide.isActive(player);
    }

    // Allow charging outside water.
    @ModifyExpressionValue(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isTouchingWaterOrRain()Z"
            )
    )
    private boolean eggwars$allowRiptideCharge(
            boolean original,
            World world,
            PlayerEntity user,
            Hand hand
    ) {
        return original || eggwars$canUseTemporaryRiptide(user);
    }

    // Allow releasing outside water.
    @ModifyExpressionValue(
            method = "onStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isTouchingWaterOrRain()Z"
            )
    )
    private boolean eggwars$allowRiptideRelease(
            boolean original,
            ItemStack stack,
            World world,
            LivingEntity user,
            int remainingUseTicks
    ) {
        return original || eggwars$canUseTemporaryRiptide(user);
    }

    // Preserve your custom Riptide strength.
    @ModifyExpressionValue(
            method = "onStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/enchantment/EnchantmentHelper;getTridentSpinAttackStrength(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/LivingEntity;)F"
            )
    )
    private float eggwars$modifyRiptideStrength(float original) {
        return original > 0.0F ? 5.0F : original;
    }

    @Inject(
            method = "onStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;useRiptide(IFLnet/minecraft/item/ItemStack;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void eggwars$syncRiptideLaunch(
            ItemStack stack,
            World world,
            LivingEntity user,
            int remainingUseTicks,
            CallbackInfo ci
    ) {
        if (!(user instanceof ServerPlayerEntity player))
            return;

        if (!TemporaryRiptide.isActive(player))
            return;

        if (player.isTouchingWaterOrRain())
            return;

        player.velocityModified = true;

        player.networkHandler.sendPacket(
                new EntityVelocityUpdateS2CPacket(player)
        );
    }
}