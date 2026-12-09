package org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.BlockPos;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.Utils.TeamCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals.CrystalComponent;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;

import java.util.ArrayList;
import java.util.List;



public class ControlCrystal extends EggwarsEntity {

    @Getter private final EndCrystalEntity endCrystal;
    @Getter private final List<CrystalComponent> components = new ArrayList<>();

    @Getter @Setter private float controlzoneRadius;
    @Getter @Setter private float controlzoneHeight;

    public ControlCrystal(EndCrystalEntity endCrystal, EggwarsMatch  match, EggwarsTeam team) {
        super(endCrystal, match, team);
        this.endCrystal = endCrystal;

        ((TeamCrystal) endCrystal).eggwars$setTeam(team);
    }

    

    public void addComponent(CrystalComponent component) {
        components.add(component);
    }

    public boolean hasComponent(Class<? extends CrystalComponent> type) {
        for (CrystalComponent c : components) {
            if (type.isInstance(c)) {
                return true;
            }
        }
        return false;
    }

    public <T extends CrystalComponent> T getComponent(Class<T> type) {

        for (CrystalComponent c : components) {

            if (type.isInstance(c)) {
                return type.cast(c);
            }
        }

        return null;
    }

    public BlockPos getPosition (){
        return endCrystal.getBlockPos();
    }

    @Override
    public void tick() {
        for (CrystalComponent c : components) {
            c.tick(this);
        }
    }

    public void breakCrystal() {
        for (CrystalComponent c : components) {
            c.onBreak(this);
        }
    }

    public List<Modifier> getModifiers() {
        return getMatch().modManager.getModifiers().stream()
                .filter(modifier -> modifier.getControlCrystal() == this)
                .toList();
    }

}


