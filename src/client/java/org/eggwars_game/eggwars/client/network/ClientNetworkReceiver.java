package org.eggwars_game.eggwars.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.eggwars_game.eggwars.client.Gameplay.ClientRevealManager;
import org.eggwars_game.network.S2CPayloads.*;
import org.eggwars_game.network.S2CPayloads.MainState.*;

public class ClientNetworkReceiver {
    
    private ClientNetworkReceiver() {}

    public static void register() {

        ClientPlayNetworking.registerGlobalReceiver(
                AddMatchPayload.ID,
                (payload, context) -> context.client().execute(() ->
                        ClientNetworkHandler.handleAddMatch(payload)
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveMatchPayload.ID,
                (payload, context) -> context.client().execute(() ->
                        ClientNetworkHandler.handleRemoveMatch(payload)
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddToMatchPayload.ID,
                (payload, context) -> context.client().execute(() ->
                        ClientNetworkHandler.handleAddToMatch(payload)
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveFromMatchPayload.ID,
                (payload, context) ->
                        context.client().execute(
                                ClientNetworkHandler::handleRemoveSelfFromMatch
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddTeamPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleAddTeam(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveTeamPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleRemoveTeam(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                SetPlayerTeamPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleSetPlayerTeam(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddControlCrystalPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleAddControlCrystal(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveControlCrystalPayload.ID,
                (payload, context) -> {
                    context.client().execute(() -> {
                        ClientNetworkHandler.handleRemoveControlCrystal(payload);
                    });
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RevealEntityPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientRevealManager.update(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                StopRevealPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientRevealManager.stop(payload.revealId())
                        )
        );





    }

}