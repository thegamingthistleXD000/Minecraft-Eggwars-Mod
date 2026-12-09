package org.eggwars_game.eggwars_mod.modThings.Items.ModifierItems;

import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.Utils.NBTUtils;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.CrystalConnect.CrystalConnect;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Items.modItem;

public class CrystalConnectItem extends modItem implements ModifierItem {

    public CrystalConnectItem(Settings settings) {
        super(settings);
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
    public void onPlaced(ServerPlayerEntity player, BlockPos pos, ItemStack stack) {

    }

    @Override
    public void onControlCrystal(
            EggwarsPlayer player,
            ControlCrystal crystal,
            EndCrystalEntity crystalEntity,
            ItemStack stack
    ) {
        String firstID = NBTUtils.getString(stack, "FirstCrystal");
        String connectID = NBTUtils.getString(stack, "PendingConnect");

        EggwarsMatch match = player.getMatch();

        if (firstID == null || firstID.isEmpty()) {

            CrystalConnect connect = match.createCrystalConnect(
                    player, crystal, crystal
            );

            NBTUtils.set(stack, "FirstCrystal", crystalEntity.getUuidAsString());
            NBTUtils.set(stack, "PendingConnect", connect.getModifierID().toString());

            player.getPlayer().sendMessage(
                    Text.literal("Crystal 1 selected"),
                    false
            );

            return;
        }

        // Prevent selecting the same crystal twice.
        if (firstID.equals(crystalEntity.getUuidAsString())) {
            player.getPlayer().sendMessage(
                    Text.literal("Select a different crystal"),
                    false
            );
            return;
        }

        CrystalConnect connect = match.connectManager.getModifiers().stream()
                .filter(c -> c.getModifierID().toString().equals(connectID))
                .findFirst()
                .orElse(null);

        if (connect == null) {
            NBTUtils.remove(stack, "FirstCrystal");
            NBTUtils.remove(stack, "PendingConnect");
            return;
        }

        connect.setTo(crystal);
       

        NBTUtils.remove(stack, "FirstCrystal");
        NBTUtils.remove(stack, "PendingConnect");

        stack.decrement(1);
    }


}