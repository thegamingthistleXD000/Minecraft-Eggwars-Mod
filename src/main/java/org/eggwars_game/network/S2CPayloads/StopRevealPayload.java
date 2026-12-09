package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record StopRevealPayload(UUID revealId) implements CustomPayload {

    public static final Id<StopRevealPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "stop_reveal"));

    public static final PacketCodec<RegistryByteBuf, StopRevealPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING.xmap(UUID::fromString, UUID::toString),
                    StopRevealPayload::revealId,
                    StopRevealPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}