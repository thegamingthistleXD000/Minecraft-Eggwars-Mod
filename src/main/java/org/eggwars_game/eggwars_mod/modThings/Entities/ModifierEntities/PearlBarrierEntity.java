package org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.PearlBarrier.PearlBarrier;

public class PearlBarrierEntity extends ModifierEntity {

    private static final TrackedData<Boolean> RENDER = DataTrackerUtil.registerBoolean(PearlBarrierEntity.class);

    private static final TrackedData<Integer> BARRIER_COLOUR = DataTrackerUtil.registerInt(PearlBarrierEntity.class);

    private static final TrackedData<BlockPos> CRYSTAL_POS =
            DataTrackerUtil.registerBlockPos(PearlBarrierEntity.class);

    private static final TrackedData<Float> SIZE =
            DataTrackerUtil.registerFloat(PearlBarrierEntity.class);


    private PearlBarrier pearlBarrier;

    public PearlBarrierEntity(
            EntityType<? extends PearlBarrierEntity> type,
            World world
    ) {
        super(type, world);
    }

    public PearlBarrierEntity(
            EntityType<? extends PearlBarrierEntity> type,
            World world,
            PearlBarrier pearlBarrier
    ) {
        super(type, world, pearlBarrier);

        this.pearlBarrier = pearlBarrier;

        if (!getWorld().isClient()) {
            getDataTracker().set(
                    BARRIER_COLOUR,
                    pearlBarrier.getTeam().getColor().getColorValue()
            );
            getDataTracker().set(RENDER, true);
            getDataTracker().set(
                    CRYSTAL_POS,
                    pearlBarrier.getControlCrystal().getPosition()
            );

            getDataTracker().set(SIZE, pearlBarrier.getBoxSize());
        }
    }

    // Data tracker
    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(RENDER, false);
        builder.add(BARRIER_COLOUR, 0xFFFFFF);
        builder.add(CRYSTAL_POS, BlockPos.ORIGIN);
        builder.add(SIZE, 3.0f);
    }

    @Override
    public void tick() {
        super.tick();

        setVelocity(Vec3d.ZERO);

        if (getWorld().isClient() || pearlBarrier == null) {
            return;
        }
    }

    // Client-side synchronized data

    public boolean shouldRender() {
        return getDataTracker().get(RENDER);
    }

    public int getBarrierColour() {
        return getDataTracker().get(BARRIER_COLOUR);
    }

    public BlockPos getCrystalPos() {
        return getDataTracker().get(CRYSTAL_POS);
    }

    public float getSize() {
        return getDataTracker().get(SIZE);
    }

    @Override public void setTeamColor(int color) {

    }

    @Override public int getTeamColor() {
        return getBarrierColour();
    }
}