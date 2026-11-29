package org.eggwars_game.network.S2CPayloads.MainState;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record RemoveEggwarsEntityPayload(
        UUID entityId
) implements CustomPayload {

    public static final Id<RemoveEggwarsEntityPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "remove_eggwars_entity"));

    public static final PacketCodec<RegistryByteBuf, RemoveEggwarsEntityPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, RemoveEggwarsEntityPayload::entityId,
                    RemoveEggwarsEntityPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}