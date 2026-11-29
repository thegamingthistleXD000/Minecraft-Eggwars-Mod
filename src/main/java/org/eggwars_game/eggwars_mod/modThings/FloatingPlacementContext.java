package org.eggwars_game.eggwars_mod.modThings;

public class FloatingPlacementContext {

    private static final ThreadLocal<Boolean> FLOATING =
            ThreadLocal.withInitial(() -> false);

    public static boolean isFloating() {
        return FLOATING.get();
    }

    public static void setFloating(boolean value) {
        FLOATING.set(value);
    }
}
