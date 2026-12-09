package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ForceField;

import lombok.Getter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;

import net.minecraft.entity.Entity;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.ForceFieldEntity;

import java.util.List;
import java.util.Objects;

public class ForceField extends Modifier
{

    @Getter private ForceFieldEntity fieldEntity;

    @Override
    public void tick() {
        for (EggwarsEntity e : getEntitiesInRange()){
            if (mode == Mode.Pull || mode == Mode.Repel){
                addForce(e);
            }

        }
    }

    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.fieldManager.addModifier(() -> this, getPosition());

        fieldEntity = (ForceFieldEntity) spawnModifierEntity();
        fieldEntity.setAnchor(position);
        fieldEntity.applyRotation(facing);
    }


    @Override public List<? extends Enum<?>> getAvailableModes() {
        return List.of(Mode.values());
    }
    @Override public Enum<?> getCurrentMode() {
        return mode;
    }
    @Override public void setMode(Enum<?> mode) {this.mode = (Mode) mode;
    }
    public enum Mode {Repel, Pull}
    @Getter private Mode mode;

    @Override public int getMaxLevel() {return 3;}


    Direction facing;

    public ForceField(BlockPos position, EggwarsPlayer player, Direction facing)
    {
        super(position, modifiers.mods.ForceField, player);
        mode = Mode.Repel;
        this.facing = facing;
    }

    private float Force_Strength = 5;

    private final float softening = 2f;

    @Getter private float range = 20;
    @Getter private float radius = 10;

    void addForce(EggwarsEntity eggtarget) {
        Entity target = eggtarget.getEntity();
        System.out.println("addForce called for " + target.getName().getString());

        System.out.println("Field team: " + getTeam());
        System.out.println("Target team: " + eggtarget.getTeam());

        if (eggtarget.getTeam() == getTeam()) return;

        Vec3d direction = Vec3d.of(facing.getVector()).normalize();
        Vec3d origin = Vec3d.ofCenter(position);

        double distance = target.getPos().distanceTo(origin);
        double forcePercentage = Force_Strength * softening
                / (distance * distance + softening);
        forcePercentage = Math.clamp(forcePercentage, 0, 1);

        Vec3d forceDirection = mode == Mode.Repel
                ? direction
                : direction.multiply(-1);

        double velocityAlongForce = target.getVelocity().dotProduct(forceDirection);
        double opposingVelocity = Math.max(0, -velocityAlongForce);

        target.addVelocity(
                forceDirection.multiply(opposingVelocity * forcePercentage)
        );
    }


    public void setMode(ForceField.Mode m) {mode = m;}

    public List<EggwarsEntity> getEntitiesInRange() {

        Vec3d direction = Vec3d.of(facing.getVector()).normalize();
        Vec3d origin = Vec3d.ofCenter(position);

        double r = radius;
        double length = range;

        Box box = new Box(
                Math.min(origin.x, origin.x + direction.x * length) - r,
                Math.min(origin.y, origin.y + direction.y * length) - r,
                Math.min(origin.z, origin.z + direction.z * length) - r,
                Math.max(origin.x, origin.x + direction.x * length) + r,
                Math.max(origin.y, origin.y + direction.y * length) + r,
                Math.max(origin.z, origin.z + direction.z * length) + r
        );
        return world.getEntitiesByClass(
                        Entity.class,
                        box,
                        entity -> {
                            Vec3d displacement = entity.getPos().subtract(origin);
                            double along = displacement.dotProduct(direction);

                            if (along < 0 || along > length) return false;

                            double radialSquared =
                                    displacement.lengthSquared() - along * along;

                            return radialSquared <= r * r;
                        }
                ).stream()
                .map(match::getEggwarsEntity)
                .filter(Objects::nonNull)
                .toList();
    }



}
