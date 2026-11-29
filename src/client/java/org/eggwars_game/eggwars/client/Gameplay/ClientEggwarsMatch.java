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
    private final ArrayList<ClientCrystalRay> crystalRays = new ArrayList<>();
    public void addCrystalRay(ClientCrystalRay ray) {
        crystalRays.add(ray);
    }
    public void removeCrystalRay(UUID uuid) {crystalRays.removeIf(ray -> ray.connectionId().equals(uuid));}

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

    @Getter
    private final ArrayList <ClientPearlBarrier> pearlBarriers = new ArrayList<>();
    public void addPearlBarrier(ClientPearlBarrier barrier) {
        pearlBarriers.add(barrier);
    }
    public void removePearlBarrier(UUID id) {pearlBarriers.removeIf(barrier -> barrier.id().equals(id));}

    @Getter
    private final ArrayList<ClientEndRod> endRods = new ArrayList<>();
    public void addEndRod(ClientEndRod endRod) {endRods.add(endRod);}
    public void removeEndRod(UUID id) {endRods.removeIf(rod -> rod.rodId().equals(id));}


    @Getter
    private final ArrayList<ClientChorusWarp> chorusWarps = new ArrayList<>();
    public void addChorusWarp(ClientChorusWarp chorusWarp) {chorusWarps.add(chorusWarp);}
    public void removeChorusWarp(UUID id) {
        chorusWarps.removeIf(warp -> warp.warpId().equals(id));
    }


    @Getter private final ArrayList<ClientEnderSpirit> enderSpirits = new ArrayList<>();
    public void addEnderSpirit(ClientEnderSpirit spirit) {
        enderSpirits.removeIf(s -> s.id().equals(spirit.id()));
        enderSpirits.add(spirit);
    }
    public void removeEnderSpirit(UUID id) {
        enderSpirits.removeIf(spirit -> spirit.id().equals(id));
        enderSpiritBeams.removeIf(beam -> beam.spiritId().equals(id));
    }
    public ClientEnderSpirit getEnderSpirit(UUID id) {
        return enderSpirits.stream()
                .filter(spirit -> spirit.id().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Getter private final ArrayList<ClientEnderSpiritBeam> enderSpiritBeams = new ArrayList<>();
    public void addEnderSpiritBeam(ClientEnderSpiritBeam beam) {
        enderSpiritBeams.removeIf(b ->
                b.spiritId().equals(beam.spiritId())
                        && b.targetEntityId().equals(beam.targetEntityId())
        );
        enderSpiritBeams.add(beam);
    }
    public void removeEnderSpiritBeam(UUID spiritId, UUID targetEntityId) {
        enderSpiritBeams.removeIf(beam ->
                beam.spiritId().equals(spiritId)
                        && beam.targetEntityId().equals(targetEntityId)
        );
    }

    public void clearEnderSpirits() {
        enderSpirits.clear();
        enderSpiritBeams.clear();
    }

}
