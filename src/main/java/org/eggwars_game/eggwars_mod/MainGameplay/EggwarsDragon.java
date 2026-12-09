package org.eggwars_game.eggwars_mod.MainGameplay;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class EggwarsDragon extends EggwarsEntity {


    @Getter private BlockPos origin;


    @Setter @Getter private Vec3d navigationTarget;

    @Getter
    private final List<UUID> pathNodeMarkers = new ArrayList<>();

    @Getter
    private final EnderDragonEntity dragon;

    @Getter private EggwarsDragonController dragonController;

    @Getter @Setter private EggwarsDragonFight dragonFight;

    Random random = new Random();


    public EggwarsDragon(
            EnderDragonEntity dragon,
            EggwarsMatch match,
            EggwarsTeam team,
            BlockPos origin,
            int minX, int maxX,
            int minY, int maxY,
            int minZ, int maxZ
    ) {
        super(dragon, match, team);
        this.dragon = dragon;
        this.origin = origin;

        this.dragonController = new EggwarsDragonController(this);

        dragonController.setNavigationVolume(minX, maxX, minY, maxY, minZ, maxZ);

        dragon.setFightOrigin(origin);
        EggwarsDragonAccess access = (EggwarsDragonAccess) dragon;

        access.eggwars$setEggwarsDragon(true);
        access.eggwars$setDragonOrigin(origin);

        dragon.getPhaseManager().setPhase(PhaseType.HOLDING_PATTERN);

        dragon.refreshPositionAndAngles(
                origin.getX(),
                origin.getY(),
                origin.getZ(),
                dragon.getWorld().random.nextFloat() * 360.0F,
                0.0F
        );

    }

    @Override
    public void tick() {
        super.tick();

        dragonController.tickNavigation();
        tickSounds();

        dragon.prevWingPosition = dragon.wingPosition;

        if (dragon.isDead()) {
            tickDeathParticles();
            return;
        }

        dragonController.tickMovement();
    }


    private void tickDeathParticles() {
        EntityAccess entityAccess = (EntityAccess) dragon;

        float f = (entityAccess.eggwars$getRandom().nextFloat() - 0.5F) * 8.0F;
        float g = (entityAccess.eggwars$getRandom().nextFloat() - 0.5F) * 4.0F;
        float h = (entityAccess.eggwars$getRandom().nextFloat() - 0.5F) * 8.0F;

        dragon.getWorld().addParticle(
                ParticleTypes.EXPLOSION,
                dragon.getX() + f,
                dragon.getY() + 2.0F + g,
                dragon.getZ() + h,
                0.0, 0.0, 0.0
        );
    }

    private void tickSounds() {
        if (!dragon.getWorld().isClient) {
            return;
        }

        if (dragon.isSilent()
                || dragon.getPhaseManager().getCurrent().isSittingOrHovering()) {
            return;
        }

        EntityAccess entityAccess = (EntityAccess) dragon;
        EggwarsDragonAccess dragonAccess = (EggwarsDragonAccess) dragon;

        if (dragonAccess.eggwars$getTicksUntilNextGrowl() - 1 < 0) {
            dragon.getWorld().playSound(
                    dragon.getX(),
                    dragon.getY(),
                    dragon.getZ(),
                    SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                    dragon.getSoundCategory(),
                    2.5F,
                    0.8F + entityAccess.eggwars$getRandom().nextFloat() * 0.3F,
                    false
            );

            dragonAccess.eggwars$setTicksUntilNextGrowl(
                    200 + entityAccess.eggwars$getRandom().nextInt(200)
            );
        } else {
            dragonAccess.eggwars$setTicksUntilNextGrowl(
                    dragonAccess.eggwars$getTicksUntilNextGrowl() - 1
            );
        }
    }

}