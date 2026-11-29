
package org.eggwars_game.eggwars_mod.modThings.Entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import org.eggwars_game.eggwars_mod.Utils.BeamTargetData;
import org.eggwars_game.eggwars_mod.Utils.BeamTargetDataHandler;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EnderSpirit.EnderSpirit;

import java.util.ArrayList;
import java.util.List;

public class EnderSpiritEntity extends ModifierEntity {

    private static final TrackedData<List<BeamTargetData>> BEAM_DATA =
            DataTracker.registerData(
                    EnderSpiritEntity.class,
                    BeamTargetDataHandler.HANDLER
            );

    private static final TrackedData<Integer> BEAM_COLOR =
            DataTracker.registerData(
                    EnderSpiritEntity.class,
                    TrackedDataHandlerRegistry.INTEGER
            );

    // Server-side reference to the gameplay modifier.
    private EnderSpirit enderSpirit;

    public EnderSpiritEntity(
            EntityType<? extends EnderSpiritEntity> type,
            World world
    ) {
        super(type, world);
    }

    public EnderSpiritEntity(
            EntityType<? extends EnderSpiritEntity> type,
            World world,
            EnderSpirit spirit
    ) {
        super(type, world, spirit);

        this.enderSpirit = spirit;

        if (!getWorld().isClient()) {
            getDataTracker().set(
                    BEAM_COLOR,
                    spirit.getTeam().getColor().getColorValue()
            );
        }
    }

    // --------------------------------------------------
    // Data tracker
    // --------------------------------------------------

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(BEAM_DATA, List.of());
        builder.add(BEAM_COLOR, 0);
    }



    public void setAnchor(BlockPos crystalPosition) {
        setPosition(
                crystalPosition.getX() + 0.5,
                crystalPosition.getY() + 1,
                crystalPosition.getZ() + 0.5
        );
    }


    @Override
    public void tick() {
        super.tick();

        // Keep the spirit stationary.
        setVelocity(Vec3d.ZERO);

        if (getWorld().isClient() || enderSpirit == null) {
            return;
        }

        updateProgress();
    }

    // --------------------------------------------------
    // Synchronize targets and individual beam timers
    // --------------------------------------------------

    private void updateProgress() {
        if (getWorld().isClient() || enderSpirit == null) {
            return;
        }

        List<BeamTargetData> targets = enderSpirit.getBeamTicks()
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey() != null
                        && entry.getKey().isAlive()
                        && entry.getKey().getEntity() instanceof LivingEntity
                        && entry.getKey().getEntity().isAlive())
                .map(entry -> new BeamTargetData(
                        entry.getKey().getEntity().getId(),
                        entry.getValue()
                ))
                .toList();

        if (!targets.equals(getDataTracker().get(BEAM_DATA))) {
            getDataTracker().set(BEAM_DATA, targets);
        }
    }
    // --------------------------------------------------
    // Client-side synchronized data
    // --------------------------------------------------

    public List<BeamTargetData> getBeamData() {
        return getDataTracker().get(BEAM_DATA);
    }
    public List<LivingEntity> getBeamTargets() {
        List<LivingEntity> targets = new ArrayList<>();

        for (BeamTargetData data : getDataTracker().get(BEAM_DATA)) {
            Entity entity = getWorld().getEntityById(data.entityId());

            if (entity instanceof LivingEntity living && living.isAlive()) {
                targets.add(living);
            }
        }

        return targets;
    }


    public int getBeamTicks(LivingEntity target) {
        for (BeamTargetData data : getDataTracker().get(BEAM_DATA)) {
            if (data.entityId() == target.getId()) {
                return data.ticks();
            }
        }

        return 0;
    }

    public float getBeamProgress(
            LivingEntity target,
            float tickDelta,
            int warmupTicks
    ) {
        if (warmupTicks <= 0) {
            return 1.0F;
        }

        return Math.min(
                1.0F,
                (getBeamTicks(target) + tickDelta) / warmupTicks
        );
    }


    public int getBeamWarmupTime() {
        if (enderSpirit == null) {return 10;}
        return enderSpirit.getBeamWarmupTime();
    }

    public int getBeamColor() {
        return getDataTracker().get(BEAM_COLOR);

    }


}
