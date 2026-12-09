package org.eggwars_game.eggwars_mod.control_point_crystals.SpecialSpots;

public class MiscSpot extends SpecialSpot {

    public MiscSpot(Spots spotType) {
        super(spotType);

        if (spotType != Spots.Game && spotType != Spots.Illegal) {
            throw new IllegalArgumentException(
                    "Invalid miscellaneous spot type: " + spotType
            );
        }
    }
}