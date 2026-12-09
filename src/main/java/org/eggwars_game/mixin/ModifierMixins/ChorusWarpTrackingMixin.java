package org.eggwars_game.mixin.ModifierMixins;

import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.ChorusWarpEntity;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ChorusWarp.ChorusWarp;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

@Mixin(targets = "net.minecraft.server.world.ServerChunkLoadingManager$EntityTracker")
public abstract class ChorusWarpTrackingMixin {

    @Shadow @Final private Entity entity;

    @Shadow
    public abstract void stopTracking(ServerPlayerEntity player);

    @Inject(
            method = "updateTrackedStatus(Lnet/minecraft/server/network/ServerPlayerEntity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void filterChorusWarpTracking(
            ServerPlayerEntity player,
            CallbackInfo ci
    ) {
        if (!(entity instanceof ChorusWarpEntity warpEntity)) return;

        if (!(warpEntity.getModifier() instanceof ChorusWarp warp)) return;

        if (!Objects.equals(Eggwars.getEggwarsPlayer(player).getTeam(), warp.getTeam())) {
            stopTracking(player);
            ci.cancel();
        }
    }
}