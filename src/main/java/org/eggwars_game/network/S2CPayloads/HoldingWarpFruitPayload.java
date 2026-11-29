package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;



public record HoldingWarpFruitPayload(
        UUID warpId
) implements CustomPayload {

    public static final Id<HoldingWarpFruitPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "holding_warp_fruit"));

    public static final PacketCodec<RegistryByteBuf, HoldingWarpFruitPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    HoldingWarpFruitPayload::warpId,
                    HoldingWarpFruitPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}