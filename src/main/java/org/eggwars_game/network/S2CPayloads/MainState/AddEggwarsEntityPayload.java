package org.eggwars_game.network.S2CPayloads.MainState;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record AddEggwarsEntityPayload(
        UUID entityId,
        UUID teamId
) implements CustomPayload {

    public static final Id<AddEggwarsEntityPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "add_eggwars_entity"));

    public static final PacketCodec<RegistryByteBuf, AddEggwarsEntityPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, AddEggwarsEntityPayload::entityId,
                    Uuids.PACKET_CODEC, AddEggwarsEntityPayload::teamId,
                    AddEggwarsEntityPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}