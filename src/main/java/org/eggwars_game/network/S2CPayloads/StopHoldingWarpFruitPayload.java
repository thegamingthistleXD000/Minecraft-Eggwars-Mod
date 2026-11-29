package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record StopHoldingWarpFruitPayload(UUID warpID) implements CustomPayload {

    public static final Id<StopHoldingWarpFruitPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "stop_holding_warp_fruit"));

    public static final PacketCodec<RegistryByteBuf, StopHoldingWarpFruitPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    StopHoldingWarpFruitPayload::warpID,
                    StopHoldingWarpFruitPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}