package org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ForceField.ForceField;

public class ForceFieldEntity extends ModifierEntity {

    private static final TrackedData<Integer> TEAM_COLOR =
            DataTrackerUtil.registerInt(ForceFieldEntity.class);

    private static final TrackedData<Float> RANGE =
            DataTrackerUtil.registerFloat(ForceFieldEntity.class);

    private static final TrackedData<Float> RADIUS =
            DataTrackerUtil.registerFloat(ForceFieldEntity.class);

    private ForceField forceField;

    public ForceFieldEntity(
            EntityType<? extends ForceFieldEntity> type,
            World world
    ) {
        super(type, world);
    }

    public ForceFieldEntity(
            EntityType<? extends ForceFieldEntity> type,
            World world,
            ForceField forceField
    ) {
        super(type, world, forceField);

        this.forceField = forceField;

        if (!getWorld().isClient()) {
            getDataTracker().set(
                    TEAM_COLOR,
                    forceField.getTeam().getColor().getColorValue()
            );
            getDataTracker().set(RANGE, forceField.getRange());
            getDataTracker().set(RADIUS, forceField.getRadius());
        }
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(TEAM_COLOR, 0xFFFFFF);
        builder.add(RANGE, 5.0f);
        builder.add(RADIUS, 3.0f);
    }

    public void setTeamColor(int color) {
        getDataTracker().set(TEAM_COLOR, color);
    }

    public int getTeamColor() {
        return getDataTracker().get(TEAM_COLOR);
    }

    public float getRange() {
        return getDataTracker().get(RANGE);
    }

    public float getRadius() {
        return getDataTracker().get(RADIUS);
    }
    public void applyRotation(Direction direction) {
        switch (direction) {
            case NORTH -> { setYaw(180); setPitch(0); }
            case SOUTH -> { setYaw(0); setPitch(0); }
            case EAST  -> { setYaw(-90); setPitch(0); }
            case WEST  -> { setYaw(90); setPitch(0); }
            case UP    -> { setYaw(0); setPitch(-90); }
            case DOWN  -> { setYaw(0); setPitch(90); }
        }

        System.out.println("yaw: " + getYaw());
        System.out.println("pitch: " + getPitch());
        System.out.println("direction: " + direction);
    }
}