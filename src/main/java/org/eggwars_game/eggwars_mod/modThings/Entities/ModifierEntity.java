package org.eggwars_game.eggwars_mod.modThings.Entities;

import lombok.Getter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;

public abstract class ModifierEntity extends Entity {



    @Getter private Modifier modifier;

    protected ModifierEntity(EntityType<? extends ModifierEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
        setInvulnerable(true);
    }

    protected ModifierEntity(EntityType<? extends ModifierEntity> type, World world, Modifier modifier) {
        this(type, world);
        this.modifier = modifier;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}