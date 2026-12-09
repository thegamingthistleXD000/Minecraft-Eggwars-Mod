package org.eggwars_game.eggwars_mod.MainGameplay;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.boss.dragon.EnderDragonFight;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.List;


public interface EggwarsDragonAccess {

    // EggWars dragon identification
    void eggwars$setEggwarsDragon(boolean value);
    boolean eggwars$isEggwarsDragon();

    // Dragon origin
    void eggwars$setDragonOrigin(BlockPos origin);

    // Fight
    void eggwars$setFight(EnderDragonFight fight);

    // Growl timer
    int eggwars$getTicksUntilNextGrowl();
    void eggwars$setTicksUntilNextGrowl(int value);

    // Dragon parts
    EnderDragonPart eggwars$getHead();
    EnderDragonPart eggwars$getBody();
    EnderDragonPart eggwars$getRightWing();
    EnderDragonPart eggwars$getLeftWing();
    EnderDragonPart eggwars$getNeck();
    EnderDragonPart eggwars$getTail1();
    EnderDragonPart eggwars$getTail2();
    EnderDragonPart eggwars$getTail3();

    // Vanilla methods
    void eggwars$tickWithEndCrystals();

    void eggwars$movePart(
            EnderDragonPart part,
            double x,
            double y,
            double z
    );

    float eggwars$wrapYawChange(double yaw);

    float eggwars$getHeadVerticalMovement();

    boolean eggwars$destroyBlocks(Box box);

    void eggwars$damageLivingEntities(List<Entity> entities);

    void eggwars$launchLivingEntities(
            ServerWorld world,
            List<Entity> entities
    );

    float eggwars$getPitchAcceleration();
    void eggwars$setPitchAcceleration(float value);
}