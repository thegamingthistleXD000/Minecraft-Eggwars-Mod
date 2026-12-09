package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record RevealEntityPayload(
        UUID revealId,
        UUID entityUuid,
        float x,
        float y,
        float z,
        int color
) implements CustomPayload {

    public static final Id<RevealEntityPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "reveal_entity"));

    public static final PacketCodec<RegistryByteBuf, RevealEntityPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    RevealEntityPayload::revealId,
                    Uuids.PACKET_CODEC,
                    RevealEntityPayload::entityUuid,
                    PacketCodecs.FLOAT,
                    RevealEntityPayload::x,
                    PacketCodecs.FLOAT,
                    RevealEntityPayload::y,
                    PacketCodecs.FLOAT,
                    RevealEntityPayload::z,
                    PacketCodecs.INTEGER,
                    RevealEntityPayload::color,
                    RevealEntityPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}