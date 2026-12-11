package io.github.xrickastley.sevenelements.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.registry.SevenElementsLootTables;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;

public class SevenElementsLootTableProvider extends LootTableProvider {
	public SevenElementsLootTableProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(
			output,
			SevenElementsLootTables.getAll(),
			List.of(
				new LootTableProvider.SubProviderEntry(BlockContextGenerator::new, LootContextParamSets.BLOCK),
				new LootTableProvider.SubProviderEntry(EntityContextGenerator::new, LootContextParamSets.ENTITY)
			),
			registryLookup
		);
	}

	static abstract class BaseLootTableGenerator implements LootTableSubProvider {
		final HolderLookup.Provider wrapperLookup;

		BaseLootTableGenerator(HolderLookup.Provider wrapperLookup) {
			this.wrapperLookup = wrapperLookup;
		}
	}

	static class EntityContextGenerator extends BaseLootTableGenerator {
		EntityContextGenerator(HolderLookup.Provider wrapperLookup) {
			super(wrapperLookup);
		}

		@Override
		public void generate(BiConsumer<ResourceKey<LootTable>, Builder> lootTableBiConsumer) {
			lootTableBiConsumer.accept(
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
										this.wrapperLookup,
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
										this.wrapperLookup,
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
		BlockContextGenerator(HolderLookup.Provider wrapperLookup) {
			super(wrapperLookup);
		}

		@Override
		public void generate(BiConsumer<ResourceKey<LootTable>, Builder> lootTableBiConsumer) {
			lootTableBiConsumer.accept(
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
