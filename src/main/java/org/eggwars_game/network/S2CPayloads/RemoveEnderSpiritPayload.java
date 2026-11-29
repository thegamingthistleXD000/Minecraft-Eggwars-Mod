package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record RemoveEnderSpiritPayload(
        UUID spiritId
) implements CustomPayload {

    public static final Id<RemoveEnderSpiritPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "remove_ender_spirit"));

    public static final PacketCodec<RegistryByteBuf, RemoveEnderSpiritPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, RemoveEnderSpiritPayload::spiritId,
                    RemoveEnderSpiritPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}