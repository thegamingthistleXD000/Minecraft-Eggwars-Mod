package org.eggwars_game.eggwars.client.Gameplay;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.UUID;

public class ClientEggwarsEntity {




    @Getter protected final ClientEggwarsMatch match;
    @Getter @Setter protected ClientEggwarsTeam team;
    @Getter protected UUID uuid;


    public ClientEggwarsEntity(ClientEggwarsMatch match) {
        this.match = match;
    }

    ArrayList<ClientEggwarsEntity> TeamMates  = new ArrayList<ClientEggwarsEntity>();


}
