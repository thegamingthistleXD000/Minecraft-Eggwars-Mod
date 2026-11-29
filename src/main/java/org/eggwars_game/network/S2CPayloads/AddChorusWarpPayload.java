package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public record AddChorusWarpPayload(
        UUID warpId,
        BlockPos position,
        UUID teamId
) implements CustomPayload {

    public static final Id<AddChorusWarpPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "add_chorus_warp"));

    public static final PacketCodec<RegistryByteBuf, AddChorusWarpPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    AddChorusWarpPayload::warpId,
                    BlockPos.PACKET_CODEC,
                    AddChorusWarpPayload::position,
                    Uuids.PACKET_CODEC,
                    AddChorusWarpPayload::teamId,
                    AddChorusWarpPayload::new
            );

    @Override public Id<? extends CustomPayload> getId() {
        return ID;
    }
}