package org.eggwars_game.network.S2CPayloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;



public record RemoveChorusWarpPayload(
        UUID warpId
) implements CustomPayload {

    public static final Id<RemoveChorusWarpPayload> ID =
            new Id<>(Identifier.of("eggwars_mod", "remove_chorus_warp"));

    public static final PacketCodec<RegistryByteBuf, RemoveChorusWarpPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC,
                    RemoveChorusWarpPayload::warpId,
                    RemoveChorusWarpPayload::new
            );

    @Override public Id<? extends CustomPayload> getId() {
        return ID;
    }
}