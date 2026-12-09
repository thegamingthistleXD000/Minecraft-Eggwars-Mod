package org.eggwars_game.eggwars_mod.modThings.Entities;

import lombok.Getter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.Utils.BlockPosListHandler;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlZone;

import java.util.List;

public class ControlZoneEntity extends PlaceHolderEntity {

    private static final TrackedData<List<BlockPos>> COVERED_BLOCKS =
            DataTrackerUtil.register(ControlZoneEntity.class, BlockPosListHandler.HANDLER);

    private static final TrackedData<Boolean> RENDER =
            DataTrackerUtil.registerBoolean(ControlZoneEntity.class);

    private static final TrackedData<Integer> TEAM_COLOR =
            DataTrackerUtil.registerInt(ControlZoneEntity.class);

    public ControlZoneEntity(EntityType<? extends ControlZoneEntity> type, World world) {
        super(type, world);
    }


    @Getter private ControlZone controlZone;

    public ControlZoneEntity(
            EntityType<? extends ControlZoneEntity> type,
            World world,
            ControlZone zone
    ) {
        super(type, world);

        List<BlockPos> blocks = List.copyOf(zone.getCoveredBlocks());

        if (!blocks.isEmpty()) {
            BlockPos anchor = blocks.getFirst();
            setPosition(anchor.getX() + 0.5, anchor.getY(), anchor.getZ() + 0.5);
        }

        if (!world.isClient()) {
            getDataTracker().set(COVERED_BLOCKS, blocks);
            getDataTracker().set(RENDER, true);
            if (zone.getTeam() != null) {
                getDataTracker().set(TEAM_COLOR, zone.getTeam().getColor().getColorValue());
            } else {
                getDataTracker().set(TEAM_COLOR, 0);
            }
        }

        this.controlZone = zone;

        setPosition(zone.getCoveredBlocks().getFirst().toCenterPos());
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(COVERED_BLOCKS, List.of());
        builder.add(RENDER, false);
        builder.add(TEAM_COLOR, 0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void readCustomDataFromNbt(net.minecraft.nbt.NbtCompound nbt) {}

    @Override
    protected void writeCustomDataToNbt(net.minecraft.nbt.NbtCompound nbt) {}

    public List<BlockPos> getCoveredBlocks() {
        return getDataTracker().get(COVERED_BLOCKS);
    }

    public boolean shouldRender() {
        return getDataTracker().get(RENDER);
    }

    public int getTeamColor() {
        return getDataTracker().get(TEAM_COLOR);
    }

    public void setRender(boolean render) {
        if (!getWorld().isClient()) {
            getDataTracker().set(RENDER, render);
        }
    }
}
