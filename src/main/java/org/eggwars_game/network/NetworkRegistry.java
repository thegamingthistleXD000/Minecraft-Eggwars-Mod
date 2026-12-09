package org.eggwars_game.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.eggwars_game.network.S2CPayloads.*;
import org.eggwars_game.network.S2CPayloads.MainState.*;

public final class NetworkRegistry {

    private NetworkRegistry() {}

    public static void registerC2S() {
        // Register client-to-server payloads here.
    }


    public static void registerS2C() {
        PayloadTypeRegistry.playS2C().register(
                AddMatchPayload.ID,
                AddMatchPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemoveMatchPayload.ID,
                RemoveMatchPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                AddToMatchPayload.ID,
                AddToMatchPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemoveFromMatchPayload.ID,
                RemoveFromMatchPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                AddTeamPayload.ID,
                AddTeamPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemoveTeamPayload.ID,
                RemoveTeamPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                SetPlayerTeamPayload.ID,
                SetPlayerTeamPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                AddControlCrystalPayload.ID,
                AddControlCrystalPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemoveControlCrystalPayload.ID,
                RemoveControlCrystalPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
            RevealEntityPayload.ID,
                RevealEntityPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                StopRevealPayload.ID,
                StopRevealPayload.CODEC
        );





    }

    public static void register() {
        registerC2S();
        registerS2C();
    }
}
