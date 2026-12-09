package org.eggwars_game.eggwars_mod.control_point_crystals.SpecialSpots;

import lombok.Getter;

import java.util.ArrayList;

public class ResourceSpot extends SpecialSpot {

    public enum Resources {
        Iron, Gold, Diamond, Emerald
    }
    @Getter ArrayList<Resources> resources;



    public ResourceSpot(ArrayList<Resources> resources) {
        super(Spots.Resource);

        if (resources == null || resources.isEmpty()) {
            throw new IllegalArgumentException(
                    "Resource spot must contain at least one resource."
            );
        }

        this.resources = new ArrayList<>(resources);
    }
}