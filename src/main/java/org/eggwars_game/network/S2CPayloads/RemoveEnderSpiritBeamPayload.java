package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record RemoveEnderSpiritBeamPayload(
        UUID spiritId,
        UUID targetEntityId
) implements CustomPayload {

    public static final Id<RemoveEnderSpiritBeamPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "remove_ender_spirit_beam"));

    public static final PacketCodec<RegistryByteBuf, RemoveEnderSpiritBeamPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, RemoveEnderSpiritBeamPayload::spiritId,
                    Uuids.PACKET_CODEC, RemoveEnderSpiritBeamPayload::targetEntityId,
                    RemoveEnderSpiritBeamPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}