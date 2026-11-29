package org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.Crystals;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import org.eggwars_game.eggwars_mod.Utils.NBTUtils;
import org.eggwars_game.eggwars_mod.control_point_crystals.controlcrystals.ControlCrystal;

@Getter @Setter
public class ResourceCrystal extends CrystalComponent {

    // Seconds per resource
    @Setter private float iron_rate = 0;
    @Setter private float gold_rate = 0;
    @Setter private float diamond_rate = 0;
    @Setter private float emerald_rate = 0;

    // Internal timers (ticks)
    private int ironTimer = 0;
    private int goldTimer = 0;
    private int diamondTimer = 0;
    private int emeraldTimer = 0;

    public ResourceCrystal(ControlCrystal crystal) {
        super(crystal);

    }

    private boolean shouldGenerate(float rate, int timer) {return rate > 0 && timer >= Math.max(1, Math.round(rate * 20));}

    public void spawnResource(ControlCrystal crystal, Item resource) {
        var entity = crystal.getEndCrystal();
        var world = entity.getWorld();

        if (world.isClient()) return;

        ItemEntity drop = new ItemEntity(
                world,
                entity.getX(),
                entity.getY() + 1.2,
                entity.getZ(),
                new ItemStack(resource)
        );

        NBTUtils.set(drop, "CrystalOwner", entity.getUuidAsString());

        drop.setNeverDespawn();
        world.spawnEntity(drop);
    }

    @Override
    public void tick(ControlCrystal crystal) {
        if (crystal.getEndCrystal().getWorld().isClient()) return;

        if (iron_rate > 0) {
            ironTimer++;
            if (shouldGenerate(iron_rate, ironTimer)) {
                ironTimer -= Math.max(1, Math.round(iron_rate * 20));
                spawnResource(crystal, Items.IRON_INGOT);
            }
        }

        if (gold_rate > 0) {
            goldTimer++;
            if (shouldGenerate(gold_rate, goldTimer)) {
                goldTimer -= Math.max(1, Math.round(gold_rate * 20));
                spawnResource(crystal, Items.GOLD_INGOT);
            }
        }

        if (diamond_rate > 0) {
            diamondTimer++;
            if (shouldGenerate(diamond_rate, diamondTimer)) {
                diamondTimer -= Math.max(1, Math.round(diamond_rate * 20));
                spawnResource(crystal, Items.DIAMOND);
            }
        }

        if (emerald_rate > 0) {
            emeraldTimer++;
            if (shouldGenerate(emerald_rate, emeraldTimer)) {
                emeraldTimer -= Math.max(1, Math.round(emerald_rate * 20));
                spawnResource(crystal, Items.EMERALD);
            }
        }
    }

    @Override
    public void onBreak(ControlCrystal crystal) {
        var entity = crystal.getEndCrystal();
        var world = entity.getWorld();
        var pos = entity.getBlockPos();

        if (world.isClient()) return;

        Box box = new Box(
                pos.getX() - 1,
                pos.getY() - 1,
                pos.getZ() - 1,
                pos.getX() + 2,
                pos.getY() + 2,
                pos.getZ() + 2
        );

        String crystalId = entity.getUuidAsString();

        var items = world.getEntitiesByClass(
                ItemEntity.class,
                box,
                item -> crystalId.equals(
                        NBTUtils.getString(item, "CrystalOwner")
                )
        );

        for (ItemEntity item : items) {
            item.discard();
        }
    }

}
