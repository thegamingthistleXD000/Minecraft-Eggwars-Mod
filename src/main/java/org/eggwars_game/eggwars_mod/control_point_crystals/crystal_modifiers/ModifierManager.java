package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers;

import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;












public class ModifierManager<T extends Modifier> {

    protected final Map<T, BlockPos> modifiers = new HashMap<>();

    public T addModifier(Supplier<T> constructor, BlockPos pos) {
        T modifier = constructor.get();
        modifiers.put(modifier, pos.toImmutable());
        return modifier;
    }

    public void removeModifier(T modifier) {
        modifiers.remove(modifier);
    }

    public Set<T> getModifiers() {
        return modifiers.keySet();
    }


    public BlockPos getPosition(T modifier) {
        return modifiers.get(modifier);
    }

    public T getModifierAt(BlockPos pos) {
        return modifiers.entrySet().stream()
                .filter(entry -> entry.getValue().equals(pos))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    
    public void tick (){
        for (Modifier modifier : modifiers.keySet()){
            modifier.tick();
        }
    }

    public T getModifier(UUID id) {
        return modifiers.keySet().stream()
                .filter(modifier -> modifier.getModifierID().equals(id))
                .findFirst()
                .orElse(null);
    }


}
