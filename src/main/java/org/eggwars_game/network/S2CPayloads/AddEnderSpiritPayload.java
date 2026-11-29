package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record AddEnderSpiritPayload(
        UUID spiritId,
        UUID crystalEntityId,
        int mode
) implements CustomPayload {

    public static final Id<AddEnderSpiritPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "add_ender_spirit"));

    public static final PacketCodec<RegistryByteBuf, AddEnderSpiritPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, AddEnderSpiritPayload::spiritId,
                    Uuids.PACKET_CODEC, AddEnderSpiritPayload::crystalEntityId,
                    PacketCodecs.VAR_INT, AddEnderSpiritPayload::mode,
                    AddEnderSpiritPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}