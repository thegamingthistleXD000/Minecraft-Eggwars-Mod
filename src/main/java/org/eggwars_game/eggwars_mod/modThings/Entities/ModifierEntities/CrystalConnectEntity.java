package org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities;

import org.eggwars_game.eggwars_mod.Utils.DataTrackerUtil;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.CrystalConnect.CrystalConnect;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.CrystalConnect.CrystalConnect.Mode;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CrystalConnectEntity extends ModifierEntity {

    private static final TrackedData<Boolean> RENDER =
            DataTrackerUtil.registerBoolean(CrystalConnectEntity.class);

    private static final TrackedData<Boolean> PATH_CLEAR =
            DataTrackerUtil.registerBoolean(CrystalConnectEntity.class);

    private static final TrackedData<Integer> MODE =
            DataTrackerUtil.registerInt(CrystalConnectEntity.class);

    private static final TrackedData<Integer> BEAM_COLOR =
            DataTrackerUtil.registerInt(CrystalConnectEntity.class);

    private static final TrackedData<BlockPos> FROM_POS =
            DataTrackerUtil.registerBlockPos(CrystalConnectEntity.class);

    private static final TrackedData<BlockPos> TO_POS =
            DataTrackerUtil.registerBlockPos(CrystalConnectEntity.class);



    private CrystalConnect crystalConnect;


    public CrystalConnectEntity(
            EntityType<? extends CrystalConnectEntity> type,
            World world
    ) {
        super(type, world);
    }


    public CrystalConnectEntity(
            EntityType<? extends CrystalConnectEntity> type,
            World world,
            CrystalConnect connect
    ) {
        super(type, world, connect);

        this.crystalConnect = connect;


        if (!world.isClient()) {
            getDataTracker().set(FROM_POS, connect.getFrom().getPosition());
            getDataTracker().set(TO_POS, connect.getTo().getPosition());
            getDataTracker().set(RENDER, true);
            getDataTracker().set(PATH_CLEAR, connect.isPathisclear());
            getDataTracker().set(MODE, connect.getMode().ordinal());
            getDataTracker().set(
                    BEAM_COLOR,
                    connect.getTeam().getColor().getColorValue()
            );
        }
    }


    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(FROM_POS, BlockPos.ORIGIN);
        builder.add(TO_POS, BlockPos.ORIGIN);
        builder.add(RENDER, false);
        builder.add(PATH_CLEAR, true);
        builder.add(MODE, Mode.Fast_Travel.ordinal());
        builder.add(BEAM_COLOR, 0);
    }


    @Override
    public void tick() {
        super.tick();

        setVelocity(net.minecraft.util.math.Vec3d.ZERO);

        if (getWorld().isClient() || crystalConnect == null) {
            return;
        }

        if (getDataTracker().get(PATH_CLEAR) != crystalConnect.isPathisclear()) {
            getDataTracker().set(PATH_CLEAR, crystalConnect.isPathisclear());
        }

        if (getDataTracker().get(MODE) != crystalConnect.getMode().ordinal()) {
            getDataTracker().set(MODE, crystalConnect.getMode().ordinal());
        }
    }


    // Client-side accessors

    public boolean shouldRender() {return getDataTracker().get(RENDER);}

    public boolean isPathClear() {return getDataTracker().get(PATH_CLEAR);}

    public Mode getMode() {
        int ordinal = getDataTracker().get(MODE);
        Mode[] modes = Mode.values();

        return ordinal >= 0 && ordinal < modes.length
                ? modes[ordinal]
                : Mode.Fast_Travel;
    }

    public int getBeamColor() {return getDataTracker().get(BEAM_COLOR);}

    public void setRender(boolean render) {
        if (!getWorld().isClient()) {
            getDataTracker().set(RENDER, render);
        }
    }

    public void setFromPos(BlockPos pos) {
        if (!getWorld().isClient()) {
            getDataTracker().set(FROM_POS, pos);
        }
    }

    public void setToPos(BlockPos pos) {
        if (!getWorld().isClient()) {
            getDataTracker().set(TO_POS, pos);
        }
    }


    public BlockPos getFromPos() {
        return getDataTracker().get(FROM_POS);
    }

    public BlockPos getToPos() {
        return getDataTracker().get(TO_POS);
    }

    @Override public void setTeamColor(int color) {

    }

    @Override public int getTeamColor() {
        return getBeamColor();
    }
}