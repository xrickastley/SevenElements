package io.github.xrickastley.sevenelements.registry;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class SevenElementsLootTables {
	private static final Set<RegistryKey<LootTable>> LOOT_TABLES = new HashSet<>();
	private static final Set<RegistryKey<LootTable>> LOOT_TABLES_READ_ONLY = Collections.unmodifiableSet(LOOT_TABLES);

	public static final RegistryKey<LootTable> INFUSION_TABLE_BLOCK = of("blocks/infusion_table");
	
	public static final RegistryKey<LootTable> WILDERNESS_SPECIAL_ENTITY = of("entities/special/wilderness");

	private static RegistryKey<LootTable> of(String id) {
		final RegistryKey<LootTable> key = RegistryKey.of(RegistryKeys.LOOT_TABLE, SevenElements.identifier(id));

		SevenElementsLootTables.LOOT_TABLES.add(key);

		return key;
	}

	public static Set<RegistryKey<LootTable>> getAll() {
		return SevenElementsLootTables.LOOT_TABLES_READ_ONLY;
	}
}
