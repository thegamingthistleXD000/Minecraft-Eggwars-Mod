package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ChorusWarp;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;

import java.util.List;


public class ChorusWarp extends Modifier {

    @Override
    public void tick() {
        // does nothing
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




    @Override public int getMaxLevel() {
        return 5;
    }

    private static final int REVEAL_DURATION = 60; // 3 seconds


    // MODIFIER DATA

    private float range = 15;
    private float revealrange = 30;


    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.warpManager.addModifier(() -> this, getPosition());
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

    public void reveal(
            EggwarsPlayer player
    ) {


        ServerPlayerEntity serverPlayer = player.getServerPlayer();
        ServerWorld world = serverPlayer.getServerWorld();
        Vec3d center = Vec3d.ofCenter(position);

        List<ServerPlayerEntity> players =
                world.getPlayers(
                        p -> p != serverPlayer
                                && !p.isSpectator()
                                && p.squaredDistanceTo(center)
                                <= revealrange*revealrange
                );

        // Reveal enemies.
        Team playerTeam = serverPlayer.getScoreboardTeam();

        for (ServerPlayerEntity target : players) {
            Team targetTeam = target.getScoreboardTeam();
            assert playerTeam != null;
            if (!playerTeam.equals(targetTeam)) {

                target.addStatusEffect(
                        new StatusEffectInstance(
                                StatusEffects.GLOWING,
                                REVEAL_DURATION,
                                0,
                                false,
                                false,
                                true
                        )
                );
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








