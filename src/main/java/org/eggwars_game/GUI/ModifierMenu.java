package org.eggwars_game.GUI;


import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;


import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ModifierMenu {

    public static void open(ServerPlayerEntity player, Modifier modifier) {

        EggwarsMenuFactory.open(
                player,
                Text.literal(modifier.getMod().name()),
                3,

                new EggwarsMenuButton(
                        11,
                        new ItemStack(Items.EXPERIENCE_BOTTLE),
                        p -> {
                            // Level-up logic goes here
                        }
                ),

                new EggwarsMenuButton(
                        13,
                        new ItemStack(Items.COMPARATOR),
                        p -> ModifierModeMenu.open(p, modifier)
                ),


                new EggwarsMenuButton(
                        15,
                        new ItemStack(Items.BARRIER),
                        ServerPlayerEntity::closeHandledScreen
                )
        );
    }
}