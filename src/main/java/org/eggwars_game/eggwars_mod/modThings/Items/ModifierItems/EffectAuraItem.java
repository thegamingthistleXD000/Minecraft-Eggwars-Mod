package org.eggwars_game.eggwars_mod.modThings.Items.ModifierItems;

import net.minecraft.block.Block;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Blocks.ModBlocks;
import org.eggwars_game.eggwars_mod.modThings.Items.modBlockItem;

public class EffectAuraItem extends modBlockItem implements ModifierItem {

    public EffectAuraItem(Settings settings) {
        super(ModBlocks.EFFECT_AURA_BLOCK, settings);
    }

    @Override
    public Block getBlock() {
        return ModBlocks.EFFECT_AURA_BLOCK;
    }

    @Override
    public modifiers.mods getModifierType() {
        return null;
    }

    @Override
    public boolean placeBlock(ItemUsageContext context, BlockPos pos) {
        return false;
    }

    @Override
    public void onPlaced(
            ServerPlayerEntity player,
            BlockPos pos,
            ItemStack stack
    ) {
        EggwarsMatch match = Eggwars.getMatch(player);
        if (match == null) return;

        match.createEffectAura(
                pos,
                match.getEggwarsPlayer(player)
        );
    }

    @Override
    public void onControlCrystal(
            EggwarsPlayer player,
            ControlCrystal crystal,
            EndCrystalEntity crystalEntity,
            ItemStack stack
    ) {

    }
}