package org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals;


import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;
import org.eggwars_game.eggwars_mod.modThings.Entities.ControlZoneEntity;
import org.eggwars_game.eggwars_mod.modThings.Entities.ModEntities;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


public class ControlZone {

    @Getter private final EggwarsTeam team;
    public BlockPos[] cornerverts =  new BlockPos[2];
    @Setter @Getter private Set<EggwarsEntity> sources;

    public enum zonetype {cylinder, cone, sphere, cuboid, polygon}
    @Getter zonetype type;

    public ControlZone (zonetype t, EggwarsTeam team, Set<EggwarsEntity> sources) {
        this.type = t;
        this.team =  team;
        this.sources = sources;

        System.out.println("controlzone created");

    }

    @Getter @Setter private boolean active = true;


    public void spawnEntity(
            World world,
            EntityType<ControlZoneEntity> entityType
    ) {
        entity = new ControlZoneEntity(entityType, world, this);

        if (!world.isClient()) {
            world.spawnEntity(entity);
        }
    }

    public static ControlZone cone(
            EggwarsTeam team,
            float r,
            float h,
            BlockPos o,
            Set<EggwarsEntity> sources
    ) {
        ControlZone zone = new ControlZone(zonetype.cone, team, sources);
        zone.radius = r;
        zone.height = h;
        zone.origin = o;
        zone.calculateCoveredBlocks();

        return zone;
    }

    public static ControlZone sphere(
            EggwarsTeam team,
            float r,
            BlockPos o,
            Set<EggwarsEntity> sources
    ) {
        ControlZone zone = new ControlZone(zonetype.sphere, team, sources);
        zone.radius = r;
        zone.origin = o;
        zone.calculateCoveredBlocks();

        return zone;
    }

    public static ControlZone cuboid(
            EggwarsTeam team,
            BlockPos c1,
            BlockPos c2,
            Set<EggwarsEntity> sources
    ) {
        ControlZone zone = new ControlZone(zonetype.cuboid, team, sources);
        zone.cornerverts[0] = c1;
        zone.cornerverts[1] = c2;

        float length = (float)Math.abs(c1.getX() - c2.getX());
        float breadth = (float)Math.abs(c1.getZ() - c2.getZ());
        float height = (float)Math.abs(c1.getY() - c2.getY());

        zone.sides[0] = length;
        zone.sides[1] = breadth;
        zone.sides[2] = height;
        zone.calculateCoveredBlocks();

        return zone;
    }

    public static ControlZone polygon(
            EggwarsTeam team,
            List<BlockPos> vertices,
            Set<EggwarsEntity> sources
    ) {
        ControlZone zone = new ControlZone(zonetype.polygon, team, sources);
        zone.polyvertices = new ArrayList<>(vertices);
        zone.flattenYvertices();
        zone.calculateCoveredBlocks();

        return zone;
    }

    public static ControlZone crystalspolygon(
            EggwarsTeam team,
            List<ControlCrystal> vertices,
            Set<EggwarsEntity> sources
    ) {
        ControlZone zone = new ControlZone(zonetype.polygon, team, sources);
        zone.polycrystals = new ArrayList<>(vertices);
        zone.polyvertices = zone.polycrystals.stream()
                .map(ControlCrystal::getPosition)
                .collect(Collectors.toCollection(ArrayList::new));

        zone.flattenYvertices();
        zone.height = 15;

        zone.calculateCoveredBlocks();



        return zone;
    }

    @Getter float radius = 0;
    @Getter BlockPos origin = BlockPos.ORIGIN;
    @Getter float height = 0;
    @Getter float[] sides = new float [3];
    @Getter public List<BlockPos> polyvertices = new ArrayList<>();
    @Getter public List<ControlCrystal> polycrystals = new  ArrayList<>();

    @Getter
    private ControlZoneEntity entity;




    @Getter
    private List<BlockPos> coveredBlocks = new ArrayList<>();



    public void calculateCoveredBlocks() {
        coveredBlocks.clear();

        switch (type) {
            case cone -> calculateConeBlocks();
            case polygon -> calculatePolygonBlocks();
            // Add sphere, cuboid and cylinder when their containment methods exist.
        }


    }

    private void calculateConeBlocks() {
        int r = (int) Math.ceil(radius);
        int h = (int) Math.ceil(height);

        for (int x = origin.getX() - r; x <= origin.getX() + r; x++) {
            for (int y = origin.getY(); y <= origin.getY() + h; y++) {
                for (int z = origin.getZ() - r; z <= origin.getZ() + r; z++) {
                    BlockPos pos = new BlockPos(x, y, z);

                    if (containsBlockCone(pos)) {
                        coveredBlocks.add(pos);
                    }
                }
            }
        }
    }

    private void calculatePolygonBlocks() {
        if (polyvertices == null || polyvertices.isEmpty()) return;

        int minX = polyvertices.stream().mapToInt(BlockPos::getX).min().orElseThrow();
        int maxX = polyvertices.stream().mapToInt(BlockPos::getX).max().orElseThrow();
        int minZ = polyvertices.stream().mapToInt(BlockPos::getZ).min().orElseThrow();
        int maxZ = polyvertices.stream().mapToInt(BlockPos::getZ).max().orElseThrow();

        int topY = polyvertices.getFirst().getY();

        for (int y = topY - (int) height; y <= topY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);

                    if (containsBlockPolygon(pos) || isPolygonBoundaryBlock(pos)) {
                        coveredBlocks.add(pos);
                    }
                }
            }
        }
    }

    private boolean isPolygonBoundaryBlock(BlockPos pos) {
        double px = pos.getX() + 0.5;
        double pz = pos.getZ() + 0.5;

        for (int i = 0; i < polyvertices.size(); i++) {
            BlockPos a = polyvertices.get(i);
            BlockPos b = polyvertices.get((i + 1) % polyvertices.size());

            double ax = a.getX() + 0.5;
            double az = a.getZ() + 0.5;
            double bx = b.getX() + 0.5;
            double bz = b.getZ() + 0.5;

            double cross = (px - ax) * (bz - az) - (pz - az) * (bx - ax);

            if (Math.abs(cross) > 0.5) continue;

            double dot = (px - ax) * (bx - ax) + (pz - az) * (bz - az);
            double lengthSquared = (bx - ax) * (bx - ax) + (bz - az) * (bz - az);

            if (dot >= 0 && dot <= lengthSquared) return true;
        }

        return false;
    }


    public void flattenYvertices (){
        int highestY = polyvertices.stream()
                .mapToInt(BlockPos::getY)
                .max()
                .orElseThrow();

        for (int i = 0; i < polyvertices.size(); i++) {
            BlockPos pos = polyvertices.get(i);

            polyvertices.set(
                    i,
                    new BlockPos(pos.getX(), highestY, pos.getZ())
            );
        }
    }

    public boolean containsBlockPolygon(BlockPos pos) {
        if (type != zonetype.polygon) return false;
        if (polyvertices == null || polyvertices.isEmpty()) return false;

        int topY = polyvertices.getFirst().getY();
        int bottomY = topY - (int) height;

        // Check vertical range
        if (pos.getY() < bottomY || pos.getY() > topY) {
            return false;
        }

        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;

        boolean inside = false;

        for (int i = 0, j = polyvertices.size() - 1;
             i < polyvertices.size();
             j = i++) {

            double xi = polyvertices.get(i).getX();
            double zi = polyvertices.get(i).getZ();

            double xj = polyvertices.get(j).getX();
            double zj = polyvertices.get(j).getZ();

            if ((zi > z) != (zj > z)) {
                double intersectionX =
                        xi + (z - zi) * (xj - xi) / (zj - zi);

                if (x < intersectionX) {
                    inside = !inside;
                }
            }
        }

        return inside;
    }

    public boolean containsBlockCone(BlockPos pos) {
        if  (type != zonetype.cone) {return false;}
        
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;

        double dy = y - (origin.getY() + 0.5);

        // Outside vertical range
        if (dy < 0 || dy > height) {
            return false;
        }

        // Radius at this height
        double radiusAtY = radius * ( 1 - dy / height);

        double dx = x - (origin.getX() + 0.5);
        double dz = z - (origin.getZ() + 0.5);

        double distanceSquared = dx * dx + dz * dz;

        return distanceSquared <= radiusAtY * radiusAtY;
    }


    public void addSource(EggwarsEntity entity) {
        sources.add(entity);
    }

    public void removeSource(EggwarsEntity entity) {
        sources.remove(entity);
    }

    public boolean hasSource(EggwarsEntity entity) {return sources.contains(entity);}


}
