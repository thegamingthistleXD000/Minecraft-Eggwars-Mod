package org.eggwars_game.eggwars.client;

import lombok.Getter;
import lombok.Setter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsMatch;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsPlayer;
import org.eggwars_game.eggwars.client.Gameplay.ClientEggwarsTeam;
import org.eggwars_game.eggwars.client.Renderers.*;
import org.eggwars_game.eggwars.client.network.ClientNetworkRegistry;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModEntities;

import java.util.ArrayList;
import java.util.UUID;

public class EggwarsClient implements ClientModInitializer {





    @Getter static ClientEggwarsPlayer player;
    @Getter @Setter static ClientEggwarsMatch match;
    @Getter @Setter static ArrayList<ClientEggwarsMatch> matches = new ArrayList<>();

    public static void addMatch(ClientEggwarsMatch match) {
        matches.add(match);
    }

    public static void removeMatch(UUID matchId) {
        matches.removeIf(match -> match.getId().equals(matchId));
    }

    public static ClientEggwarsMatch getMatch(UUID matchId) {
        return matches.stream()
                .filter(match -> match.getId().equals(matchId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void onInitializeClient() {
        ClientNetworkRegistry.register();
        FloatingPlacementRenderer.register();

        EggwarsClientTick.register();

        EntityRendererRegistry.register(
                ModEntities.ENDER_SPIRIT,
                EnderSpiritEntityRenderer::new
        );
        EntityRendererRegistry.register(
                ModEntities.CRYSTAL_CONNECT_ENTITY,
                CrystalConnectRenderer::new
        );

        EntityRendererRegistry.register(
                ModEntities.PEARL_BARRIER,
                PearlBarrierEntityRenderer::new
        );

        EntityRendererRegistry.register(
                ModEntities.EFFECT_AURA,
                EffectAuraEntityRenderer::new
        );

        EntityRendererRegistry.register(
                ModEntities.FORCE_FIELD,
                ForceFieldEntityRenderer::new
        );

        EntityRendererRegistry.register(
                ModEntities.CHORUS_WARP,
                ChorusWarpEntityRenderer::new
        );




        EntityRendererRegistry.register(
                ModEntities.CONTROL_ZONE,
                ControlZoneEntityRenderer::new
        );


    }

    public static void setPlayer (){
        player = new ClientEggwarsPlayer(match);
    }

    public static ClientEggwarsMatch setMatch(String name, UUID id) {
        match = new  ClientEggwarsMatch(name, id);
        return match;
    }



    public static void changeTeam(ClientEggwarsTeam newTeam){
        player.setTeam(newTeam);
    }



    public static void deletePlayer(){
        player = null;
        match = null;
    }


}
