package org.eggwars_game.GUI;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public record EggwarsMenuButton(
        int slot,
        ItemStack item,
        Action action
) {
    @FunctionalInterface
    public interface Action {
        void execute(ServerPlayerEntity player);
    }
}