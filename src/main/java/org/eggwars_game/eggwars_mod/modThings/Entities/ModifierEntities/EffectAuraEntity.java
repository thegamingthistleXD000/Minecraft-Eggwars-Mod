package org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.world.World;

import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EffectAura.EffectAura;

public class EffectAuraEntity extends ModifierEntity {


    private EffectAura effectAura;

    private static final TrackedData<Integer> TEAM_COLOR =
            DataTrackerUtil.registerInt(EffectAuraEntity.class);

    private static final TrackedData<Float> RANGE =
            DataTrackerUtil.registerFloat(EffectAuraEntity.class);

    public EffectAuraEntity(
            EntityType<? extends EffectAuraEntity> type,
            World world
    ) {
        super(type, world);
    }

    public EffectAuraEntity(
            EntityType<? extends EffectAuraEntity> type,
            World world,
            EffectAura effectAura
    ) {
        super(type, world, effectAura);

        this.effectAura = effectAura;

        if (!getWorld().isClient()) {
            getDataTracker().set(
                    TEAM_COLOR,
                    effectAura.getTeam().getColor().getColorValue()
            );
            getDataTracker().set(RANGE, effectAura.getRange());
        }
    }


    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(TEAM_COLOR, 0xFFFFFF);
        builder.add(RANGE, 5.0f);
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
}