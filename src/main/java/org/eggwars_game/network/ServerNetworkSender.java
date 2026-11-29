package org.eggwars_game.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EnderSpirit.EnderSpirit;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.PearlBarrier.PearlBarrier;
import org.eggwars_game.network.S2CPayloads.*;
import org.eggwars_game.network.S2CPayloads.MainState.*;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class ServerNetworkSender {

    private ServerNetworkSender() {}

    public static void sendAddMatch(
            ServerPlayerEntity player,
            EggwarsMatch match
    ) {
        ServerPlayNetworking.send(
                player,
                new AddMatchPayload(
                        match.getMatchID(),
                        match.getName()
                )
        );
    }

    public static void sendRemoveMatch(
            ServerPlayerEntity player,
            UUID matchId
    ) {
        ServerPlayNetworking.send(
                player,
                new RemoveMatchPayload(matchId)
        );
    }

    public static void sendAddToMatch(
            ServerPlayerEntity player,
            EggwarsMatch match
    ) {
        ServerPlayNetworking.send(
                player,
                new AddToMatchPayload(match.getMatchID())
        );

        sendAllTeams(player, match);
    }

    public static void sendRemoveFromMatch(EggwarsPlayer eggwarsPlayer) {

        ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
        ServerPlayNetworking.send(
                player,
                new RemoveFromMatchPayload()
        );
    }
    
    public static void sendAllTeams(
            ServerPlayerEntity player,
            EggwarsMatch match
    ) {
        for (EggwarsTeam team : match.getTeams()) {
            ServerPlayNetworking.send(
                    player,
                    new AddTeamPayload(
                            team.getId(),
                            team.getDisplayName().getString(),
                            team.getColor().getName()
                    )
            );
        }
    }

    public static void sendAddTeam(
            EggwarsMatch match,
            EggwarsTeam team
    ) {
        AddTeamPayload payload = new AddTeamPayload(
                team.getId(),
                team.getDisplayName().getString(),
                team.getColor().getName()
        );

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendRemoveTeam(
            EggwarsMatch match,
            EggwarsTeam team
    ) {
        RemoveTeamPayload payload = new RemoveTeamPayload(team.getId());

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendPlayerTeam(
            Collection<ServerPlayerEntity> players,
            UUID playerId,
            UUID teamId
    ) {
        SetPlayerTeamPayload payload =
                new SetPlayerTeamPayload(playerId, teamId);

        for (ServerPlayerEntity player : players) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendAddCrystalRay(
            EggwarsMatch match,
            UUID connectionId,
            ControlCrystal from,
            ControlCrystal to
    ) {

        AddCrystalRayPayload payload = new AddCrystalRayPayload(
                connectionId,
                from.getEndCrystal().getUuid(),
                to.getEndCrystal().getUuid()
        );

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendRemoveCrystalRay(
            EggwarsMatch match,
            UUID connectionId
    ) {

        RemoveCrystalRayPayload payload =
                new RemoveCrystalRayPayload(connectionId);

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendAddControlCrystal(
            List<EggwarsPlayer> players,
            ControlCrystal crystal,
            EggwarsTeam team
    ) {
        AddControlCrystalPayload payload = new AddControlCrystalPayload(
                crystal.getEndCrystal().getUuid(),
                crystal.getPosition(),
                team.getId()
        );

        for (EggwarsPlayer eggwarsPlayer : players) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendRemoveControlCrystal(
            List<EggwarsPlayer> players,
            ControlCrystal crystal
    ) {

        System.out.println("sending remove control crystal");
        RemoveControlCrystalPayload payload =
                new RemoveControlCrystalPayload(crystal.getEndCrystal().getUuid());

        for (EggwarsPlayer eggwarsPlayer : players) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendAddPearlBarrier(
            EggwarsMatch match,
            PearlBarrier barrier,
            ControlCrystal crystal
    ) {

        AddPearlBarrierPayload payload = new AddPearlBarrierPayload(
                barrier.getModifierID(),
                crystal.getEndCrystal().getUuid(),
                crystal.getTeam().getId(),
                1

        );


        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendRemovePearlBarrier(
            EggwarsMatch match,
            UUID barrierId
    ) {
        RemovePearlBarrierPayload payload =
                new RemovePearlBarrierPayload(barrierId);

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendAddForceField(
            EggwarsMatch match,
            BlockPos position,
            EggwarsTeam team,
            UUID rodId
    ) {
        AddForceFieldPayload payload =
                new AddForceFieldPayload(position, team.getId(), rodId);

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendRemoveForceField(
            EggwarsMatch match,
            UUID id
    ) {
        RemoveForceFieldPayload payload = new RemoveForceFieldPayload(id);

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }


    public static void sendAddChorusWarp(
            EggwarsMatch match,
            BlockPos position,
            EggwarsTeam team,
            UUID warpId
    ) {
        AddChorusWarpPayload payload =
                new AddChorusWarpPayload(warpId, position, team.getId());

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
            if (eggwarsPlayer.getTeam() == null) return;
            if(eggwarsPlayer.getTeam() != team ) return;
            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendRemoveChorusWarp(
            EggwarsMatch match,
            UUID warpId
    ) {
        RemoveChorusWarpPayload payload =
                new RemoveChorusWarpPayload(warpId);

        for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {

            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);
        }
    }


    public static void sendStopHoldingWarpFruit(EggwarsPlayer eggwarsPlayer, UUID warpId) {
        StopHoldingWarpFruitPayload payload =
                new StopHoldingWarpFruitPayload(warpId);


            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);

    }

    public static void sendHoldingWarpFruit(
            EggwarsPlayer eggwarsPlayer,
            UUID warpId
    ) {
        HoldingWarpFruitPayload payload =
                new HoldingWarpFruitPayload(warpId);

            ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
            ServerPlayNetworking.send(player, payload);

    }


        // ENDER SPIRIT

        public static void sendAddEnderSpirit(
                ServerPlayerEntity player,
                EnderSpirit spirit
        ) {
            ServerPlayNetworking.send(
                    player,
                    new AddEnderSpiritPayload(
                            spirit.getModifierID(),
                            spirit.getControlCrystal().getEndCrystal().getUuid(),
                            spirit.getCurrentMode().ordinal()
                    )
            );
        }

        public static void sendAddEnderSpirit(
                EggwarsMatch match,
                EnderSpirit spirit
        ) {
            for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
                ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
                sendAddEnderSpirit(player, spirit);
            }
        }

        public static void sendRemoveEnderSpirit(
                ServerPlayerEntity player,
                UUID spiritId
        ) {
            ServerPlayNetworking.send(
                    player,
                    new RemoveEnderSpiritPayload(spiritId)
            );
        }

        public static void sendRemoveEnderSpirit(
                EggwarsMatch match,
                UUID spiritId
        ) {
            for (EggwarsPlayer eggwarsPlayer : match.getPlayers()) {
                ServerPlayerEntity player = eggwarsPlayer.getServerPlayer();
                sendRemoveEnderSpirit(player, spiritId);
            }
        }
    }


