package org.eggwars_game.eggwars.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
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
                AddCrystalRayPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleAddCrystalRay(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveCrystalRayPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleRemoveCrystalRay(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddPearlBarrierPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleAddPearlBarrier(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemovePearlBarrierPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleRemovePearlBarrier(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddForceFieldPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleAddForceField(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveForceFieldPayload.ID,
                (payload, context) ->
                        context.client().execute(() ->
                                ClientNetworkHandler.handleRemoveForceField(payload)
                        )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddChorusWarpPayload.ID,
                (payload, context) -> {
                    context.client().execute(() ->
                            ClientNetworkHandler.handleAddChorusWarp(payload)
                    );
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveChorusWarpPayload.ID,
                (payload, context) -> {
                    context.client().execute(() ->
                            ClientNetworkHandler.handleRemoveChorusWarp(payload)
                    );
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(
                HoldingWarpFruitPayload.ID,
                (payload, context) -> {
                    context.client().execute(() ->
                            ClientNetworkHandler.handleHoldingWarpFruit(payload)
                    );
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(
                StopHoldingWarpFruitPayload.ID,
                (payload, context) -> {
                    context.client().execute(() ->
                            ClientNetworkHandler.handleStopHoldingWarpFruit(payload)
                    );
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddEnderSpiritPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> ClientNetworkHandler.handleAddEnderSpirit(payload)
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveEnderSpiritPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> ClientNetworkHandler.handleRemoveEnderSpirit(payload)
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                AddEnderSpiritBeamPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> ClientNetworkHandler.handleAddEnderSpiritBeam(payload)
                )
        );

        ClientPlayNetworking.registerGlobalReceiver(
                RemoveEnderSpiritBeamPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> ClientNetworkHandler.handleRemoveEnderSpiritBeam(payload)
                )
        );




    }






}