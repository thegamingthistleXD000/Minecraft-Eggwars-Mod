package org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.modThings.Entities.PlaceHolderEntity;

public abstract class ModifierEntity extends PlaceHolderEntity {




    @Getter @Setter private Modifier modifier;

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


    public abstract void setTeamColor(int color);

    public abstract int getTeamColor();



}