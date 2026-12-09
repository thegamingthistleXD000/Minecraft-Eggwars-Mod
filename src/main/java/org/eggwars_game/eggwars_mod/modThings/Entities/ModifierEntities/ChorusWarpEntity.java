package org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.world.World;

import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ChorusWarp.ChorusWarp;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ChorusWarpEntity extends ModifierEntity {

    private static final TrackedData<Integer> TEAM_COLOR =
            DataTrackerUtil.registerInt(ChorusWarpEntity.class);

    private ChorusWarp chorusWarp;

    public ChorusWarpEntity(
            EntityType<? extends ChorusWarpEntity> type,
            World world
    ) {
        super(type, world);
    }

    public ChorusWarpEntity(
            EntityType<? extends ChorusWarpEntity> type,
            World world,
            ChorusWarp chorusWarp
    ) {
        super(type, world, chorusWarp);

        this.chorusWarp = chorusWarp;

        if (!getWorld().isClient()) {
            setGlowing(true);

            getDataTracker().set(
                    TEAM_COLOR,
                    chorusWarp.getTeam().getColor().getColorValue()
            );
        }
    }

    @Override
    public int getTeamColorValue() {
        return getTeamColor();
    }


    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(TEAM_COLOR, 0xFFFFFF);
    }

    public void setTeamColor(int color) {
        getDataTracker().set(TEAM_COLOR, color);
    }

    public int getTeamColor() {
        return getDataTracker().get(TEAM_COLOR);
    }

    private final Set<UUID> holders = new HashSet<>();

    public void setHeldBy(UUID playerId, boolean holding) {
        if (getWorld().isClient()) return;

        if (holding) {
            holders.add(playerId);
        } else {
            holders.remove(playerId);
        }

        setGlowing(!holders.isEmpty());
    }
}