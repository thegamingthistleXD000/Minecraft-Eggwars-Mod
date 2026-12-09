package org.eggwars_game.eggwars_mod.MainGameplay;

import lombok.Getter;

import net.minecraft.entity.boss.dragon.EnderDragonEntity;


@Getter
public class EggwarsDragonFight {

    private final EggwarsMatch match;
    private boolean active = true;



    private EggwarsDragon dragon;

    public EggwarsDragonFight(
            EggwarsMatch match,
            EggwarsDragon dragon
    ) {
        this.match = match;
        this.dragon = dragon;

    }

    public boolean start(EggwarsDragon dragon) {
        dragon.setDragonFight(this);
        return true;
    }

    public boolean stop() {
        if (!active) {
            return false;
        }

        active = false;

        EnderDragonEntity dragonEntity = this.dragon.getDragon();

        if (dragonEntity != null && !dragonEntity.isRemoved()) {
            dragonEntity.discard();
        }

        return true;
    }
}