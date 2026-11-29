package org.eggwars_game.network.S2CPayloads;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public record AddPearlBarrierPayload(
        UUID id,
        UUID crystalId,
        UUID teamId,
        float size
) implements CustomPayload {

    public static final Id<AddPearlBarrierPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "add_pearl_barrier"));

    public static final PacketCodec<RegistryByteBuf, AddPearlBarrierPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, AddPearlBarrierPayload::id,
                    Uuids.PACKET_CODEC, AddPearlBarrierPayload::crystalId,
                    Uuids.PACKET_CODEC, AddPearlBarrierPayload::teamId,
                    PacketCodecs.FLOAT, AddPearlBarrierPayload::size,
                    AddPearlBarrierPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}