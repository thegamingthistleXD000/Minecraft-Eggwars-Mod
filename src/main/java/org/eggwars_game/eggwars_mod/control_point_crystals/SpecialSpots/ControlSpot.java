package org.eggwars_game.eggwars_mod.control_point_crystals.SpecialSpots;

import lombok.Getter;

public class ControlSpot extends SpecialSpot {

    @Getter private final float radius;
    @Getter private final float height;



    @Getter final boolean home;
    @Getter final boolean spawn;

    public ControlSpot(float radius, float height, boolean home, boolean spawn) {
        super(Spots.Control);

        this.home = home;
        this.spawn = spawn;

        if (radius <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Control zone dimensions must be positive."
            );
        }

        this.radius = radius;
        this.height = height;
    }


}