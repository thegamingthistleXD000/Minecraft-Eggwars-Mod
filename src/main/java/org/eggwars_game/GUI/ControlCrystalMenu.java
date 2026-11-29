package org.eggwars_game.GUI;

import org.eggwars_game.GUI.ModifierMenu;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.ResourceCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;


import java.util.ArrayList;
import java.util.List;

public class ControlCrystalMenu {

    public static void open(ServerPlayerEntity player, ControlCrystal crystal) {

        player.sendMessage(Text.literal("opened controlcrystal menu"));

        List<EggwarsMenuButton> buttons = new ArrayList<>();

        // LEFT: Resource generation
        ResourceCrystal resources =
                crystal.getComponent(ResourceCrystal.class);

        if (resources != null) {

            buttons.add(new EggwarsMenuButton(
                    1,
                    createRateItem(
                            Items.IRON_INGOT,
                            "Iron",
                            resources.getIron_rate()
                    ),
                    p -> {}
            ));

            buttons.add(new EggwarsMenuButton(
                    3,
                    createRateItem(
                            Items.GOLD_INGOT,
                            "Gold",
                            resources.getGold_rate()
                    ),
                    p -> {}
            ));

            buttons.add(new EggwarsMenuButton(
                    5,
                    createRateItem(
                            Items.DIAMOND,
                            "Diamond",
                            resources.getDiamond_rate()
                    ),
                    p -> {}
            ));

            buttons.add(new EggwarsMenuButton(
                    7,
                    createRateItem(
                            Items.EMERALD,
                            "Emerald",
                            resources.getEmerald_rate()
                    ),
                    p -> {}
            ));
        }

        // MIDDLE: Reserved for control-zone settings

        // RIGHT: Modifiers
        List<Modifier> modifiers = crystal.getModifiers();

        int slot = 18;

        for (Modifier modifier : modifiers) {

            if (slot > 26) break;

            buttons.add(new EggwarsMenuButton(
                    slot,
                    createModifierItem(modifier),
                    p -> ModifierMenu.open(p, modifier)
            ));

            slot++;
        }

        EggwarsMenuFactory.open(
                player,
                Text.literal("Control Crystal"),
                3,
                buttons.toArray(new EggwarsMenuButton[0])
        );
    }

    private static ItemStack createRateItem(
            net.minecraft.item.Item item,
            String name,
            float rate
    ) {
        ItemStack stack = new ItemStack(item);

        stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME,
                Text.literal(name + " Generator"));

        stack.set(net.minecraft.component.DataComponentTypes.LORE,
                new net.minecraft.component.type.LoreComponent(
                        List.of(
                                Text.literal("Generation rate: " + rate + " seconds"),
                                Text.literal(rate > 0
                                        ? "Produces 1 " + name
                                        : "Disabled")
                        )
                ));

        return stack;
    }

    private static ItemStack createModifierItem(Modifier modifier) {
        ItemStack stack = new ItemStack(Items.NETHER_STAR);

        stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME,
                Text.literal(modifier.getMod().name()));

        stack.set(net.minecraft.component.DataComponentTypes.LORE,
                new net.minecraft.component.type.LoreComponent(
                        List.of(
                                Text.literal("Level: " + modifier.getLevel()),
                                Text.literal("Click to configure")
                        )
                ));

        return stack;
    }
}