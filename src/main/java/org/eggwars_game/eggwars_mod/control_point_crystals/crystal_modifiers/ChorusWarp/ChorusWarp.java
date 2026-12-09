package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ChorusWarp;

import lombok.Getter;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.ChorusWarpEntity;
import org.eggwars_game.network.S2CPayloads.RevealEntityPayload;
import org.eggwars_game.network.ServerNetworkSender;

import java.util.List;
import java.util.UUID;


public class ChorusWarp extends Modifier {

    @Getter private ChorusWarpEntity warpEntity;

    @Override
    public void tick() {
        // does nothing
        tickReveal();
    }

    @Override public List<? extends Enum<?>> getAvailableModes() {return List.of(Mode.values());}
    @Override public Enum<?> getCurrentMode() {
        return mode;
    }
    @Override public void setMode(Enum<?> mode) {
        this.mode = (Mode) mode;
    }

    public enum Mode {
        WARP,
        REVEAL
    }

    private Mode mode = Mode.WARP;

    private UUID revealId;

    private int revealTicksRemaining;
    private int revealUpdateTimer;
    @Getter private int REVEAL_UPDATE_INTERVAL = 5;
    @Getter private int REVEAL_DURATION = 60; // 3 seconds


    @Override public int getMaxLevel() {
        return 5;
    }



    // MODIFIER DATA

    @Getter private float range = 15;
    @Getter private float reveal_range = 30;


    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.warpManager.addModifier(() -> this, getPosition());

        warpEntity = (ChorusWarpEntity) spawnModifierEntity();
        warpEntity.setAnchor(position);
    }
    public ChorusWarp(BlockPos position,  EggwarsPlayer player) {
        super(position, modifiers.mods.ChorusWarp,  player);
    }

    // WARP
    public void warp(
            EggwarsPlayer player
    ) {

        BlockPos destination = position;
        ServerPlayerEntity serverPlayer = player.getServerPlayer();
        if (!canWarp(serverPlayer)) {
            serverPlayer.sendMessage(Text.literal("warp obstructed !"));
        }
        
        ServerWorld world = serverPlayer.getServerWorld();

        double x = destination.getX() + 0.5;
        double y = destination.getY() + 1.0;
        double z = destination.getZ() + 0.5;

        serverPlayer.teleport(
                world,
                x,
                y,
                z,
                serverPlayer.getYaw(),
                serverPlayer.getPitch()
        );
    }

    //* WARP OBSTRUCTION CHECK
    public boolean canWarp(
            ServerPlayerEntity player
    ) {

        ServerWorld world = player.getServerWorld();
        BlockPos destination = position;

        BlockPos oneAbove = destination.up();
        BlockPos twoAbove = destination.up(2);

        return world.getBlockState(oneAbove).isAir()
                && world.getBlockState(twoAbove).isAir();
    }



    public void reveal(EggwarsPlayer player) {
        if (!inRange(player)) return;

        stopReveal();

        revealId = UUID.randomUUID();
        revealTicksRemaining = REVEAL_DURATION;
        revealUpdateTimer = 0;

        sendRevealUpdates();
    }


    public void tickReveal() {
        if (revealId == null) return;

        if (--revealTicksRemaining <= 0) {
            stopReveal();
            return;
        }

        if (++revealUpdateTimer >= REVEAL_UPDATE_INTERVAL) {
            revealUpdateTimer = 0;
            sendRevealUpdates();
        }
    }


    public void stopReveal() {
        if (revealId == null) return;

        UUID oldRevealId = revealId;

        for (EggwarsEntity entity : match.getEntities().values()) {
            if (!(entity instanceof EggwarsPlayer teammate)) continue;
            if (teammate.getTeam() != team) continue;

            ServerPlayerEntity serverPlayer = teammate.getServerPlayer();
            if (serverPlayer == null) continue;

            ServerNetworkSender.sendStopReveal(serverPlayer, oldRevealId);
        }

        revealId = null;
        revealTicksRemaining = 0;
        revealUpdateTimer = 0;
    }


    private void sendRevealUpdates() {
        if (revealId == null) return;

        for (EggwarsEntity target : match.getEntities().values()) {
            if (target.getTeam() == team) continue;

            Entity entity = target.getEntity();

            if (entity == null || entity.isRemoved()) continue;

            EggwarsTeam targetTeam = target.getTeam();

            int color = targetTeam == null
                    ? 0xD3D3D3
                    : targetTeam.getColor().getColorValue();

            RevealEntityPayload payload = new RevealEntityPayload(
                    revealId,
                    entity.getUuid(),
                    (float) entity.getX(),
                    (float) entity.getY(),
                    (float) entity.getZ(),
                    color
            );

            for (EggwarsEntity teammateEntity : match.getEntities().values()) {
                if (!(teammateEntity instanceof EggwarsPlayer teammate)) continue;
                if (teammate.getTeam() != team) continue;

                ServerPlayerEntity serverPlayer = teammate.getServerPlayer();
                if (serverPlayer == null) continue;

                ServerNetworkSender.sendRevealEntity(serverPlayer, payload);
            }
        }
    }

    public void useModifier(EggwarsPlayer player) {


        if (!inRange(player)) return;
        if (mode == Mode.WARP) {
            warp(player);
        }
        if (mode == Mode.REVEAL) {
            reveal(player);
        }
    }


    public boolean inRange(EggwarsPlayer player) {
        return (position.getSquaredDistance(player.getServerPlayer().getPos()) <= range * range);
    }



}








