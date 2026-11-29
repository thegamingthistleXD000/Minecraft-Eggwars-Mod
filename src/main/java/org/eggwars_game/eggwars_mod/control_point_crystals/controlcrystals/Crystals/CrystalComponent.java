package org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals;

import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;

public abstract class CrystalComponent {

    ControlCrystal crystal;
    protected CrystalComponent(ControlCrystal crystal){
        this.crystal = crystal;
    }

    public void tick(ControlCrystal crystal) {
    }

    public void onBreak(ControlCrystal crystal) {
    }

}
