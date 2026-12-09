package org.eggwars_game.mixin.accessormixins;

import net.minecraft.entity.LivingEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.LivingEntityAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements LivingEntityAccess {

    @Accessor("bodyTrackingIncrements")
    public abstract int eggwars$getBodyTrackingIncrements();

    @Accessor("bodyTrackingIncrements")
    public abstract void eggwars$setBodyTrackingIncrements(int value);

    @Accessor("hurtTime")
    public abstract int eggwars$getHurtTime();

    @Accessor("serverX")
    public abstract double eggwars$getServerX();

    @Accessor("serverY")
    public abstract double eggwars$getServerY();

    @Accessor("serverZ")
    public abstract double eggwars$getServerZ();

    @Accessor("serverYaw")
    public abstract double eggwars$getServerYaw();

    @Accessor("serverPitch")
    public abstract double eggwars$getServerPitch();
}