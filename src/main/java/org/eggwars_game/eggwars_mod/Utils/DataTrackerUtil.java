
package org.eggwars_game.eggwars_mod.Utils;

import net.minecraft.entity.data.DataTracked;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.util.math.BlockPos;

public final class DataTrackerUtil {

    private DataTrackerUtil() {}

    public static <T> TrackedData<T> register(
            Class<? extends DataTracked> entityClass,
            TrackedDataHandler<T> handler
    ) {
        return DataTracker.registerData(entityClass, handler);
    }

    public static TrackedData<Integer> registerInt(Class<? extends DataTracked> entityClass) {
        return register(entityClass, TrackedDataHandlerRegistry.INTEGER);
    }

    public static TrackedData<Boolean> registerBoolean(Class<? extends DataTracked> entityClass) {
        return register(entityClass, TrackedDataHandlerRegistry.BOOLEAN);
    }

    public static TrackedData<Float> registerFloat(Class<? extends DataTracked> entityClass) {
        return register(entityClass, TrackedDataHandlerRegistry.FLOAT);
    }

    public static TrackedData<String> registerString(Class<? extends DataTracked> entityClass) {
        return register(entityClass, TrackedDataHandlerRegistry.STRING);
    }

    public static TrackedData<BlockPos> registerBlockPos(
            Class<? extends DataTracked> entityClass
    ) {
        return register(entityClass, TrackedDataHandlerRegistry.BLOCK_POS);
    }
}
