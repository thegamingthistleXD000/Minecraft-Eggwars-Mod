package org.eggwars_game.GUI;


import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ModifierModeMenu {

    public static void open(ServerPlayerEntity player, Modifier modifier) {

        List<EggwarsMenuButton> buttons = new ArrayList<>();

        List<? extends Enum<?>> modes = modifier.getAvailableModes();
        Enum<?> currentMode = modifier.getCurrentMode();

        int slot = 10;

        for (Enum<?> mode : modes) {

            if (slot > 16) break;

            Enum<?> selectedMode = mode;

            boolean selected = mode == currentMode;

            ItemStack item = new ItemStack(
                    selected ? Items.LIME_DYE : Items.GRAY_DYE
            );

            item.set(
                    DataComponentTypes.CUSTOM_NAME,
                    Text.literal(mode.name())
            );

            item.set(
                    DataComponentTypes.LORE,
                    new LoreComponent(List.of(
                            Text.literal(selected
                                    ? "Currently selected"
                                    : "Click to select")
                    ))
            );

            buttons.add(new EggwarsMenuButton(
                    slot++,
                    item,
                    p -> {
                        modifier.setMode(selectedMode);
                        open(p, modifier);
                    }
            ));
        }

        // Back button
        ItemStack backItem = new ItemStack(Items.ARROW);

        backItem.set(
                DataComponentTypes.CUSTOM_NAME,
                Text.literal("Back")
        );

        buttons.add(new EggwarsMenuButton(
                22,
                backItem,
                p -> ModifierMenu.open(p, modifier)
        ));

        EggwarsMenuFactory.open(
                player,
                Text.literal("Select Mode"),
                3,
                buttons.toArray(new EggwarsMenuButton[0])
        );
    }
}