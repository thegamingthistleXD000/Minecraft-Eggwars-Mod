package org.eggwars_game.eggwars_mod.Utils;

import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.RegistryByteBuf;

import java.util.ArrayList;
import java.util.List;

public final class BeamTargetDataHandler {

    private BeamTargetDataHandler() {}

    public static final PacketCodec<RegistryByteBuf, List<BeamTargetData>> CODEC =
            PacketCodec.of(
                    (targets, buf) -> {
                        buf.writeVarInt(targets.size());

                        for (BeamTargetData target : targets) {
                            buf.writeVarInt(target.entityId());
                            buf.writeVarInt(target.ticks());
                        }
                    },
                    buf -> {
                        int size = buf.readVarInt();

                        List<BeamTargetData> targets =
                                new ArrayList<>(size);

                        for (int i = 0; i < size; i++) {
                            targets.add(new BeamTargetData(
                                    buf.readVarInt(),
                                    buf.readVarInt()
                            ));
                        }

                        return List.copyOf(targets);
                    }
            );

    public static final TrackedDataHandler<List<BeamTargetData>> HANDLER =
            TrackedDataHandler.create(CODEC);

    public static void register() {
        TrackedDataHandlerRegistry.register(HANDLER);
    }
}
