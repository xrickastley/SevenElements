package io.github.xrickastley.sevenelements.registry;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class SevenElementsLootTables {
	private static final Set<ResourceKey<LootTable>> LOOT_TABLES = new HashSet<>();
	private static final Set<ResourceKey<LootTable>> LOOT_TABLES_READ_ONLY = Collections.unmodifiableSet(LOOT_TABLES);

	public static final ResourceKey<LootTable> INFUSION_TABLE_BLOCK = of("blocks/infusion_table");

	public static final ResourceKey<LootTable> WILDERNESS_SPECIAL_ENTITY = of("entities/special/wilderness");

	private static ResourceKey<LootTable> of(String id) {
		final ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, SevenElements.identifier(id));

		SevenElementsLootTables.LOOT_TABLES.add(key);

		return key;
	}

	public static Set<ResourceKey<LootTable>> getAll() {
		return SevenElementsLootTables.LOOT_TABLES_READ_ONLY;
	}
}
