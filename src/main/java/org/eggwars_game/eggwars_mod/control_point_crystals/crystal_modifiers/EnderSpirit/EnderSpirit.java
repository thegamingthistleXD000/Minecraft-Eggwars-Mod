package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EnderSpirit;

import lombok.Getter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Entities.EnderSpiritEntity;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModEntities;

import java.util.*;

public class EnderSpirit extends Modifier {


    @Override public List<? extends Enum<?>> getAvailableModes() {
        return List.of(Mode.values());
    }
    @Override public Enum<?> getCurrentMode() {
        return mode;
    }
    @Override public void setMode(Enum<?> mode) {this.mode = (Mode) mode;}

    public enum Mode {
        HEAL,
        BEAM
    }

    private Mode mode = Mode.HEAL;

    @Override public int getMaxLevel() {return 7;}

    private int maxTargets = 2;

    private float strength = 2.0f;
    private float range = 15.0f;

    private final int healInterval = 120;
    private final int beamInterval = 120;
    @Getter private int beamWarmupTime = 120;

    @Getter private final Map<EggwarsEntity, Integer> beamTicks = new HashMap<>();
    @Getter private final EnderSpiritEntity spiritEntity;

    public EnderSpirit(ControlCrystal crystal, EggwarsPlayer player) {
        super(crystal.getPosition(), modifiers.mods.EnderSpirit, player);

        this.controlCrystal = crystal;

        spiritEntity = new EnderSpiritEntity(
                ModEntities.ENDER_SPIRIT,
                world,
                this
        );

        spiritEntity.setAnchor(controlCrystal.getPosition());

        world.spawnEntity(spiritEntity);
    }

    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.spiritManager.addModifier(() -> this, getPosition());
    }


    public void heal(EggwarsEntity eggtarget) {
        if (mode != Mode.HEAL) return;

        LivingEntity target = checkLivingEntity(eggtarget);

        if (target == null || !target.isAlive()) return;

        target.sendMessage(Text.literal("healing u"));
        target.heal(strength);
    }

    public void beam(EggwarsEntity eggtarget) {
        if (mode != Mode.BEAM) return;

        LivingEntity target = checkLivingEntity(eggtarget);

        if (target == null || !target.isAlive()) return;

        // Temporary basic beam damage.
        target.sendMessage(Text.literal("damaging u"));
        target.damage(world.getDamageSources().magic(), strength);
    }

    public LivingEntity checkLivingEntity(EggwarsEntity eggentity) {
        if (eggentity == null) return null;

        Entity entity = eggentity.getEntity();

        return entity instanceof LivingEntity living
                ? living
                : null;
    }

    public List<EggwarsEntity> findTargets() {

        Box box = new Box(
                position.getX() - range,
                position.getY() - range,
                position.getZ() - range,
                position.getX() + range,
                position.getY() + range,
                position.getZ() + range
        );

        List<EggwarsEntity> targets = new ArrayList<>(
                world.getEntitiesByClass(
                                LivingEntity.class,
                                box,
                                entity -> {
                                    EggwarsEntity wrapped = match.getEggwarsEntity(entity);
                                    return wrapped != null && validTarget(wrapped);
                                }
                        ).stream()
                        .map(match::getEggwarsEntity)
                        .filter(Objects::nonNull)
                        .toList()
        );



        targets.sort(Comparator.comparingDouble(
                e -> e.getEntity().squaredDistanceTo(position.toCenterPos())
        ));

        int limit = mode == Mode.HEAL ? maxTargets : 1;

        return targets.subList(0, Math.min(limit, targets.size()));
    }

    private boolean validTarget(EggwarsEntity entity) {
        EggwarsTeam targetTeam = entity.getTeam();
        return (mode == Mode.HEAL) == (targetTeam == team);
    }

    @Override
    public void tick() {

        if (world == null || world.isClient()) return;

        List<EggwarsEntity> targets = findTargets();

        beamTicks.keySet().removeIf(target -> !targets.contains(target));

        for (EggwarsEntity target : targets) {
            tickTarget(target);
        }
    }

    private void tickTarget(EggwarsEntity target) {

        int interval = mode == Mode.HEAL
                ? healInterval
                : beamInterval;

        int ticks = beamTicks.getOrDefault(target, 0) + 1;

        if (ticks >= interval) {

            useModifier(target);

            ticks = -10;
        }

        beamTicks.put(target, ticks);
    }

    private void useModifier(EggwarsEntity target) {

        if (mode == Mode.HEAL) {
            heal(target);
        } else {
            beam(target);
        }

    }
}