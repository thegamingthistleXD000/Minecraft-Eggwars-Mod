package org.eggwars_game.eggwars_mod.MainGameplay;

import lombok.Getter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.eggwars_game.eggwars_mod.Eggwars;
import org.eggwars_game.eggwars_mod.control_point_crystals.SpecialSpots.SpecialSpot;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlZone;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ChorusWarp.ChorusWarp;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.CrystalConnect.CrystalConnect;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EffectAura.EffectAura;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.EnderSpirit.EnderSpirit;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ForceField.ForceField;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.ModifierManager;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.PearlBarrier.PearlBarrier;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModEntities;
import org.eggwars_game.network.ServerNetworkSender;

import java.util.*;

public class EggwarsMatch {

    @Getter private final String name;
    @Getter private final UUID matchID =  UUID.randomUUID();

    @Getter private final World world;

    @Getter ArrayList<ControlCrystal> crystals = new ArrayList<>();
    @Getter ArrayList<EggwarsPlayer> players = new  ArrayList<>();
    Map<BlockPos, Set<SpecialSpot>> spots = new HashMap<>();
    @Getter ArrayList<EggwarsTeam> teams = new ArrayList<>();
    @Getter Map<UUID, EggwarsEntity> entities = new HashMap<>();

    EggwarsTeam defaultTeam;

    @Getter private EggwarsDragonFight dragonFight;

    boolean active = true;

    @Getter private final Box bounds;

    public EggwarsMatch(String name, BlockPos corner1, BlockPos corner2, World world) {
        this.name = name;
        this.bounds = new Box(corner1.toCenterPos(), corner2.toCenterPos()).expand(1);
        defaultTeam = this.createTeam(Teams.WHITE);

        this.world = world;
    }

    public void tick(){
        modManager.tick();
        for (EggwarsEntity entity : entities.values()) {
            entity.tick();
        }

    }
    public boolean contains(BlockPos pos) {
        return bounds.contains(Vec3d.ofCenter(pos));
    }

    public EggwarsPlayer getEggwarsPlayer(PlayerEntity player) {
        return players.stream()
                .filter(p -> p.getPlayer().equals(player))
                .findFirst()
                .orElse(null);
    }

    public void addPlayer(EggwarsPlayer player) {
        if (players.contains(player)) return;

        players.add(player);
    }

    public EggwarsPlayer createPlayer(ServerPlayerEntity player, EggwarsTeam team) {
        EggwarsPlayer eggwarsPlayer = new EggwarsPlayer(player, this, team);
        addPlayer(eggwarsPlayer);
        return eggwarsPlayer;
    }


    public boolean removePlayer(EggwarsPlayer player) {
        return players.remove(player) ;


    }


    public EggwarsTeam createTeam(Teams teamType) {
        EggwarsTeam team = new EggwarsTeam(this, teamType);
        addTeam(team);
        ServerNetworkSender.sendAddTeam(this, team);
        return team;
    }

    public EggwarsTeam createTeam(String name, Formatting color) {
        EggwarsTeam team = new EggwarsTeam(this, Text.of(name), color);
        addTeam(team);
        ServerNetworkSender.sendAddTeam(this, team);
        return team;
    }

    public void addTeam(EggwarsTeam team) {teams.add(team);}
    public void removeTeam(EggwarsTeam team) {
        ServerNetworkSender.sendRemoveTeam(this, team);
        teams.remove(team);}




    public final ModifierManager<Modifier> modManager = new ModifierManager<>();
    public final ModifierManager<ChorusWarp> warpManager = new ModifierManager<>();
    public final ModifierManager<ForceField> fieldManager = new ModifierManager<>();
    public final ModifierManager<EffectAura> auraManager = new ModifierManager<>();
    public final ModifierManager<CrystalConnect> connectManager = new ModifierManager<>();
    public final ModifierManager<PearlBarrier> barrierManager = new ModifierManager<>();
    public final ModifierManager<EnderSpirit> spiritManager = new ModifierManager<>();

    public ChorusWarp createChorusWarp(BlockPos pos, EggwarsPlayer player) {
        PlayerEntity serverPlayer = player.getPlayer();
        serverPlayer.sendMessage(Text.literal("ChorusWarp created"), true);

        ChorusWarp modifier = new ChorusWarp(pos, player);
        modifier.register(this);


       return modifier;
    }


    public ForceField createForceField(BlockPos pos, EggwarsPlayer player, Direction facing) {
        PlayerEntity serverPlayer = player.getPlayer();
        serverPlayer.sendMessage(Text.literal("ForceField created"), true);
        ForceField modifier = new ForceField(pos, player, facing);
        modifier.register(this);
        return modifier;
    }

    public EffectAura createEffectAura(BlockPos pos, EggwarsPlayer player) {
        PlayerEntity serverPlayer = player.getPlayer();
        serverPlayer.sendMessage(Text.literal("EffectAura created"), true);

        EffectAura modifier = new EffectAura(pos, player);
        modifier.register(this);

        return modifier;
    }

    public CrystalConnect createCrystalConnect(
            EggwarsPlayer player,
            ControlCrystal ccA, ControlCrystal ccB
    ) {
        PlayerEntity serverPlayer = player.getPlayer();
        serverPlayer.sendMessage(Text.literal("CrystalConnect created"), true);
        CrystalConnect modifier = new CrystalConnect(player, ccA, ccB);
        modifier.register(this);

        CheckNewControlZones(modifier);
        return modifier;
    }

    public PearlBarrier createPearlBarrier(
            ControlCrystal crystal, EggwarsPlayer player
    ) {
        PlayerEntity serverPlayer = player.getPlayer();
        serverPlayer.sendMessage(Text.literal("PearlBarrier created"), true);
        PearlBarrier modifier = new PearlBarrier(crystal, player);
        modifier.register(this);
        return modifier;
    }

    public EnderSpirit createEnderSpirit(
            ControlCrystal crystal, EggwarsPlayer player
    ) {
        PlayerEntity serverPlayer = player.getPlayer();
        serverPlayer.sendMessage(Text.literal("EnderSpirit created"), true);
        EnderSpirit modifier = new EnderSpirit(crystal, player);
        modifier.register(this);
        return modifier;
    }



    public void removeModifier(Modifier modifier) {
        modManager.removeModifier(modifier);
        switch (modifier.getMod()) {
            case ChorusWarp -> removeChorusWarp(modifier.getPosition());
            case ForceField -> removeForceField(modifier.getPosition());
            case EffectAura -> removeEffectAura(modifier.getPosition());
            case PearlBarrier -> removePearlBarrier(modifier.getControlCrystal());
            case EnderSpirit -> removeEnderSpirit(modifier.getControlCrystal());
            case CrystalConnect -> removeCrystalConnect(modifier.getControlCrystal());

        }
    }

    public void removeChorusWarp(BlockPos pos) {

        for (ChorusWarp modifier : warpManager.getModifiers()) {
            if (pos.equals(warpManager.getPosition(modifier))) {
                modifier.getWarpEntity().discard();
                warpManager.removeModifier(modifier);

                return;
            }
        }
    }

    public void removeForceField(BlockPos pos) {
        for (ForceField modifier : fieldManager.getModifiers()) {
            if (pos.equals(fieldManager.getPosition(modifier))) {
                modifier.getFieldEntity().discard();
                fieldManager.removeModifier(modifier);
                return;
            }
        }
    }


    public void removeEffectAura(BlockPos pos) {
        for (EffectAura modifier : auraManager.getModifiers()) {
            if (pos.equals(auraManager.getPosition(modifier))) {
                modifier.getAuraEntity().discard();
                auraManager.removeModifier(modifier);

                return;
            }
        }
    }

    public void removeCrystalConnect(ControlCrystal cc) {
        for (CrystalConnect modifier : connectManager.getModifiers()) {
            if (modifier.getControlCrystal() == cc){
                removeCrystalFromLinks(modifier.getFrom());
                checkZoneChanges(modifier);
                modifier.getConnectEntity().discard();
                connectManager.removeModifier(modifier);

                return;
                }

        }
    }

    public void removePearlBarrier(ControlCrystal cc) {
        for (PearlBarrier modifier : barrierManager.getModifiers()) {
            if (modifier.getControlCrystal() == cc){
                modifier.getBarrierEntity().discard();
                barrierManager.removeModifier(modifier);
                return;
            }
        }
    }

    public void removeEnderSpirit(ControlCrystal cc) {
        for (EnderSpirit modifier : spiritManager.getModifiers()) {
            if (modifier.getControlCrystal() == cc){
                modifier.getSpiritEntity().discard();
                spiritManager.removeModifier(modifier);
                return;
            }
        }
    }


    public static void addSpawnedEntity(Entity entity, Entity source) {
        EggwarsMatch match = Eggwars.getMatch(source);

        if (match == null) {
            return;
        }

        EggwarsEntity eggwarsSource = match.getEggwarsEntity(source);

        if (eggwarsSource == null) {
            return;
        }

        match.addEntity(entity, eggwarsSource.getTeam());
        source.sendMessage(Text.literal("Eggwars entity spawned!"));

    }

    public EggwarsEntity addEntity(Entity entity, EggwarsTeam team) {
        EggwarsEntity eggwarsEntity;

        switch (entity) {
            case ServerPlayerEntity player -> {
                eggwarsEntity = createPlayer(player, team);
            }

            default -> {
                eggwarsEntity = new EggwarsEntity(entity, this, team);
            }
        }

        entities.put(entity.getUuid(), eggwarsEntity);

        entity.sendMessage(Text.literal("Added you to match"));
        return eggwarsEntity;
    }

    public ControlCrystal addControlEntity(EndCrystalEntity crystalEntity, EggwarsTeam team, float radius, float height) {
        ControlCrystal controlCrystal = addControlCrystal(crystalEntity, team,  radius, height);
        entities.put(crystalEntity.getUuid(), controlCrystal);
        return controlCrystal;
    }



    public EggwarsDragon addDragonEntity(
            ServerWorld world,
            BlockPos origin,
            int length,
            int breadth,
            int height
    ) {
        EnderDragonEntity dragon = EntityType.ENDER_DRAGON.create(world);

        if (dragon == null) {
            return null;
        }

        dragon.setFightOrigin(origin);
        EggwarsDragon eggwarsDragon = new EggwarsDragon(
                dragon, this, defaultTeam, origin,
                -length / 2, length / 2,
                -height / 2, height / 2,
                -breadth / 2, breadth / 2
        );

        if (!world.spawnEntity(dragon)) {
            return null;
        }

        entities.put(dragon.getUuid(), eggwarsDragon);
        return eggwarsDragon;
    }




    public boolean removeEntity(EggwarsEntity entity) {
        UUID id = entity.getEntity().getUuid();

        if (entities.remove(id) == null) {
            return false;
        }

        if (entity instanceof ControlCrystal cc) {
            removeControlCrystal(cc);
        }

        if (entity instanceof EggwarsPlayer player) {
            removePlayer(player);
        }

        List<ControlZone> zonesToRemove = controlZones.stream()
                .filter(zone -> zone.getSources().contains(entity))
                .toList();

        for (ControlZone zone : zonesToRemove) {
            removeControlZone(zone);
        }

        return true;
    }
    public void removeEntity(Entity entity) {
        entities.remove(entity.getUuid());
    }
    public boolean containsEntity(EggwarsEntity entity) {
        return entities.containsValue(entity);
    }
    public EggwarsEntity getEggwarsEntity(Entity entity) {
        for (EggwarsEntity eggwarsEntity : entities.values()) {
            if (eggwarsEntity.getEntity().getUuid().equals(entity.getUuid())) {
                return eggwarsEntity;
            }
        }

        return null;
    }


    public  void addControlCrystal(ControlCrystal crystal) {crystals.add(crystal);}
    public  ControlCrystal addControlCrystal (EndCrystalEntity endcrys, EggwarsTeam team, float zoneradius, float zoneheight) {
        ControlCrystal cc = new ControlCrystal(endcrys, this, team);
        addControlCrystal(cc);
        makeConeControlZone(team, zoneradius, zoneheight, cc.getPosition().subtract(new Vec3i(0, 20, 0)), Set.of(cc));
        cc.setControlzoneRadius(zoneradius);
        cc.setControlzoneHeight(zoneheight);

        ServerNetworkSender.sendAddControlCrystal(getPlayers(), cc, team);
        return cc;
    }
    public  void removeControlCrystal(ControlCrystal crystal) {
        System.out.println("removed control crystal");
        removeCrystalConnect(crystal);
        removePearlBarrier(crystal);
        removeEnderSpirit(crystal);
        ServerNetworkSender.sendRemoveControlCrystal(getPlayers(), crystal);
        crystals.remove(crystal);
    }
    public ControlCrystal getControlCrystal(EndCrystalEntity crystal) {
        EggwarsEntity entity = entities.get(crystal.getUuid());
        return entity instanceof ControlCrystal control ? control : null;
    }



    @Getter public List<ControlZone> controlZones = new ArrayList<>();

    public  ControlZone makeControlZone(ControlZone.zonetype t, EggwarsTeam team, Set<EggwarsEntity> sources) {
        ControlZone zone = new ControlZone(t, team, sources);
        controlZones.add(zone); return zone;
    }
    public  ControlZone makeConeControlZone(EggwarsTeam team, float r, float h, BlockPos o, Set<EggwarsEntity> sources) {
        ControlZone zone = ControlZone.cone(team, r, h, o,  sources);
        zone.spawnEntity(world, ModEntities.CONTROL_ZONE);
        controlZones.add(zone); return zone;
    }
    public  ControlZone makeSphereControlZone(EggwarsTeam team, float r, BlockPos o, Set<EggwarsEntity> sources) {
        ControlZone zone = ControlZone.sphere(team, r, o,sources);
        controlZones.add(zone); return zone;
    }
    public  ControlZone makeCuboidControlZone(EggwarsTeam team, BlockPos c1, BlockPos c2, Set<EggwarsEntity> sources) {

        ControlZone zone = ControlZone.cuboid(team, c1, c2, sources);
        controlZones.add(zone); return zone;
    }
    public ControlZone makePolygonControlZone(EggwarsTeam team, List<BlockPos> vertices, Set<EggwarsEntity> sources) {
        ControlZone zone = ControlZone.polygon(team, vertices, sources);
        controlZones.add(zone);
        return zone;
    }

    public ControlZone makeCrystalsControlZone(EggwarsTeam team, List<ControlCrystal> vertices, Set<EggwarsEntity> sources) {
        System.out.println("connect zone created");
        ControlZone zone = ControlZone.crystalspolygon(team, vertices, sources);
        zone.spawnEntity(world, ModEntities.CONTROL_ZONE);
        controlZones.add(zone); return zone;
    }


    public  void removeControlZone(ControlZone zone) {
        System.out.println("removed control zone");
        zone.getEntity().discard();
        controlZones.remove(zone);
    }
    public  boolean isInTeamControlZone(BlockPos pos, EggwarsTeam team) {
        if (team == null) return false;
        for (ControlZone zone : controlZones) {
            if (!zone.getTeam().equals(team)) continue;
            if (!zone.isActive()) continue;
            if (zone.getCoveredBlocks().contains(pos)) return true;
        }

        return false;
    }



















































    public void checkZoneChanges(CrystalConnect connect) {

        if (connect.getMode() == CrystalConnect.Mode.Control_Zone) {
            CheckNewControlZones(connect);
        } else {
            cleanupOldControlZones(connect);
        }

    }

    private void cleanupOldControlZones(CrystalConnect connect) {
        controlZones.stream()
                .filter(zone ->
                        zone.getType() == ControlZone.zonetype.polygon &&
                                zone.getPolycrystals() != null &&
                                (zone.getPolycrystals().contains(connect.getFrom()) ||
                                        zone.getPolycrystals().contains(connect.getTo()))
                )
                .toList()
                .forEach(this::removeControlZone);
    }

    
    public List<ControlZone> CheckNewControlZones(CrystalConnect connect) {

        ArrayList<ControlZone> newZones = new ArrayList<>();

        if (connect.getMode() != CrystalConnect.Mode.Control_Zone) {
            return newZones;
        }

        ControlCrystal from = connect.getFrom();
        ControlCrystal to = connect.getTo();

        List<List<ControlCrystal>> loops = new ArrayList<>();

        CrystalConnect.findLoopsDFS(
                to,
                from,
                to,
                getCrystalLinks(),
                connectManager.getModifiers(), // adapt if your manager exposes a different collection
                new ArrayList<>(),
                new HashSet<>(),
                loops,
                new HashSet<>()
        );

        for (List<ControlCrystal> loop : loops) {
            EggwarsTeam team = from.getTeam();

            if (!loop.stream().allMatch(crystal ->
                    crystal.getTeam().equals(team))) {
                continue;
            }

            List<BlockPos> vertices = new ArrayList<>();
            vertices.add(from.getPosition());

            for (ControlCrystal crystal : loop) {
                vertices.add(crystal.getPosition());
            }

            newZones.add(makeCrystalsControlZone(
                    team,
                    loop,
                    new HashSet<>(loop)
            ));
        }

        return newZones;
    }

    @Getter private final Map<ControlCrystal, Set<ControlCrystal>> crystalLinks = new HashMap<>();

    public Set<ControlCrystal> getLinks(ControlCrystal from) {return crystalLinks.getOrDefault(from, Collections.emptySet());}
    public boolean hasLink(ControlCrystal from, ControlCrystal to) {return crystalLinks.containsKey(from) && crystalLinks.get(from).contains(to);}
    public boolean addLink(ControlCrystal from, ControlCrystal to) {
        return crystalLinks
                .computeIfAbsent(from, k -> new HashSet<>())
                .add(to);
    }
    public boolean removeLink(ControlCrystal from, ControlCrystal to) {
        Set<ControlCrystal> links = crystalLinks.get(from);

        if (links == null)
            return false;

        boolean removed = links.remove(to);

        if (links.isEmpty())
            crystalLinks.remove(from);

        return removed;
    }
    public void removeCrystalFromLinks (ControlCrystal from) {
        crystalLinks.remove(from);
    }
    public Set<ControlCrystal> getSources() {return crystalLinks.keySet();}     // Get all crystals with outgoing links
    public void clearCrystalLinks() {crystalLinks.clear();}


    public  void addSpot (BlockPos pos, SpecialSpot spot) {
        spots.computeIfAbsent(pos, p -> new HashSet<>()).add(spot);
    }
    public  void removeSpot(BlockPos pos, SpecialSpot spot) {
        Set<SpecialSpot> set = spots.get(pos);

        if (set == null) {return;}
        set.remove(spot);

        if (set.isEmpty()) {
            spots.remove(pos);
        }
    }
    public  Set<BlockPos> getSpotPositions(SpecialSpot spot) {

        Set<BlockPos> positions = new HashSet<>();

        for (Map.Entry<BlockPos, Set<SpecialSpot>> entry : spots.entrySet()) {

            if (entry.getValue().contains(spot)) {
                positions.add(entry.getKey());
            }
        }

        return positions;
    }
    public  Set<SpecialSpot> getSpots(BlockPos pos) {
        return spots.getOrDefault(pos, Collections.emptySet());
    }

    public void removeSpot(BlockPos pos, Class<? extends SpecialSpot> type) {
        Set<SpecialSpot> set = spots.get(pos);

        if (set == null) return;

        set.removeIf(type::isInstance);

        if (set.isEmpty()) {
            spots.remove(pos);
        }
    }

    public void removeSpots(BlockPos pos) {
        spots.remove(pos);
    }

    public void clearAllSpots() {
        spots.clear();
    }

    public Set<SpecialSpot> getSpots(BlockPos pos, Class<? extends SpecialSpot> type) {
        Set<SpecialSpot> result = new HashSet<>();

        for (SpecialSpot spot : getSpots(pos)) {
            if (type.isInstance(spot)) {
                result.add(spot);
            }
        }

        return result;
    }


    public  ControlCrystal nearestCrystal (BlockPos pos, EggwarsTeam team){
        ControlCrystal c = null;
        double dist = 0;
        for (ControlCrystal cc : crystals){
            if (!cc.getTeam().equals(team)) {continue;}
            double new_dist = pos.getSquaredDistance(cc.getEndCrystal().getBlockPos());
            if (new_dist >= dist){continue;}
            c = cc;
            dist = new_dist;
        }

        return c;
    }



    public void joinTeam(EggwarsEntity entity, EggwarsTeam team) {
        if (!containsEntity(entity)) return;
        EggwarsTeam prevTeam = entity.getTeam();
        if (prevTeam != null)  {
            prevTeam.removeMember(entity);
            if (prevTeam == team) return;
        }

        entity.setTeam(team);
    }
    public void leaveTeam(EggwarsEntity entity) {
        if (!containsEntity(entity)) return;
        entity.getTeam().removeMember(entity);
        entity.setTeam(null);
    }
    public void defaultTeam(EggwarsEntity entity) {
        if (!containsEntity(entity)) return;
        entity.setTeam(defaultTeam);
    }


    public boolean startDragonFight(EggwarsDragon dragon) {
        if (dragonFight != null) {
            return false;
        }
        dragonFight = new EggwarsDragonFight(this, dragon);
        return dragonFight.start(dragon);
    }

    public boolean stopDragonFight() {
        if (dragonFight == null) {
            return false;
        }

        boolean success = dragonFight.stop();

        if (success) {
            dragonFight = null;
        }

        return success;
    }
}
