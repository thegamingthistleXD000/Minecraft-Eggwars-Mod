package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.PearlBarrier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EnderSpirit.EnderSpirit;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.jetbrains.annotations.NotNull;

import java.util.List;


public class PearlBarrier extends Modifier {

    @Override public List<? extends Enum<?>> getAvailableModes() {return List.of();}
    @Override public Enum<?> getCurrentMode() {
        return null;
    }
    @Override public void setMode(Enum<?> mode) {}

    @Override public int getMaxLevel() {return 7;}

    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.barrierManager.addModifier(() -> this, getPosition());
    }

    public PearlBarrier(ControlCrystal crystal, EggwarsPlayer player) {
        super(crystal.getPosition(), modifiers.mods.PearlBarrier, player);
        super.controlCrystal =  crystal;
    }


    float boxSize = 3;

    public void deflectProjectile(ProjectileEntity projectile) {
        Entity owner = projectile.getOwner();

        Vec3d velocity = projectile.getVelocity();
        if (velocity.lengthSquared() == 0) return;

        projectile.setVelocity(velocity.negate());
        projectile.velocityModified = true;
    }

    public Vec3d blocksProjectile(ProjectileEntity projectile) {
        if (!(projectile instanceof EnderPearlEntity)
                && !(projectile instanceof PersistentProjectileEntity))
            return null;

        Entity owner = projectile.getOwner();

        if (owner instanceof LivingEntity living
                && getTeam() != null
                && getTeam().equals(Eggwars.getMatch(living).getEggwarsEntity(living).getTeam())) return null;

        Vec3d end = projectile.getPos();
        Vec3d start = end.subtract(projectile.getVelocity());

        BlockPos pos = controlCrystal.getPosition();
        Box box = new Box(pos).expand(boxSize);

        Box[] walls = getWalls(box);

        Vec3d closestHit = null;
        double closestDistance = Double.MAX_VALUE;

        for (Box wall : walls) {
            var hit = wall.raycast(start, end);

            if (hit.isEmpty())
                continue;

            Vec3d hitPos = hit.get();
            double distance = start.squaredDistanceTo(hitPos);

            if (distance < closestDistance) {
                closestDistance = distance;
                closestHit = hitPos;
            }
        }

        return closestHit;
    }

    private static Box @NotNull [] getWalls (Box box) {
        double t = 0.001;

        Box[] walls = {
                new Box(box.minX, box.minY, box.minZ,
                        box.maxX, box.maxY, box.minZ + t),
                new Box(box.minX, box.minY, box.maxZ - t,
                        box.maxX, box.maxY, box.maxZ),
                new Box(box.minX, box.minY, box.minZ,
                        box.minX + t, box.maxY, box.maxZ),
                new Box(box.maxX - t, box.minY, box.minZ,
                        box.maxX, box.maxY, box.maxZ),
                new Box(box.minX, box.minY, box.minZ,
                        box.maxX, box.minY + t, box.maxZ),
                new Box(box.minX, box.maxY - t, box.minZ,
                        box.maxX, box.maxY, box.maxZ)
        };
        return walls;
    }

    @Override
    public void tick() {

    }
}


