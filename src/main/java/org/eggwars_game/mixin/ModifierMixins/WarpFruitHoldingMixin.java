package org.eggwars_game.mixin.ModifierMixins;

import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.Utils.NBTUtils;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ChorusWarp.ChorusWarp;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.ChorusWarpEntity;
import org.eggwars_game.eggwars_mod.modThings.Items.ModifierItems.WarpFruitItem;
import org.eggwars_game.network.ServerNetworkSender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class WarpFruitHoldingMixin {

    @Unique
    private UUID eggwars$previousWarpId = null;

    @Unique
    private static final String LINK_ID = "LinkID";

    @Inject(
            method = "onUpdateSelectedSlot",
            at = @At("TAIL")
    )
    private void eggwars$onHotbarSlotChanged(
            UpdateSelectedSlotC2SPacket packet,
            CallbackInfo ci
    ) {
        ServerPlayerEntity player =
                ((ServerPlayNetworkHandler) (Object) this).getPlayer();

        eggwars$checkHeldWarpFruit(player);
    }

    @Inject(
            method = "onPlayerAction",
            at = @At("TAIL")
    )
    private void eggwars$onPlayerAction(
            PlayerActionC2SPacket packet,
            CallbackInfo ci
    ) {
        if (packet.getAction() !=
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
            return;
        }

        ServerPlayerEntity player =
                ((ServerPlayNetworkHandler) (Object) this).getPlayer();

        eggwars$checkHeldWarpFruit(player);
    }

    @Unique
    private void eggwars$checkHeldWarpFruit(ServerPlayerEntity player) {

        EggwarsPlayer eggwarsPlayer = Eggwars.getEggwarsPlayer(player);

        if (eggwarsPlayer == null) {
            eggwars$stopPreviousWarp(null);
            return;
        }

        ItemStack mainHand = player.getMainHandStack();
        ItemStack offHand = player.getOffHandStack();

        ItemStack stack = ItemStack.EMPTY;

        if (mainHand.getItem() instanceof WarpFruitItem
                && NBTUtils.has(mainHand, LINK_ID)) {
            stack = mainHand;
        } else if (offHand.getItem() instanceof WarpFruitItem
                && NBTUtils.has(offHand, LINK_ID)) {
            stack = offHand;
        }

        UUID currentWarpId = null;

        if (!stack.isEmpty()) {
            String id = NBTUtils.getString(stack, LINK_ID);

            if (id != null) {
                try {
                    currentWarpId = UUID.fromString(id);
                } catch (IllegalArgumentException ignored) {
                    currentWarpId = null;
                }
            }
        }

        if (java.util.Objects.equals(
                eggwars$previousWarpId,
                currentWarpId
        )) {
            return;
        }

        eggwars$stopPreviousWarp(eggwarsPlayer);

        EggwarsMatch match = eggwarsPlayer.getMatch();

        ChorusWarpEntity warpEntity = null;

        if (match != null) {
            Modifier modifier = match.modManager.getModifier(currentWarpId);

            if (modifier instanceof ChorusWarp chorusWarp) {
                warpEntity = chorusWarp.getWarpEntity();
            }
        }

        if (warpEntity != null) {
            warpEntity.setHeldBy(player.getUuid(), true);
        }

        eggwars$previousWarpId = currentWarpId;
    }

    @Unique
    private void eggwars$stopPreviousWarp(EggwarsPlayer eggwarsPlayer) {
        if (eggwars$previousWarpId == null) return;

        EggwarsMatch match = eggwarsPlayer.getMatch();

        if (match != null) {
            Modifier modifier = match.modManager.getModifier(eggwars$previousWarpId);

            if (modifier instanceof ChorusWarp chorusWarp) {
                ChorusWarpEntity warpEntity = chorusWarp.getWarpEntity();

                if (warpEntity != null) {
                    warpEntity.setHeldBy(eggwarsPlayer.getServerPlayer().getUuid(), false);
                }
            }
        }

        eggwars$previousWarpId = null;
    }
}