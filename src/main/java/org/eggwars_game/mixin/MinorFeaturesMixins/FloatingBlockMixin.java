
package org.eggwars_game.mixin.MinorFeaturesMixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.ActionResult;
import net.minecraft.registry.entry.RegistryEntry;
import org.eggwars_game.eggwars_mod.modThings.FloatingPlacementContext;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockItem.class)
public class FloatingBlockMixin {

    @WrapMethod(method = "place")
    private ActionResult floating$place(
            ItemPlacementContext context,
            Operation<ActionResult> original
    ) {
        boolean previous = FloatingPlacementContext.isFloating();

        try {
            var registry = context.getWorld()
                    .getRegistryManager()
                    .get(RegistryKeys.ENCHANTMENT);

            RegistryEntry<Enchantment> floating = registry
                    .getEntry(Identifier.of("eggwars", "floating"))
                    .orElse(null);

            boolean hasFloating = floating != null &&
                    EnchantmentHelper.getLevel(
                            floating,
                            context.getStack()
                    ) > 0;

            FloatingPlacementContext.setFloating(hasFloating);

            return original.call(context);
        } finally {
            FloatingPlacementContext.setFloating(previous);
        }
    }
}
