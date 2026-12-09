package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.CrystalConnect;

import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;


public class FastTravelState {


    public static void updateFastTravel(EggwarsPlayer player) {

        EggwarsMatch match = player.getMatch();
        if (match == null) return;

        EggwarsTeam team = player.getTeam();
        if (team == null) return;

        PlayerEntity serverPlayer = player.getPlayer();

        boolean fastTravel = false;

        for (CrystalConnect connect : match.connectManager.getModifiers()) {
            if (!connect.isPathisclear()) return;
            
            if (connect.isInCrystalRay(player) && connect.getMode() == CrystalConnect.Mode.Fast_Travel) {
                fastTravel = true;
                break;
            }

        }

        serverPlayer.setNoGravity(fastTravel);
        player.setFastTravelling(fastTravel);
    }


    private static final Identifier FAST_TRAVEL_SPEED =
            Identifier.of("eggwars", "fast_travel_speed");

    public static void enableFastTravelSpeed(PlayerEntity player) {
        EntityAttributeInstance attribute = player.getAttributeInstance(
                EntityAttributes.GENERIC_MOVEMENT_SPEED
        );

        if (attribute == null) return;

        if (!attribute.hasModifier(FAST_TRAVEL_SPEED)) {
            attribute.addTemporaryModifier(
                    new EntityAttributeModifier(
                            FAST_TRAVEL_SPEED,
                            0.5,
                            EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    )
            );
        }
    }

    public static void disableFastTravelSpeed(PlayerEntity player) {
        EntityAttributeInstance attribute = player.getAttributeInstance(
                EntityAttributes.GENERIC_MOVEMENT_SPEED
        );

        if (attribute != null) {
            attribute.removeModifier(FAST_TRAVEL_SPEED);
        }
    }


}
