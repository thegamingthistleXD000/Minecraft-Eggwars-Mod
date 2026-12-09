package org.eggwars_game.eggwars_mod.MainGameplay;

import net.minecraft.util.math.random.Random;

public interface EntityAccess {
    void eggwars$addAirTravelEffects();







    void eggwars$lerpPosAndRotation(
            int increments,
            double x, double y, double z,
            double yaw, double pitch
    );

    Random eggwars$getRandom();


}