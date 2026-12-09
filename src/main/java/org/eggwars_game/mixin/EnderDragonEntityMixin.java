
package org.eggwars_game.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.eggwars_game.eggwars_mod.MainGameplay.*;
import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EnderDragonEntity.class)
public abstract class EnderDragonEntityMixin implements EggwarsDragonAccess {

    @Unique private boolean eggwars$isEggwarsDragon;
    @Unique private BlockPos eggwars$dragonOrigin;
    @Unique private float eggwars$pitchAcceleration;

    @Override public void eggwars$setDragonOrigin(BlockPos origin) {
        this.eggwars$dragonOrigin = origin;
    }

    @Invoker("destroyBlocks") public abstract boolean eggwars$destroyBlocks(Box box);
    @Invoker("movePart") public abstract void eggwars$movePart(EnderDragonPart part, double x, double y, double z);
    @Invoker("wrapYawChange") public abstract float eggwars$wrapYawChange(double yaw);
    @Invoker("getHeadVerticalMovement") public abstract float eggwars$getHeadVerticalMovement();
    @Invoker("damageLivingEntities") public abstract void eggwars$damageLivingEntities(List<Entity> entities);
    @Invoker("launchLivingEntities") public abstract void eggwars$launchLivingEntities(ServerWorld world, List<Entity> entities);
    @Invoker("tickWithEndCrystals") public abstract void eggwars$tickWithEndCrystals();

    @Accessor("tail1") public abstract EnderDragonPart eggwars$getTail1();
    @Accessor("tail2") public abstract EnderDragonPart eggwars$getTail2();
    @Accessor("tail3") public abstract EnderDragonPart eggwars$getTail3();
    @Accessor("ticksUntilNextGrowl") public abstract int eggwars$getTicksUntilNextGrowl();
    @Accessor("ticksUntilNextGrowl") public abstract void eggwars$setTicksUntilNextGrowl(int value);
    @Accessor("body") public abstract EnderDragonPart eggwars$getBody();
    @Accessor("rightWing") public abstract EnderDragonPart eggwars$getRightWing();
    @Accessor("leftWing") public abstract EnderDragonPart eggwars$getLeftWing();
    @Accessor("neck") public abstract EnderDragonPart eggwars$getNeck();

    @Override public float eggwars$getPitchAcceleration() {return eggwars$pitchAcceleration;}
    @Override public void eggwars$setPitchAcceleration(float value) {eggwars$pitchAcceleration = value;}


    @Unique
    private static final TrackedData<Boolean> EGGWARS$IS_EGGWARS_DRAGON = DataTrackerUtil.registerBoolean(EnderDragonEntity.class);

    @Inject(
            method = "initDataTracker",
            at = @At("TAIL")
    )
    private void eggwars$initDataTracker(
            DataTracker.Builder builder,
            CallbackInfo ci
    ) {
        builder.add(EGGWARS$IS_EGGWARS_DRAGON, false);
    }

    @Override
    public boolean eggwars$isEggwarsDragon() {
        return ((EnderDragonEntity) (Object) this)
                .getDataTracker()
                .get(EGGWARS$IS_EGGWARS_DRAGON);
    }

    @Override
    public void eggwars$setEggwarsDragon(boolean value) {
        ((EnderDragonEntity) (Object) this)
                .getDataTracker()
                .set(EGGWARS$IS_EGGWARS_DRAGON, value);
    }


    @Inject(
            method = "tickMovement",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eggwars$replaceTickMovement(CallbackInfo ci) {
        if (!eggwars$isEggwarsDragon()) {

            return;
        }

        if (((EnderDragonEntity) (Object) this).getWorld().isClient) {
            return;
        }

        ci.cancel();
    }

}
