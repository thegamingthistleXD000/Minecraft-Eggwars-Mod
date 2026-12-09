package org.eggwars_game.mixin.accessormixins;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.random.Random;
import org.eggwars_game.eggwars_mod.MainGameplay.EntityAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityAccess {

    @Invoker("addAirTravelEffects")
    public abstract void eggwars$addAirTravelEffects();

    @Invoker("lerpPosAndRotation")
    public abstract void eggwars$lerpPosAndRotation(
            int increments,
            double x, double y, double z,
            double yaw, double pitch
    );

    @Accessor("random")
    public abstract Random eggwars$getRandom();


}