package org.eggwars_game.eggwars.client.network;

import net.minecraft.util.Formatting;
import org.eggwars_game.eggwars.client.EggwarsClient;
import org.eggwars_game.eggwars.client.Gameplay.*;
import org.eggwars_game.network.S2CPayloads.*;
import org.eggwars_game.network.S2CPayloads.MainState.*;

public class ClientNetworkHandler {

    private ClientNetworkHandler() {
    }

    public static void handleAddMatch(AddMatchPayload payload) {
        ClientEggwarsMatch match = new ClientEggwarsMatch(payload.name(), payload.matchId());
        EggwarsClient.addMatch(
                match
        );
    }

    public static void handleRemoveMatch(RemoveMatchPayload payload) {
        EggwarsClient.removeMatch(payload.matchId());
        if (EggwarsClient.getMatch().getId() == payload.matchId()) {
            handleRemoveSelfFromMatch();
        }
    }


    public static void handleAddToMatch(AddToMatchPayload payload) {

        EggwarsClient.setMatch(EggwarsClient.getMatch(payload.matchId()));
        EggwarsClient.setPlayer();
    }

    public static void handleRemoveSelfFromMatch() {
        EggwarsClient.deletePlayer();

        System.out.println("Removed local player from match");
    }

    public static void handleAddTeam(AddTeamPayload payload) {


        if (EggwarsClient.getMatch() == null) return;

        Formatting colour = Formatting.byName(payload.colour());

        if (colour == null) {
            System.err.println("Invalid team colour: " + payload.colour());
            return;
        }

        ClientEggwarsTeam team = new ClientEggwarsTeam(
                EggwarsClient.getMatch(),
                colour,
                payload.name(),
                payload.id()
        );

        EggwarsClient.getMatch().addTeam(team);

        System.out.println("Received team: " + payload.name());
    }

    public static void handleRemoveTeam(RemoveTeamPayload payload) {


        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().removeTeam(payload.id());

        System.out.println("Removed team: " + payload.id());
    }

    public static void handleSetPlayerTeam(SetPlayerTeamPayload payload) {

        if (EggwarsClient.getMatch() == null) return;

        ClientEggwarsTeam team = null;

        for (ClientEggwarsTeam clientTeam : EggwarsClient.getMatch().getTeams()) {
            if (clientTeam.id() == payload.teamId()) {
                team = clientTeam;
                break;
            }
        }

        if (team == null) {
            System.err.println("Unknown team: " + payload.teamId());
            return;
        }

        ClientEggwarsPlayer player = EggwarsClient.getPlayer();

        if (player != null) {
            player.setTeam(team);
        }
    }

    public static void handleAddCrystalRay(AddCrystalRayPayload payload) {

        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().addCrystalRay(
                new ClientCrystalRay(
                        payload.connectionId(),
                        payload.fromCrystalId(),
                        payload.toCrystalId()
                )
        );
    }

    public static void handleRemoveCrystalRay(RemoveCrystalRayPayload payload) {

        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().removeCrystalRay(payload.connectionId());
    }


    public static void handleAddControlCrystal(AddControlCrystalPayload payload) {

        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().addControlCrystal(
                new ClientControlCrystal(
                        payload.id(),
                        payload.position(),
                        payload.teamId())
        )
        ;
    }

    public static void handleRemoveControlCrystal(RemoveControlCrystalPayload payload) {

        System.out.println("remove crystal packet rcvd");
        ClientEggwarsMatch match = EggwarsClient.getMatch();
        if (match == null) {
            System.err.println("Unknown match cc: " + payload.id());
            return;
        }

        match.removeControlCrystal(payload.id());

        System.out.println("REMOVE CRYSTAL: " + payload.id());
        System.out.println("BEFORE: " + match.getControlCrystals());

        match.removeControlCrystal(payload.id());

        System.out.println("AFTER: " + match.getControlCrystals());
    }


    public static void handleAddPearlBarrier(AddPearlBarrierPayload payload) {


        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().addPearlBarrier(
                new ClientPearlBarrier(
                        payload.id(),
                        payload.crystalId(),
                        payload.teamId(),
                        payload.size()
                )
        );
    }

    public static void handleRemovePearlBarrier(RemovePearlBarrierPayload payload) {

        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().removePearlBarrier(payload.id());
    }

    public static void handleAddForceField(AddForceFieldPayload payload) {

        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().addEndRod(
                new ClientEndRod(
                        payload.position(),
                        payload.teamId(),
                        payload.rodId()
                )
        );
    }

    public static void handleRemoveForceField(RemoveForceFieldPayload payload) {

        if (EggwarsClient.getMatch() == null) return;

        EggwarsClient.getMatch().removeEndRod(payload.rodID());
    }

    public static void handleAddChorusWarp(AddChorusWarpPayload payload) {
        EggwarsClient.getMatch().addChorusWarp(
                new ClientChorusWarp(
                        payload.warpId(),
                        payload.position(),
                        payload.teamId()
                )
        );


    }

    public static void handleRemoveChorusWarp(RemoveChorusWarpPayload payload) {
        EggwarsClient.getMatch().removeChorusWarp(
                payload.warpId()
        );
    }

    public static void handleHoldingWarpFruit(
            HoldingWarpFruitPayload payload
    ) {
        if (EggwarsClient.getPlayer() == null) {
            System.out.println("Player for holding not found");
            return;
        }
        EggwarsClient.getPlayer().addHighlightedChorusWarp(
                payload.warpId()
        );
    }

    public static void handleStopHoldingWarpFruit(
            StopHoldingWarpFruitPayload payload
    ) {
        EggwarsClient.getPlayer().removeHighlightedChorusWarp(payload.warpID());
    }

    public static void handleAddEnderSpirit(AddEnderSpiritPayload payload) {
        EggwarsClient.getMatch().addEnderSpirit(
                new ClientEnderSpirit(
                        payload.spiritId(),
                        payload.crystalEntityId(),
                        payload.mode()
                )
        );
    }

    public static void handleRemoveEnderSpirit(RemoveEnderSpiritPayload payload) {
        EggwarsClient.getMatch().removeEnderSpirit(
                payload.spiritId()
        );
    }

    public static void handleAddEnderSpiritBeam(AddEnderSpiritBeamPayload payload) {
        EggwarsClient.getMatch().addEnderSpiritBeam(
                new ClientEnderSpiritBeam(
                        payload.spiritId(),
                        payload.targetEntityId()
                )
        );
    }

    public static void handleRemoveEnderSpiritBeam(RemoveEnderSpiritBeamPayload payload) {
        EggwarsClient.getMatch().removeEnderSpiritBeam(
                payload.spiritId(),
                payload.targetEntityId()
        );
    }
}




