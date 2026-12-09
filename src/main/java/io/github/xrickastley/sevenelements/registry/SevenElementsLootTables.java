package io.github.xrickastley.sevenelements.registry;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.util.Identifier;

public final class SevenElementsLootTables {
	private static final Set<Identifier> LOOT_TABLES = new HashSet<>();
	private static final Set<Identifier> LOOT_TABLES_READ_ONLY = Collections.unmodifiableSet(LOOT_TABLES);

	public static final Identifier INFUSION_TABLE_BLOCK = of("blocks/infusion_table");

	public static final Identifier WILDERNESS_SPECIAL_ENTITY = of("entities/special/wilderness");

	private static Identifier of(String id) {
		final Identifier key = SevenElements.identifier(id);

		SevenElementsLootTables.LOOT_TABLES.add(key);

		return key;
	}

	public static Set<Identifier> getAll() {
		return SevenElementsLootTables.LOOT_TABLES_READ_ONLY;
	}
}
