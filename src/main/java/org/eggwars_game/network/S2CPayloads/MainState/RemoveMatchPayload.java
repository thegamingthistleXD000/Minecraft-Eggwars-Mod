package org.eggwars_game.network.S2CPayloads.MainState;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record RemoveMatchPayload(
        UUID matchId
) implements CustomPayload {

    public static final Id<RemoveMatchPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "remove_match"));

    public static final PacketCodec<RegistryByteBuf, RemoveMatchPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    RemoveMatchPayload::matchId,
                    RemoveMatchPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}