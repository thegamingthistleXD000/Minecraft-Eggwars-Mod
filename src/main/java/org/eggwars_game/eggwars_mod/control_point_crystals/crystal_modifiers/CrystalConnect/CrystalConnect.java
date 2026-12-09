package org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.CrystalConnect;


import lombok.Getter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsMatch;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsPlayer;
import org.eggwars_game.eggwars_mod.Utils.RayCast;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlZone;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.Modifier;
import org.eggwars_game.eggwars_mod.control_point_crystals.crystal_modifiers.modifiers;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModifierEntities.CrystalConnectEntity;

import java.util.*;


public class CrystalConnect extends Modifier {

    @Override
    public void register(EggwarsMatch match) {
        super.register(match);
        match.connectManager.addModifier(() -> this, getPosition());

        connectEntity = (CrystalConnectEntity) spawnModifierEntity();
        connectEntity.setAnchor(controlCrystal.getPosition());
    }

    @Getter private boolean pathisclear = true;
    @Getter private CrystalConnectEntity connectEntity;

    @Getter private boolean setup = false;


    public CrystalConnect(EggwarsPlayer player, ControlCrystal ccA, ControlCrystal ccB) {
        super(ccB.getPosition(), modifiers.mods.CrystalConnect, player);
        linkedCrystalreciever = ccA;
        linkedCrystalsender= ccB;
        super.controlCrystal =  ccB;

    }

    @Override public int getMaxLevel() {return 7;}

    @Override
    public void tick() {

        for (ControlZone zone : match.getControlZones()){
            if (zone.getPolycrystals().contains(getTo()) || zone.getPolycrystals().contains(getFrom())) {
                zone.setActive(checkObstruction(world));
            }
        }

    }

    public void setup(){
        setup = true;
        match.checkZoneChanges(this);
    }

    @Override public List<? extends Enum<?>> getAvailableModes() {
        return List.of(Mode.values());
    }

    @Override public Enum<?> getCurrentMode() {
        return mode;
    }

    @Override public void setMode(Enum<?> mode) {
        System.out.println("connect mode changed to " + mode);
        this.mode = (Mode) mode;
        onModeChange();
    }


    public void onModeChange(){
            match.checkZoneChanges(this);
    }

    public enum Mode {Fast_Travel, Control_Zone}
    @Getter private Mode mode = Mode.Fast_Travel;

    private ControlCrystal linkedCrystalsender;
    private ControlCrystal linkedCrystalreciever;

    public boolean checkObstruction(World world) {
        return pathisclear = RayCast.getRayObstructions(
                world,
                linkedCrystalreciever.getPosition(),
                linkedCrystalsender.getPosition(),
                1
        ).isEmpty();
    }


    public ControlCrystal getFrom(){
        return linkedCrystalsender;
    }

    public ControlCrystal getTo(){
        return linkedCrystalreciever;
    }

    public void setFrom(ControlCrystal crystal){
        linkedCrystalsender = crystal;
        connectEntity.setFromPos(crystal.getPosition());

        match.addLink(linkedCrystalsender, linkedCrystalreciever);

    }

    public void setTo(ControlCrystal crystal){
        linkedCrystalreciever = crystal;
        connectEntity.setToPos(crystal.getPosition());

        match.addLink(linkedCrystalsender, linkedCrystalreciever);
        setup();

    }


    public boolean isInCrystalRay(
            EggwarsPlayer player
    ) {

        PlayerEntity serverplayer = player.getPlayer();

        Vec3d start = linkedCrystalsender.getPosition().toCenterPos();
        Vec3d end = linkedCrystalreciever.getPosition().toCenterPos();

        Vec3d ray = end.subtract(start);
        double length = ray.length();

        if (length == 0) return false;

        Vec3d direction = ray.normalize();

        // Player collision box, truncated at neck height.
        Box box = serverplayer.getBoundingBox();

        double neckHeight = box.minY + serverplayer.getHeight() * 0.85;

        box = new Box(
                box.minX,
                box.minY,
                box.minZ,
                box.maxX,
                neckHeight,
                box.maxZ
        );

        // Find the closest point on the ray segment to the player's box.
        Vec3d closest = box.getCenter();

        for (int i = 0; i < 5; i++) {
            double distance = closest.subtract(start).dotProduct(direction);
            distance = MathHelper.clamp(distance, 0, length);

            closest = start.add(direction.multiply(distance));

            closest = new Vec3d(
                    MathHelper.clamp(closest.x, box.minX, box.maxX),
                    MathHelper.clamp(closest.y, box.minY, box.maxY),
                    MathHelper.clamp(closest.z, box.minZ, box.maxZ)
            );
        }

        return closest.squaredDistanceTo(
                start.add(direction.multiply(
                        MathHelper.clamp(
                                closest.subtract(start).dotProduct(direction),
                                0,
                                length
                        )
                ))
        ) <= 1;
    }




    public static List<List<ControlCrystal>> findCrystalLoops(
            Collection<CrystalConnect> connections,
            ControlCrystal target
    ) {
        Map<ControlCrystal, Set<ControlCrystal>> graph = new HashMap<>();

        for (CrystalConnect connection : connections) {
            graph.computeIfAbsent(connection.getFrom(), k -> new HashSet<>())
                    .add(connection.getTo());
        }

        List<List<ControlCrystal>> loops = new ArrayList<>();
        Set<Set<ControlCrystal>> found = new HashSet<>();

        findLoopsDFS(
                target,
                target,
                target,
                graph,
                connections,
                new ArrayList<>(),
                new HashSet<>(),
                loops,
                found
        );

        return loops;
    }

    public static void findLoopsDFS(
            ControlCrystal start,
            ControlCrystal target,
            ControlCrystal current,
            Map<ControlCrystal, Set<ControlCrystal>> graph,
            Collection<CrystalConnect> connects,
            List<ControlCrystal> path,
            Set<ControlCrystal> visited,
            List<List<ControlCrystal>> loops,
            Set<Set<ControlCrystal>> found
    ) {
        path.add(current);
        visited.add(current);

        if (current.equals(target)) {
            if (path.size() >= 2) {
                Set<ControlCrystal> loop = new HashSet<>(path);

                if (found.add(loop)) {
                    loops.add(new ArrayList<>(path));
                }
            }
        } else {
            for (ControlCrystal next : graph.getOrDefault(current, Set.of())) {

                if (visited.contains(next)) continue;

                boolean validEdge = connects.stream().anyMatch(connect ->
                        connect.getFrom().equals(current)
                                && connect.getTo().equals(next)
                                && connect.getMode() == CrystalConnect.Mode.Control_Zone
                );

                if (!validEdge) continue;

                findLoopsDFS(
                        start, target, next, graph, connects,
                        path, visited, loops, found
                );
            }
        }

        path.removeLast();
        visited.remove(current);
    }

    


}
