package org.eggwars_game.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.network.S2CPayloads.*;
import org.eggwars_game.network.S2CPayloads.MainState.*;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class ServerNetworkSender {

    private ServerNetworkSender() {
    }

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

    public static void sendRevealEntity(
            ServerPlayerEntity player,
            RevealEntityPayload payload
    ) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendStopReveal(
            ServerPlayerEntity player,
            UUID revealId
    ) {
        ServerPlayNetworking.send(player, new StopRevealPayload(revealId));
    }






}


