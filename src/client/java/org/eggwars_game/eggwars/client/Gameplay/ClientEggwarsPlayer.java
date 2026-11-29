package org.eggwars_game.eggwars.client.Gameplay;

import lombok.Getter;

import java.util.ArrayList;
import java.util.UUID;

public class ClientEggwarsPlayer extends ClientEggwarsEntity {


    public ClientEggwarsPlayer(ClientEggwarsMatch match) {
        super(match);
    }



    @Getter
    ArrayList<UUID> highlightedChorusWarps = new  ArrayList<>();
    public void addHighlightedChorusWarp(UUID warpId) {
        if (!highlightedChorusWarps.contains(warpId)) {
            highlightedChorusWarps.add(warpId);
        }
    }

    public void removeHighlightedChorusWarp(UUID warpId) {
        highlightedChorusWarps.remove(warpId);
    }
}
