package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EffectAura;

import lombok.Getter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.EffectAuraEntity;

import java.util.List;
import java.util.Objects;

public class EffectAura extends Modifier {


    @Getter private EffectAuraEntity auraEntity;

    @Getter private float range = 7;

    @Override
    public void tick() {
        for (EggwarsEntity e : getEffectEntitiesInRange()) {
            addEffect(e);
        }
    }

    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.auraManager.addModifier(() -> this, getPosition());

        auraEntity = (EffectAuraEntity) spawnModifierEntity();
        auraEntity.setAnchor(position);
    }

    @Override
    public List<? extends Enum<?>> getAvailableModes() {
        return List.of(Mode.values());
    }

    @Override
    public Enum<?> getCurrentMode() {
        return mode;
    }

    @Override
    public void setMode(Enum<?> mode) {
        this.mode = (Mode) mode;
    }

    public enum Mode {
        Mining_Fatigue,
        Ally_Buffs
    }

    @Getter
    private Mode mode = Mode.Ally_Buffs;

    @Override
    public int getMaxLevel() {
        return 3;
    }

    public EffectAura(BlockPos position, EggwarsPlayer player) {
        super(position, modifiers.mods.EffectAura, player);
    }

    private float Effect_Strength = 1;
    
    void addEffect(EggwarsEntity eggtarget) {

        Entity target = eggtarget.getEntity();

        if (!(target instanceof LivingEntity living)) {
            return;
        }

        Vec3d center = Vec3d.ofCenter(position);

        if (target.squaredDistanceTo(center) > range * range) {
            return;
        }

        Vec3d targetPos = target.getPos();

        double distance = center.distanceTo(targetPos);

        float effectStrength = Effect_Strength * (float) (distance / range);

        int amplifier = Math.max(0, (int) effectStrength - 1);

        if (mode == Mode.Mining_Fatigue) {

            if (eggtarget.getTeam() == getTeam()) return;

            living.addStatusEffect(
                    new StatusEffectInstance(
                            StatusEffects.MINING_FATIGUE,
                            100,
                            amplifier,
                            false,
                            false,
                            true
                    )
            );
        }

        else if (mode == Mode.Ally_Buffs) {

            if (eggtarget.getTeam() != getTeam()) return;

            living.addStatusEffect(
                    new StatusEffectInstance(
                            StatusEffects.SPEED,
                            100,
                            amplifier,
                            false,
                            false,
                            true
                    )
            );

            living.addStatusEffect(
                    new StatusEffectInstance(
                            StatusEffects.STRENGTH,
                            100,
                            amplifier,
                            false,
                            false,
                            true
                    )
            );
        }
    }

    public List<EggwarsEntity> getEffectEntitiesInRange() {

        Vec3d center = Vec3d.ofCenter(position);

        double r = range;

        Box box = new Box(
                center.x - r,
                center.y - r,
                center.z - r,
                center.x + r,
                center.y + r,
                center.z + r
        );

        return world.getEntitiesByClass(
                        Entity.class,
                        box,
                        entity -> entity.squaredDistanceTo(center) <= r * r
                ).stream()
                .map(match::getEggwarsEntity)
                .filter(Objects::nonNull)
                .toList();
    }

    public void setMode(EffectAura.Mode mode) {
        this.mode = mode;
    }
}