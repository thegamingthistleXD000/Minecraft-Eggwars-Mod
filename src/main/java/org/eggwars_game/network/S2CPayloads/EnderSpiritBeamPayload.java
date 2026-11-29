package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record EnderSpiritBeamPayload(
        UUID modifierId,
        UUID crystalEntityId,
        UUID targetEntityId,
        int mode,
        boolean active
) implements CustomPayload {

    public static final Id<EnderSpiritBeamPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "ender_spirit_beam"));

    public static final PacketCodec<RegistryByteBuf, EnderSpiritBeamPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    EnderSpiritBeamPayload::modifierId,
                    Uuids.PACKET_CODEC,
                    EnderSpiritBeamPayload::crystalEntityId,
                    Uuids.PACKET_CODEC,
                    EnderSpiritBeamPayload::targetEntityId,
                    PacketCodecs.VAR_INT,
                    EnderSpiritBeamPayload::mode,
                    PacketCodecs.BOOL,
                    EnderSpiritBeamPayload::active,
                    EnderSpiritBeamPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}