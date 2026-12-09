package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.PearlBarrier;

import lombok.Getter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.PearlBarrierEntity;
import org.jetbrains.annotations.NotNull;

import java.util.List;


public class PearlBarrier extends Modifier {

    @Override public List<? extends Enum<?>> getAvailableModes() {return List.of();}
    @Override public Enum<?> getCurrentMode() {
        return null;
    }
    @Override public void setMode(Enum<?> mode) {}

    @Override public int getMaxLevel() {return 7;}

    @Getter private PearlBarrierEntity barrierEntity;

    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.barrierManager.addModifier(() -> this, getPosition());

        barrierEntity = (PearlBarrierEntity) spawnModifierEntity();
        barrierEntity.setAnchor(controlCrystal.getPosition());
    }

    public PearlBarrier(ControlCrystal crystal, EggwarsPlayer player) {
        super(crystal.getPosition(), modifiers.mods.PearlBarrier, player);
        super.controlCrystal =  crystal;
    }


    @Getter float boxSize = 1.5F;

    public void deflectProjectile(ProjectileEntity projectile) {
        Entity owner = projectile.getOwner();

        Vec3d velocity = projectile.getVelocity();
        if (velocity.lengthSquared() == 0) return;

        projectile.setVelocity(velocity.negate().multiply(0.1));
        projectile.velocityModified = true;
    }

    public Vec3d blocksProjectile(ProjectileEntity projectile) {
        if (!(projectile instanceof EnderPearlEntity)
                && !(projectile instanceof PersistentProjectileEntity))
            return null;

        Entity owner = projectile.getOwner();

        var eggwarsEntity = match.getEggwarsEntity(owner);

        if (eggwarsEntity != null && getTeam() != null && eggwarsEntity.getTeam() != null
                && getTeam().getId().equals(eggwarsEntity.getTeam().getId())) {
            return null;
        }

        Vec3d end = projectile.getPos();
        Vec3d start = end.subtract(projectile.getVelocity());

        BlockPos pos = controlCrystal.getPosition();
        Box box = new Box(pos).expand(boxSize);

        return box.raycast(start, end).orElse(null);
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


