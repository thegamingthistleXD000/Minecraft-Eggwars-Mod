package org.eggwars_game.eggwars_mod.MainGameplay;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.boss.dragon.phase.Phase;
import net.minecraft.entity.passive.GlowSquidEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EggwarsDragonController {

    private final EggwarsDragon dragon;

    private static final double ARRIVAL_DISTANCE = 5;
    private static final int NAVIGATION_TIMEOUT = 200;

    @Getter @Setter private int minX, maxX;
    @Getter @Setter private int minY, maxY;
    @Getter @Setter private int minZ, maxZ;

    @Getter private boolean travelling = false;
    @Getter private BlockPos nextDestination;
    private int navigationTicks = 0;

    public EggwarsDragonController(EggwarsDragon dragon) {
        this.dragon = dragon;
    }

    public void setNavigationVolume(
            int minX, int maxX,
            int minY, int maxY,
            int minZ, int maxZ
    ) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.minZ = minZ;
        this.maxZ = maxZ;

        nextDestination = null;
        travelling = false;
        navigationTicks = 0;
    }

    public BlockPos getRandomNavigationTarget() {
        return dragon.getOrigin().add(
                dragon.random.nextInt(minX, maxX + 1),
                dragon.random.nextInt(minY, maxY + 1),
                dragon.random.nextInt(minZ, maxZ + 1)
        );
    }

    public void findNextDestination() {
        removeDestinationMarker();
        nextDestination = getRandomNavigationTarget();
        destinationMarker = spawnDestinationMarker();
        travelling = true;
        navigationTicks = 0;
    }

    public void tickNavigation() {
        if (!travelling || nextDestination == null) {
            findNextDestination();
            return;
        }

        navigationTicks++;

        double distanceSquared = dragon.getDragon().getPos()
                .squaredDistanceTo(
                        Vec3d.ofCenter(nextDestination)
                );

        if (distanceSquared < ARRIVAL_DISTANCE * ARRIVAL_DISTANCE) {

            findNextDestination();
        }
    }

    private Entity destinationMarker;
    private Entity spawnDestinationMarker() {
        GlowSquidEntity marker = EntityType.GLOW_SQUID.create(dragon.getDragon().getWorld());

        if (marker == null) {
            return null;
        }

        // Disable AI
        marker.setAiDisabled(true);

        // Prevent movement
        marker.setVelocity(0, 0, 0);
        marker.setNoGravity(true);

        // Prevent damage and death
        marker.setInvulnerable(true);

        // Make it persistent
        marker.setPersistent();

        marker.refreshPositionAndAngles(
                nextDestination.getX() + 0.5,
                nextDestination.getY() + 0.5,
                nextDestination.getZ() + 0.5,
                0.0F,
                0.0F
        );

        dragon.getDragon().getWorld().spawnEntity(marker);
        return marker;
    }
    private void removeDestinationMarker() {
        if (destinationMarker != null && destinationMarker.isAlive()) {
            destinationMarker.discard();
        }

        destinationMarker = null;
    }

    public record DragonSteering(
            double verticalAcceleration,
            float yawAcceleration,
            float pitchAcceleration,
            Vec3d forwardAcceleration
    ) {}

    public DragonSteering calculateSteering(
            EnderDragonEntity dragon,
            Vec3d target,
            float currentYawAcceleration,
            float currentPitchAcceleration,
            float phaseYawAcceleration
    ) {
        double d = target.x - dragon.getX();
        double e = target.y - dragon.getY();
        double j = target.z - dragon.getZ();

        double k = d * d + e * e + j * j;

        // Vertical acceleration
        double m = Math.sqrt(d * d + j * j);
        double verticalAcceleration = m > 0.0
                ? (e / m) * 0.0
                : 0.0;


        // Pitch steering
        float targetPitch = (float) -MathHelper.atan2(e, m)
                * (180.0F / (float) Math.PI);

        float newPitchAcceleration = currentPitchAcceleration;

        float pitchDifference = MathHelper.clamp(
                MathHelper.wrapDegrees(targetPitch - dragon.getPitch()),
                -50.0F,
                50.0F
        );



        newPitchAcceleration *= 0.8F;
        newPitchAcceleration += pitchDifference * phaseYawAcceleration;


        // Yaw steering
        float targetYaw = 180.0F
                - (float) MathHelper.atan2(d, j)
                * (180.0F / (float) Math.PI);

        float newYawAcceleration = currentYawAcceleration;

        float yawDifference = MathHelper.clamp(
                MathHelper.wrapDegrees(targetYaw - dragon.getYaw()),
                -60.0F,
                60.0F
        );

        newYawAcceleration *= 0.8F;
        newYawAcceleration += yawDifference * phaseYawAcceleration;


        Vec3d rotation = dragon.getRotationVector();

        Vec3d forwardDirection = new Vec3d(
                -rotation.x,
                rotation.y,
                -rotation.z
        );

        // Direction to target
        Vec3d directionToTarget = target.subtract(
                dragon.getX(),
                dragon.getY(),
                dragon.getZ()
        ).normalize();

        // Directional alignment
        float n = Math.max(
                ((float) forwardDirection.dotProduct(directionToTarget) + 0.5F) / 1.5F,
                0.0F
        );

        // Custom forward acceleration
        float o = (float) (2.0 / (k + 1.0));

        float alignmentExponent = 1.0F + 3.0F * (o / 2.0F);
        float alignmentFactor = (float) Math.pow(n, alignmentExponent);

        Vec3d forwardAcceleration = forwardDirection.multiply(0.06F * (alignmentFactor * o + (1.0F - o)));

        return new DragonSteering(
                verticalAcceleration,
                newYawAcceleration,
                newPitchAcceleration,
                forwardAcceleration
        );
    }

    public void applySteering(DragonSteering steering) {
        EnderDragonEntity entity = dragon.getDragon();

        entity.setVelocity(
                entity.getVelocity().add(
                        0.0,
                        steering.verticalAcceleration(),
                        0.0
                )
        );

        entity.yawAcceleration = steering.yawAcceleration();
        entity.setYaw(MathHelper.wrapDegrees(entity.getYaw()));
        entity.setYaw(entity.getYaw() + entity.yawAcceleration * 0.1F);

        entity.prevPitch = entity.getPitch();
        ((EggwarsDragonAccess) dragon.getDragon()).eggwars$setPitchAcceleration(steering.pitchAcceleration);
        entity.setPitch(entity.getPitch() + ((EggwarsDragonAccess) dragon.getDragon()).eggwars$getPitchAcceleration() * 0.1F);



        entity.setVelocity(
                entity.getVelocity().add(
                        steering.forwardAcceleration)
                );

    }

    public void tickMovement() {
        EnderDragonEntity entity = dragon.getDragon();

        EntityAccess entityAccess = (EntityAccess) entity;
        LivingEntityAccess livingAccess = (LivingEntityAccess) entity;
        EggwarsDragonAccess dragonAccess = (EggwarsDragonAccess) entity;

        entityAccess.eggwars$addAirTravelEffects();

        tickWingAnimation();

        if (!entity.isAiDisabled()) {
            tickSegmentBuffer();
            if (entity.getWorld().isClient) {
                tickClientMovement(livingAccess);
            } else {
                tickServerMovement(dragonAccess);
            }
        }

        entity.bodyYaw = entity.getYaw();

        Vec3d[] previousPositions = capturePartPositions();

        DragonPartAnimation animation = calculatePartAnimation();

        updateBodyAndWingPositions(animation, dragonAccess);

        handleDragonPartCollisions(dragonAccess, livingAccess);

        updateHeadNeckTailPositions(animation, dragonAccess);

        tickDragonWorldInteraction(dragonAccess);

        updatePreviousPartPositions(previousPositions);
    }

    private void tickWingAnimation() {
        EnderDragonEntity entity = dragon.getDragon();

        Vec3d velocity = entity.getVelocity();

        float g = 0.2F / ((float) velocity.horizontalLength() * 10.0F + 1.0F);
        g *= (float) Math.pow(2.0, velocity.y);

        if (entity.getPhaseManager().getCurrent().isSittingOrHovering()) {
            entity.wingPosition += 0.1F;
        } else if (entity.slowedDownByBlock) {
            entity.wingPosition += g * 0.5F;
        } else {
            entity.wingPosition += g;
        }

        entity.setYaw(MathHelper.wrapDegrees(entity.getYaw()));

        if (entity.isAiDisabled()) {
            entity.wingPosition = 0.5F;
        }
    }

    private void tickSegmentBuffer() {
        EnderDragonEntity entity = dragon.getDragon();

        if (entity.latestSegment < 0) {
            for (int i = 0; i < entity.segmentCircularBuffer.length; ++i) {
                entity.segmentCircularBuffer[i][0] = entity.getYaw();
                entity.segmentCircularBuffer[i][1] = entity.getY();
            }
        }

        if (++entity.latestSegment == entity.segmentCircularBuffer.length) {
            entity.latestSegment = 0;
        }

        entity.segmentCircularBuffer[entity.latestSegment][0] = entity.getYaw();
        entity.segmentCircularBuffer[entity.latestSegment][1] = entity.getY();
    }

    private void tickClientMovement(LivingEntityAccess livingAccess) {
        EnderDragonEntity entity = dragon.getDragon();
        EntityAccess entityAccess = (EntityAccess) entity;

        int increments = livingAccess.eggwars$getBodyTrackingIncrements();

        if (increments > 0) {
            entityAccess.eggwars$lerpPosAndRotation(
                    increments,
                    livingAccess.eggwars$getServerX(),
                    livingAccess.eggwars$getServerY(),
                    livingAccess.eggwars$getServerZ(),
                    (float) livingAccess.eggwars$getServerYaw(),
                    (float) livingAccess.eggwars$getServerPitch()
            );

            livingAccess.eggwars$setBodyTrackingIncrements(increments - 1);
        }

        entity.getPhaseManager().getCurrent().clientTick();
    }

    private void tickServerMovement(EggwarsDragonAccess dragonAccess) {
        EnderDragonEntity entity = dragon.getDragon();

        Phase phase = entity.getPhaseManager().getCurrent();
        phase.serverTick();

        if (entity.getPhaseManager().getCurrent() != phase) {
            phase = entity.getPhaseManager().getCurrent();
            phase.serverTick();
        }

        DragonSteering steering = calculateSteering(
                entity,
                nextDestination.toCenterPos(),
                entity.yawAcceleration,
                dragonAccess.eggwars$getPitchAcceleration(),
                phase.getYawAcceleration()
        );

        applySteering(steering);

        moveAndDampVelocity();
    }

    private void moveAndDampVelocity() {
        EnderDragonEntity entity = dragon.getDragon();

        if (entity.slowedDownByBlock) {
            entity.move(
                    MovementType.SELF,
                    entity.getVelocity().multiply(0.8F)
            );
        } else {
            entity.move(MovementType.SELF, entity.getVelocity());
        }

        Vec3d normalizedVelocity = entity.getVelocity().normalize();
        Vec3d rotation = entity.getRotationVector();

        Vec3d forwardDirection = new Vec3d(
                -rotation.x,
                rotation.y,
                -rotation.z
        );

        double q = 0.8 + 0.15
                * (normalizedVelocity.dotProduct(forwardDirection) + 1.0)
                / 2.0;

        entity.setVelocity(
                entity.getVelocity().multiply(q, 0.91F, q)
        );
    }







    private record DragonPartAnimation(
            float t,
            float u,
            float w,
            float x,
            float p,
            float q
    ) {}

    private DragonPartAnimation calculatePartAnimation() {
        EnderDragonEntity entity = dragon.getDragon();

        float s = (float) (
                entity.getSegmentProperties(5, 1.0F)[1]
                        - entity.getSegmentProperties(10, 1.0F)[1]
        ) * 10.0F * ((float) Math.PI / 180F);

        float t = MathHelper.cos(s);
        float u = MathHelper.sin(s);

        float yaw = entity.getYaw() * ((float) Math.PI / 180F);
        float pitch = entity.getPitch() * ((float) Math.PI / 180F);

        float w = MathHelper.sin(yaw);
        float x = MathHelper.cos(yaw);

        float p = MathHelper.sin(pitch);
        float q = MathHelper.cos(pitch);

        return new DragonPartAnimation(t, u, w, x, p, q);
    }

    private Vec3d[] capturePartPositions() {
        EnderDragonPart[] parts = dragon.getDragon().getBodyParts();
        Vec3d[] previousPositions = new Vec3d[parts.length];

        for (int i = 0; i < parts.length; ++i) {
            previousPositions[i] = new Vec3d(
                    parts[i].getX(),
                    parts[i].getY(),
                    parts[i].getZ()
            );
        }

        return previousPositions;
    }

    private void updateBodyAndWingPositions(
            DragonPartAnimation animation,
            EggwarsDragonAccess access
    ) {
        float w = animation.w();
        float x = animation.x();
        float p = animation.p();
        float q = animation.q();

        // Body
        access.eggwars$movePart(
                access.eggwars$getBody(),
                w * 0.5F * q,
                -p * 0.5F,
                -x * 0.5F * q
        );

        // Right wing
        access.eggwars$movePart(
                access.eggwars$getRightWing(),
                x * 4.5F + p * w * 2.0F,
                2.0F * q,
                w * 4.5F - p * x * 2.0F
        );

        // Left wing
        access.eggwars$movePart(
                access.eggwars$getLeftWing(),
                -x * 4.5F + p * w * 2.0F,
                2.0F * q,
                -w * 4.5F - p * x * 2.0F
        );
    }

    private void updateHeadNeckTailPositions(
            DragonPartAnimation animation,
            EggwarsDragonAccess access
    ) {
        EnderDragonEntity entity = dragon.getDragon();

        float t = animation.t();
        float u = animation.u();

        float w = animation.w();
        float x = animation.x();

        float p = animation.p();
        float q = animation.q();

        // Head and neck yaw
        float headYaw = entity.getYaw() * ((float) Math.PI / 180F)
                - entity.yawAcceleration * 0.01F;

        float y = MathHelper.sin(headYaw);
        float z = MathHelper.cos(headYaw);

        float headVerticalMovement =
                access.eggwars$getHeadVerticalMovement();

        // Head
        float headY = headVerticalMovement + u * 6.5F;
        float headZ = -6.5F * t;

        float pitchedHeadY = headY * q + headZ * p;
        float pitchedHeadZ = -headY * p + headZ * q;

        access.eggwars$movePart(
                entity.head,
                -y * pitchedHeadZ,
                pitchedHeadY,
                z * pitchedHeadZ
        );

        // Neck
        float neckY = headVerticalMovement + u * 5.5F;
        float neckZ = -5.5F * t;

        float pitchedNeckY = neckY * q + neckZ * p;
        float pitchedNeckZ = -neckY * p + neckZ * q;

        access.eggwars$movePart(
                access.eggwars$getNeck(),
                -y * pitchedNeckZ,
                pitchedNeckY,
                z * pitchedNeckZ
        );

        // Tail
        double[] segmentProperties = entity.getSegmentProperties(5, 1.0F);

        for (int i = 0; i < 3; ++i) {
            EnderDragonPart tail = switch (i) {
                case 0 -> access.eggwars$getTail1();
                case 1 -> access.eggwars$getTail2();
                default -> access.eggwars$getTail3();
            };

            double[] tailProperties = entity.getSegmentProperties(
                    12 + i * 2,
                    1.0F
            );

            float angle = access.eggwars$wrapYawChange(
                    tailProperties[0] - segmentProperties[0]
            ) * ((float) Math.PI / 180F);

            float sin = MathHelper.sin(angle);
            float cos = MathHelper.cos(angle);

            float distance = (i + 1) * 2.0F;

            // Original tail offset in the dragon's local coordinates
            float tailX = -sin * distance * t;
            float tailY = (float) (
                    tailProperties[1] - segmentProperties[1]
            ) - (distance + 1.5F) * u + 1.5F;

            float tailZ = (1.5F + cos * distance) * t;

            // Apply pitch
            float pitchedTailY = tailY * q + tailZ * p;
            float pitchedTailZ = -tailY * p + tailZ * q;

            // Apply yaw
            access.eggwars$movePart(
                    tail,
                    tailX * x - pitchedTailZ * w,
                    pitchedTailY,
                    tailX * w + pitchedTailZ * x
            );
        }
    }

    private void handleDragonPartCollisions(
            EggwarsDragonAccess access,
            LivingEntityAccess livingAccess
    ) {
        EnderDragonEntity entity = dragon.getDragon();

        if (!(entity.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        if (livingAccess.eggwars$getHurtTime() != 0) {
            return;
        }

        access.eggwars$launchLivingEntities(
                serverWorld,
                serverWorld.getOtherEntities(
                        entity,
                        access.eggwars$getRightWing()
                                .getBoundingBox()
                                .expand(4.0F, 2.0F, 4.0F)
                                .offset(0.0, -2.0, 0.0),
                        EntityPredicates.EXCEPT_CREATIVE_OR_SPECTATOR
                )
        );

        access.eggwars$launchLivingEntities(
                serverWorld,
                serverWorld.getOtherEntities(
                        entity,
                        access.eggwars$getLeftWing()
                                .getBoundingBox()
                                .expand(4.0F, 2.0F, 4.0F)
                                .offset(0.0, -2.0, 0.0),
                        EntityPredicates.EXCEPT_CREATIVE_OR_SPECTATOR
                )
        );

        access.eggwars$damageLivingEntities(
                serverWorld.getOtherEntities(
                        entity,
                        entity.head.getBoundingBox().expand(1.0F),
                        EntityPredicates.EXCEPT_CREATIVE_OR_SPECTATOR
                )
        );

        access.eggwars$damageLivingEntities(
                serverWorld.getOtherEntities(
                        entity,
                        access.eggwars$getNeck()
                                .getBoundingBox().expand(1.0F),
                        EntityPredicates.EXCEPT_CREATIVE_OR_SPECTATOR
                )
        );
    }

    private void tickDragonWorldInteraction(EggwarsDragonAccess access) {
        EnderDragonEntity entity = dragon.getDragon();

        if (entity.getWorld().isClient) {
            return;
        }

        entity.slowedDownByBlock =
                access.eggwars$destroyBlocks(entity.head.getBoundingBox())
                        || access.eggwars$destroyBlocks(
                        access.eggwars$getNeck().getBoundingBox()
                )
                        || access.eggwars$destroyBlocks(
                        access.eggwars$getBody().getBoundingBox()
                );

        if (entity.getFight() != null) {
            entity.getFight().updateFight(entity);
        }
    }

    private void updatePreviousPartPositions(Vec3d[] previousPositions) {
        EnderDragonPart[] parts = dragon.getDragon().getBodyParts();

        for (int i = 0; i < parts.length; ++i) {
            Vec3d previous = previousPositions[i];

            parts[i].prevX = previous.x;
            parts[i].prevY = previous.y;
            parts[i].prevZ = previous.z;

            parts[i].lastRenderX = previous.x;
            parts[i].lastRenderY = previous.y;
            parts[i].lastRenderZ = previous.z;
        }
    }



}
