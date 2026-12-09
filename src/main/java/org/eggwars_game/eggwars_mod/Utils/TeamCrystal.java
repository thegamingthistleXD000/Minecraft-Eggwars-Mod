package org.eggwars_game.eggwars_mod.Utils;

import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;

public interface TeamCrystal {
    void eggwars$setTeam(EggwarsTeam team);
    String eggwars$getTeamId();
    int eggwars$getBeamColor();
}