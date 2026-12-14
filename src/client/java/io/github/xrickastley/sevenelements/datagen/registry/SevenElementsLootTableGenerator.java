package io.github.xrickastley.sevenelements.datagen.registry;

import java.util.List;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.registry.SevenElementsLootTables;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;

public class SevenElementsLootTableGenerator extends LootTableProvider {
	private SevenElementsLootTableGenerator() {
		super(
			SevenElementsLootTables.getAll(),
			List.of(
				new LootTableProvider.SubProviderEntry(BlockContextGenerator::new, LootContextParamSets.BLOCK),
				new LootTableProvider.SubProviderEntry(EntityContextGenerator::new, LootContextParamSets.ENTITY)
			)
		);
	}

	public static void bootstrap(BootstrapContext<LootTable> registry) {
		new SevenElementsLootTableGenerator()
			.run(registry);
	}

	static abstract class BaseLootTableGenerator implements LootTableSubProvider {
		final LootTableSubProvider.Context output;
		final HolderGetter<Enchantment> enchantments;

		BaseLootTableGenerator(final LootTableSubProvider.Context output) {
			this.output = output;
			this.enchantments = output.lookup(Registries.ENCHANTMENT);
		}
	}

	static class EntityContextGenerator extends BaseLootTableGenerator {
		EntityContextGenerator(final LootTableSubProvider.Context output) {
			super(output);
		}

		@Override
		public void run() {
			this.output.accept(
				SevenElementsLootTables.WILDERNESS_SPECIAL_ENTITY,
				LootTable.lootTable()
					.withPool(
						LootPool.lootPool()
							.add(
								LootItem.lootTableItem(SevenElementsItems.MOONSIGN_ENHANCEMENT_SMITHING_TEMPLATE)
							)
							.when(
								AllOfCondition.allOf(
									LootItemKilledByPlayerCondition.killedByPlayer(),
									LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
										this.enchantments,
										0.025f,
										0.01f
									)
								)
							)
					)
					.withPool(
						LootPool.lootPool()
							.add(
								LootItem.lootTableItem(SevenElementsItems.TEARDROP_OF_THE_MOON)
							)
							.when(
								AllOfCondition.allOf(
									LootItemKilledByPlayerCondition.killedByPlayer(),
									LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
										this.enchantments,
										0.15f,
										0.01f
									)
								)
							)
					)
					.setRandomSequence(SevenElements.identifier("entities/special/wilderness"))
			);
		}
	}

	static class BlockContextGenerator extends BaseLootTableGenerator {
		BlockContextGenerator(final LootTableSubProvider.Context output) {
			super(output);
		}

		@Override
		public void run() {
			this.output.accept(
				SevenElementsLootTables.INFUSION_TABLE_BLOCK,
				LootTable.lootTable()
					.withPool(
						LootPool.lootPool()
							.add(LootItem.lootTableItem(SevenElementsItems.INFUSION_TABLE))
							.when(ExplosionCondition.survivesExplosion())
					)
					.setRandomSequence(SevenElements.identifier("blocks/infusion_table"))
			);
		}
	}
}
