package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public record AddControlCrystalPayload(
        UUID id,
        BlockPos position,
        UUID teamId
) implements CustomPayload {

    public static final Id<AddControlCrystalPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "add_control_crystal"));

    public static final PacketCodec<RegistryByteBuf, AddControlCrystalPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    AddControlCrystalPayload::id,
                    BlockPos.PACKET_CODEC,
                    AddControlCrystalPayload::position,
                    Uuids.PACKET_CODEC,
                    AddControlCrystalPayload::teamId,
                    AddControlCrystalPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}