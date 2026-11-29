package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record RemovePearlBarrierPayload(UUID id)
        implements CustomPayload {

    public static final Id<RemovePearlBarrierPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "remove_pearl_barrier"));

    public static final PacketCodec<RegistryByteBuf, RemovePearlBarrierPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    RemovePearlBarrierPayload::id,
                    RemovePearlBarrierPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}