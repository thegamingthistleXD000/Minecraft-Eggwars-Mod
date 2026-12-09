package org.eggwars_game.eggwars_mod.modThings.Entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.*;

import static org.eggwars_game.eggwars_mod.Eggwars.MOD_ID;

public class ModEntities {

    public static final EntityType<CobwebArrowEntity> COBWEB_ARROW =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of(MOD_ID, "cobweb_arrow"),
                    EntityType.Builder.<CobwebArrowEntity>create(
                                    CobwebArrowEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.5f, 0.5f)
                            .maxTrackingRange(4)
                            .trackingTickInterval(20)
                            .build()
            );

    public static final EntityType<SpongeArrowEntity> SPONGE_ARROW =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of(MOD_ID, "sponge_arrow"),
                    EntityType.Builder.<SpongeArrowEntity>create(
                                    SpongeArrowEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.5f, 0.5f)
                            .maxTrackingRange(4)
                            .trackingTickInterval(20)
                            .build()
            );


    public static final EntityType<MilkBallEntity> MILK_BALL =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of(MOD_ID, "milk_ball"),
                    EntityType.Builder.<MilkBallEntity>create(
                                    MilkBallEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.25f, 0.25f)
                            .maxTrackingRange(4)
                            .trackingTickInterval(10)
                            .build()
            );

    public static final EntityType<EnderSpiritEntity> ENDER_SPIRIT =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of("eggwars", "ender_spirit"),
                    EntityType.Builder.create(
                                    (EntityType<EnderSpiritEntity> type, World world) ->
                                            new EnderSpiritEntity(type, world),
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.5f, 0.5f)
                            .build()
            );

    public static final EntityType<CrystalConnectEntity> CRYSTAL_CONNECT_ENTITY =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of(MOD_ID, "crystal_connect"),
                    EntityType.Builder.<CrystalConnectEntity>create(
                                    CrystalConnectEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.1f, 0.1f)
                            .maxTrackingRange(128)
                            .trackingTickInterval(1)
                            .build()
            );

    public static final EntityType<ControlZoneEntity> CONTROL_ZONE =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of(MOD_ID, "control_zone"),
                    EntityType.Builder.<ControlZoneEntity>create(
                                    ControlZoneEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.1f, 0.1f)
                            .maxTrackingRange(128)
                            .trackingTickInterval(20)
                            .build()
            );

    public static final EntityType<PearlBarrierEntity> PEARL_BARRIER =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of("eggwars", "pearl_barrier"),
                    EntityType.Builder.<PearlBarrierEntity>create(
                                    PearlBarrierEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.01f, 0.01f)
                            .maxTrackingRange(64)
                            .trackingTickInterval(10)
                            .build()
            );


    public static final EntityType<ForceFieldEntity> FORCE_FIELD =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of("eggwars", "force_field"),
                    EntityType.Builder.<ForceFieldEntity>create(
                                    ForceFieldEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.01f, 0.01f)
                            .maxTrackingRange(64)
                            .trackingTickInterval(10)
                            .build()
            );

    public static final EntityType<EffectAuraEntity> EFFECT_AURA =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of("eggwars", "effect_aura"),
                    EntityType.Builder.<EffectAuraEntity>create(
                                    EffectAuraEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.01f, 0.01f)
                            .maxTrackingRange(64)
                            .trackingTickInterval(10)
                            .build()
            );

    public static final EntityType<ChorusWarpEntity> CHORUS_WARP =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    Identifier.of("eggwars", "chorus_warp"),
                    EntityType.Builder.<ChorusWarpEntity>create(
                                    ChorusWarpEntity::new,
                                    SpawnGroup.MISC
                            )
                            .dimensions(0.01f, 0.01f)
                            .maxTrackingRange(64)
                            .trackingTickInterval(10)
                            .build()
            );


    
    public static void registerModEntities() {
        Eggwars.LOGGER.info("Registering Mod Entities for " + MOD_ID);
    }


}