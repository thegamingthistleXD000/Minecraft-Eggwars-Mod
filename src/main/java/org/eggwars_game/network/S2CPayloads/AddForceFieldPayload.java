package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public record AddForceFieldPayload(
        BlockPos position,
        UUID teamId,
        UUID rodId
) implements CustomPayload {

    public static final Id<AddForceFieldPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "send_end_rodr"));

    public static final PacketCodec<RegistryByteBuf, AddForceFieldPayload> CODEC =
            PacketCodec.tuple(
                    BlockPos.PACKET_CODEC,
                    AddForceFieldPayload::position,
                    Uuids.PACKET_CODEC,
                    AddForceFieldPayload::teamId,
                    Uuids.PACKET_CODEC,
                    AddForceFieldPayload::rodId,
                    AddForceFieldPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}