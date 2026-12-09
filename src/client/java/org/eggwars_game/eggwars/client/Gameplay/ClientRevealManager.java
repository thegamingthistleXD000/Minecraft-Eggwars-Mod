package org.eggwars_game.eggwars.client.Gameplay;

import org.eggwars_game.network.S2CPayloads.RevealEntityPayload;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClientRevealManager {

    private static final Map<UUID, Map<UUID, RevealedEntity>> REVEALS =
            new HashMap<>();

    public static void update(RevealEntityPayload payload) {
        REVEALS.computeIfAbsent(
                payload.revealId(),
                id -> new HashMap<>()
        ).put(
                payload.entityUuid(),
                new RevealedEntity(
                        payload.entityUuid(),
                        payload.x(),
                        payload.y(),
                        payload.z(),
                        payload.color()
                )
        );
    }

    public static void stop(UUID revealId) {
        REVEALS.remove(revealId);
    }

    public static RevealedEntity getReveal(UUID entityUuid) {
        for (Map<UUID, RevealedEntity> reveal : REVEALS.values()) {
            RevealedEntity entity = reveal.get(entityUuid);
            if (entity != null) return entity;
        }

        return null;
    }

    public static Collection<RevealedEntity> getAllRevealed() {
        return REVEALS.values().stream()
                .flatMap(map -> map.values().stream())
                .toList();
    }

    public static void clear() {
        REVEALS.clear();
    }
}