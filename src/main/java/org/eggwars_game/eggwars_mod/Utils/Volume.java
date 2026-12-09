package org.eggwars_game.eggwars_mod.Utils;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

public interface Volume {
    boolean contains(Vec3d point);
    Box getBoundingBox();

    Vec3d getRandomPoint(Random random);
}