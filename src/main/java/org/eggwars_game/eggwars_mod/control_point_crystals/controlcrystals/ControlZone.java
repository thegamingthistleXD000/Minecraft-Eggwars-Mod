package org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals;


import lombok.Getter;
import lombok.Setter;
import net.minecraft.util.math.BlockPos;
import org.eggwars_game.GUI.ControlCrystalMenu;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsEntity;
import org.eggwars_game.eggwars_mod.MainGameplay.EggwarsTeam;

import java.util.ArrayList;
import java.util.HashSet;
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
    }

    public ControlZone (zonetype t, EggwarsTeam team, float r, float h, BlockPos o, Set<EggwarsEntity> sources) {
        this(t, team,  sources);

        if (t != zonetype.cone) throw new IllegalArgumentException("ControlZone type must be cone");
        this.radius = r;
        this.height = h;
        this.origin = o;
    }

    public ControlZone (zonetype t, EggwarsTeam team, float r, BlockPos o, Set<EggwarsEntity> sources) {

        this(t, team,  sources);
        if (t != zonetype.sphere) throw new IllegalArgumentException("ControlZone type must be sphere");

        this.radius = r;
        this.origin = o;
    }

    public ControlZone  (zonetype t, EggwarsTeam team, BlockPos c1, BlockPos c2, Set<EggwarsEntity> sources) {
        this(t, team,  sources);

        if (t != zonetype.cuboid) throw new IllegalArgumentException("ControlZone type must be polygon");
        this.cornerverts[0] = c1;
        this.cornerverts[1] = c2;
        float length = (float)Math.abs(c1.getX() - c2.getX());
        float breadth = (float)Math.abs(c1.getZ() - c2.getZ());
        float height = (float)Math.abs(c1.getY() - c2.getY());
        sides[0] = length; sides[1] = breadth; sides[2] =  height;

    }

    public ControlZone(zonetype t, EggwarsTeam team, List<BlockPos> vertices, Set<EggwarsEntity> sources) {
        this(t, team,  sources);
        if (t != zonetype.polygon) throw new IllegalArgumentException("ControlZone type must be polygon");

        this.polyvertices = new ArrayList<>(vertices);
        flattenYvertices();
    }

    public ControlZone(
            zonetype t,
            EggwarsTeam team,
            List<ControlCrystal> vertices,
            Set<EggwarsEntity> sources
    ) {
        this(t, team, sources);

        if (t != zonetype.polygon)
            throw new IllegalArgumentException("ControlZone type must be polygon");

        this.polycrystals = new ArrayList<>(vertices);
        this.polyvertices = polycrystals.stream()
                .map(ControlCrystal::getPosition)
                .collect(Collectors.toCollection(ArrayList::new));

        flattenYvertices();
    }

    @Getter float radius;
    @Getter BlockPos origin;
    @Getter float height;
    @Getter float[] sides = new float [3];
    @Getter public List<BlockPos> polyvertices;
    @Getter public List<ControlCrystal> polycrystals;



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
        if (type != zonetype.polygon) {return false;}
        if (!polyvertices.isEmpty()) {return false;}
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

            // Does the edge cross the horizontal ray from (x,z)?
            if ((zi > z) != (zj > z)) {

                double intersectionX =
                        xi + (z - zi)
                                * (xj - xi)
                                / (zj - zi);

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
