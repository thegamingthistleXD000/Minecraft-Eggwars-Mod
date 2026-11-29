package org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals;

import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.CrystalComponent;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.control_shape;

class ControlPointCrystal extends CrystalComponent {
    float control_range;
    control_shape control_shape;


    protected ControlPointCrystal(ControlCrystal crystal) {
        super(crystal);
    }
}

