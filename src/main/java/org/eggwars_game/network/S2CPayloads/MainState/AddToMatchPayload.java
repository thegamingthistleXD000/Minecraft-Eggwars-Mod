package org.eggwars_game.network.S2CPayloads.MainState;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record AddToMatchPayload(
        UUID matchId
) implements CustomPayload {

    public static final Id<AddToMatchPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "add_to_match"));

    public static final PacketCodec<RegistryByteBuf, AddToMatchPayload> CODEC =
            AddMatchPayload.CODEC.xmap(
                    payload -> new AddToMatchPayload(payload.matchId()),
                    payload -> new AddMatchPayload(payload.matchId(), "")
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}