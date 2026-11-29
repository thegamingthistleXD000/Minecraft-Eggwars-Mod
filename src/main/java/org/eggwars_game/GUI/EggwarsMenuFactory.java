package org.eggwars_game.GUI;

import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

public class EggwarsMenuFactory {

    public static void open(
            ServerPlayerEntity player,
            Text title,
            int rows,
            EggwarsMenuButton... buttons
    ) {
        if (rows < 1 || rows > 6) {
            throw new IllegalArgumentException("Rows must be between 1 and 6");
        }

        SimpleInventory inventory = new SimpleInventory(rows * 9);
        Map<Integer, EggwarsMenuButton.Action> actions = new HashMap<>();

        for (EggwarsMenuButton button : buttons) {
            if (button.slot() < 0 || button.slot() >= inventory.size()) {
                throw new IllegalArgumentException("Invalid menu slot: " + button.slot());
            }

            inventory.setStack(button.slot(), button.item().copy());
            actions.put(button.slot(), button.action());
        }

        player.openHandledScreen(new net.minecraft.screen.NamedScreenHandlerFactory() {

            @Override
            public Text getDisplayName() {
                return title;
            }

            @Override
            public GenericContainerScreenHandler createMenu(
                    int syncId,
                    net.minecraft.entity.player.PlayerInventory playerInventory,
                    net.minecraft.entity.player.PlayerEntity playerEntity
            ) {
                return new GenericContainerScreenHandler(
                        getHandlerType(rows),
                        syncId,
                        playerInventory,
                        inventory,
                        rows
                ) {
                    @Override
                    public void onSlotClick(
                            int slotIndex,
                            int button,
                            net.minecraft.screen.slot.SlotActionType actionType,
                            net.minecraft.entity.player.PlayerEntity clicker
                    ) {
                        if (slotIndex >= 0 && slotIndex < inventory.size()) {
                            if (clicker instanceof ServerPlayerEntity serverPlayer) {
                                EggwarsMenuButton.Action action = actions.get(slotIndex);

                                if (action != null) {
                                    action.execute(serverPlayer);
                                }
                            }
                            return;
                        }

                        super.onSlotClick(slotIndex, button, actionType, clicker);
                    }

                    @Override
                    public boolean canUse(net.minecraft.entity.player.PlayerEntity player) {
                        return true;
                    }
                };
            }
        });
    }

    private static ScreenHandlerType<GenericContainerScreenHandler> getHandlerType(int rows) {
        return switch (rows) {
            case 1 -> ScreenHandlerType.GENERIC_9X1;
            case 2 -> ScreenHandlerType.GENERIC_9X2;
            case 3 -> ScreenHandlerType.GENERIC_9X3;
            case 4 -> ScreenHandlerType.GENERIC_9X4;
            case 5 -> ScreenHandlerType.GENERIC_9X5;
            case 6 -> ScreenHandlerType.GENERIC_9X6;
            default -> throw new IllegalArgumentException("Invalid row count");
        };
    }
}