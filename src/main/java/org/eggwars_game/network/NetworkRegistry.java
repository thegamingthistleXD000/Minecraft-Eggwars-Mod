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
                AddCrystalRayPayload.ID,
                AddCrystalRayPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemoveCrystalRayPayload.ID,
                RemoveCrystalRayPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                AddPearlBarrierPayload.ID,
                AddPearlBarrierPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemovePearlBarrierPayload.ID,
                RemovePearlBarrierPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                AddForceFieldPayload.ID,
                AddForceFieldPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemoveForceFieldPayload.ID,
                RemoveForceFieldPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                AddChorusWarpPayload.ID,
                AddChorusWarpPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                RemoveChorusWarpPayload.ID,
                RemoveChorusWarpPayload.CODEC
        );


        PayloadTypeRegistry.playS2C().register(
                HoldingWarpFruitPayload.ID,
                HoldingWarpFruitPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                StopHoldingWarpFruitPayload.ID,
                StopHoldingWarpFruitPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(AddEnderSpiritPayload.ID, AddEnderSpiritPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RemoveEnderSpiritPayload.ID, RemoveEnderSpiritPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AddEnderSpiritBeamPayload.ID, AddEnderSpiritBeamPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RemoveEnderSpiritBeamPayload.ID, RemoveEnderSpiritBeamPayload.CODEC);

    }

    public static void register() {
        registerC2S();
        registerS2C();
    }
}
