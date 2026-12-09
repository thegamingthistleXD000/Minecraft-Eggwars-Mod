package org.eggwars_game.eggwars_mod.control_point_crystals.SpecialSpots;

import lombok.Getter;

public abstract class SpecialSpot {

    public enum Spots {
        Control, Resource, Game, Illegal
    }


    @Getter protected Spots spotType;


    protected SpecialSpot(Spots spotType) {
        this.spotType = spotType;
    }
}
