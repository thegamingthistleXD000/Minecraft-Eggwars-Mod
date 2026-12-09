package org.eggwars_game.eggwars.client.Gameplay;

import lombok.Getter;

import java.util.ArrayList;
import java.util.UUID;

public class ClientEggwarsMatch {
    @Getter private final String name;
    @Getter private final UUID id;



    public ClientEggwarsMatch(String name, UUID id) {
        this.name = name;
        this.id = id;
    }

    @Getter
    private ArrayList<ClientEggwarsTeam> teams = new ArrayList<>();
    public void addTeam(ClientEggwarsTeam team) {
        teams.add(team);
    }
    public void removeTeam(ClientEggwarsTeam team) {
        teams.remove(team);
    }
    public void removeTeam(UUID uuid) {
        teams.removeIf(team -> team.id().equals(uuid));
    }
    public ClientEggwarsTeam getTeam(UUID id) {
        return teams.stream()
                .filter(team -> team.id().equals(id))
                .findFirst()
                .orElse(null);
    }




    @Getter
    private final ArrayList <ClientControlCrystal> controlCrystals = new ArrayList<>();
    public void addControlCrystal(ClientControlCrystal crystal) {
        controlCrystals.add(crystal);
    }
    public void removeControlCrystal(UUID id) {controlCrystals.removeIf(crystal -> crystal.id().equals(id));}
    public ClientControlCrystal getControlCrystal(UUID id) {
        return controlCrystals.stream()
                .filter(crystal -> crystal.id().equals(id))
                .findFirst()
                .orElse(null);
    }





}
