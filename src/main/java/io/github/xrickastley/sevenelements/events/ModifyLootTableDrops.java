package io.github.xrickastley.sevenelements.events;

import java.util.List;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContext;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Ported from Fabric API 0.125.3+1.21.6, LootTableEvents#MODIFY_DROPS
 */
@FunctionalInterface
public interface ModifyLootTableDrops {
	public static Event<ModifyLootTableDrops> EVENT = EventFactory.createArrayBacked(ModifyLootTableDrops.class,
		listeners -> (entry, context, drops) -> {
			for (final ModifyLootTableDrops listener : listeners) listener.modifyLootTableDrops(entry, context, drops);
		}
	);

	/**
	 * Called after a loot table is finished generating drops.
	 * @param entry The loot table's registry entry.
	 * @param context The loot context for the current drops.
	 * @param drops The list of drops from the loot table. This list is <b>mutable</b>, meaning
	 * items may be added to the list of dropped items. 
	 */
	public void modifyLootTableDrops(RegistryEntry<LootTable> entry, LootContext context, List<ItemStack> drops);
}
