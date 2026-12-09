package org.eggwars_game.eggwars_mod.MainGameplay;

public interface LivingEntityAccess {
    int eggwars$getBodyTrackingIncrements();
    void eggwars$setBodyTrackingIncrements(int value);

    int eggwars$getHurtTime();

    double eggwars$getServerX();
    double eggwars$getServerY();
    double eggwars$getServerZ();
    double eggwars$getServerYaw();
    double eggwars$getServerPitch();
}