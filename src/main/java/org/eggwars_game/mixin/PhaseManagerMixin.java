package org.eggwars_game.mixin;

import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.PhaseManager;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsDragonAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PhaseManager.class)
public abstract class PhaseManagerMixin {

    @Shadow
    @Final
    private EnderDragonEntity dragon;

    @ModifyVariable(
            method = "setPhase",
            at = @At("HEAD"),
            argsOnly = true
    )
    private PhaseType<?> eggwars$forceHoldingPattern(PhaseType<?> type) {
        if (((EggwarsDragonAccess) dragon).eggwars$isEggwarsDragon()) {
            return PhaseType.HOLDING_PATTERN;
        }

        return type;
    }

}