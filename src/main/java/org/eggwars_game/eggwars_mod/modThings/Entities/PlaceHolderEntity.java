package org.eggwars_game.eggwars_mod.modThings.Entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class PlaceHolderEntity extends Entity {

    protected PlaceHolderEntity(
            EntityType<? extends PlaceHolderEntity> type,
            World world
    ) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        // Register common tracked data here.
    }


    @Override
    public boolean canHit() {
        return false;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override protected void readCustomDataFromNbt(NbtCompound nbt) {

    }

    @Override protected void writeCustomDataToNbt(NbtCompound nbt) {

    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean isInvisible() {
        return true;
    }

    public void setAnchor(BlockPos pos) {
        setPosition(
                pos.getX() + 0.5,
                pos.getY() ,
                pos.getZ() + 0.5
        );
    }
}