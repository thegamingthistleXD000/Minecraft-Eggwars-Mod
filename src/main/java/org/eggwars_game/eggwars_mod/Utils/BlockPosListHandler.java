
package org.eggwars_game.eggwars_mod.Utils;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.BlockPos;


import java.util.List;

public class BlockPosListHandler {

    private static final PacketCodec<ByteBuf, List<BlockPos>> CODEC =
            BlockPos.PACKET_CODEC
                    .cast()
                    .collect(PacketCodecs.toList());

    public static final TrackedDataHandler<List<BlockPos>> HANDLER =
            TrackedDataHandler.create(CODEC);

    static {
        TrackedDataHandlerRegistry.register(HANDLER);
    }

    private BlockPosListHandler() {}
}
