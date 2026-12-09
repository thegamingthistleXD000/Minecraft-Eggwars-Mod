package org.eggwars_game.mixin.EndCrystalMixins;

import net.minecraft.block.BlockState;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.control_point_crystals.SpecialSpots.*;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.IndestructibleCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.ModifierCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.ResourceCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.SpawnCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;
import java.util.Set;

@Mixin(EndCrystalItem.class)
    public class EndCrystalPlacementMixin {

    @Inject(
            method = "useOnBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z",
                    shift = At.Shift.AFTER
            ),
            locals = LocalCapture.CAPTURE_FAILHARD
    )
    private void eggwars$crystalPlaced(
            ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir, World world, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, double d, double e, double f, List list, EndCrystalEntity endCrystalEntity
    ) {

        if (!(context.getPlayer() instanceof ServerPlayerEntity player)) {
            return;
        }

        if (!player.getCommandTags().contains("eggwars")) {
            player.sendMessage(Text.literal("no eggwars tag"), false);
            return;
        }

        EggwarsMatch match = Eggwars.getMatch(player);

        if (match == null) {
            return;
        }

        var blockSpots = match.getSpots(blockPos2);

// Find the control spot
        ControlSpot controlSpot = blockSpots.stream()
                .filter(ControlSpot.class::isInstance)
                .map(ControlSpot.class::cast)
                .findFirst()
                .orElse(null);

        if (controlSpot == null) {
            player.sendMessage(Text.literal("not special spot!"), false);
            return;
        }

        EggwarsTeam team = Eggwars.getEggwarsPlayer(player).getTeam();

        ControlCrystal controlcrystal = (ControlCrystal) match.addControlEntity(
                endCrystalEntity,
                team,
                controlSpot.getRadius(),
                controlSpot.getHeight()
        );



        controlcrystal.addComponent(new ModifierCrystal(controlcrystal));

        player.sendMessage(Text.literal("added controlcrystal"), false);

// Resource crystal
        ResourceSpot resourceSpot = blockSpots.stream()
                .filter(ResourceSpot.class::isInstance)
                .map(ResourceSpot.class::cast)
                .findFirst()
                .orElse(null);

        if (resourceSpot != null) {
            controlcrystal.addComponent(new ResourceCrystal(controlcrystal));

            ResourceCrystal resourceCrystal =
                    controlcrystal.getComponent(ResourceCrystal.class);

            if (resourceSpot.getResources().contains(ResourceSpot.Resources.Iron)) {
                resourceCrystal.setIron_rate(2);
            }

            if (resourceSpot.getResources().contains(ResourceSpot.Resources.Gold)) {
                resourceCrystal.setGold_rate(5);
            }

            if (resourceSpot.getResources().contains(ResourceSpot.Resources.Diamond)) {
                resourceCrystal.setDiamond_rate(20);
            }

            if (resourceSpot.getResources().contains(ResourceSpot.Resources.Emerald)) {
                resourceCrystal.setEmerald_rate(30);
            }
        }

// Miscellaneous spots
        MiscSpot miscSpot = blockSpots.stream()
                .filter(MiscSpot.class::isInstance)
                .map(MiscSpot.class::cast)
                .findFirst()
                .orElse(null);

        if (miscSpot != null) {
            if (miscSpot.getSpotType() == SpecialSpot.Spots.Game) {
                controlcrystal.addComponent(
                        new IndestructibleCrystal(controlcrystal)
                );
            }
        }

// Control spot properties
        if (controlSpot.isSpawn()) {
            controlcrystal.addComponent(new SpawnCrystal(controlcrystal));
        }

    }
}