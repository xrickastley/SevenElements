package io.github.xrickastley.sevenelements.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.registry.SevenElementsLootTables;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.server.loottable.LootTableGenerator;
import net.minecraft.data.server.loottable.LootTableProvider;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.LootTable.Builder;
import net.minecraft.loot.condition.AllOfLootCondition;
import net.minecraft.loot.condition.KilledByPlayerLootCondition;
import net.minecraft.loot.condition.RandomChanceWithEnchantedBonusLootCondition;
import net.minecraft.loot.condition.SurvivesExplosionLootCondition;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;

public class SevenElementsLootTableProvider extends LootTableProvider {
	public SevenElementsLootTableProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(
			output,
			SevenElementsLootTables.getAll(),
			List.of(
				new LootTableProvider.LootTypeGenerator(BlockContextGenerator::new, LootContextTypes.BLOCK),
				new LootTableProvider.LootTypeGenerator(EntityContextGenerator::new, LootContextTypes.ENTITY)
			),
			registryLookup
		);
	}

	static abstract class BaseLootTableGenerator implements LootTableGenerator {
		final RegistryWrapper.WrapperLookup wrapperLookup;

		BaseLootTableGenerator(RegistryWrapper.WrapperLookup wrapperLookup) {
			this.wrapperLookup = wrapperLookup;
		}
	}

	static class EntityContextGenerator extends BaseLootTableGenerator {
		EntityContextGenerator(RegistryWrapper.WrapperLookup wrapperLookup) {
			super(wrapperLookup);
		}

		@Override
		public void accept(BiConsumer<RegistryKey<LootTable>, Builder> lootTableBiConsumer) {
			lootTableBiConsumer.accept(
				SevenElementsLootTables.WILDERNESS_SPECIAL_ENTITY,
				LootTable.builder()
					.pool(
						LootPool.builder()
							.with(
								ItemEntry.builder(SevenElementsItems.MOONSIGN_ENHANCEMENT_SMITHING_TEMPLATE)
							)
							.conditionally(
								AllOfLootCondition.builder(
									KilledByPlayerLootCondition.builder(),
									RandomChanceWithEnchantedBonusLootCondition.builder(
										this.wrapperLookup,
										0.025f,
										0.01f
									)
								)
							)
					)
					.pool(
						LootPool.builder()
							.with(
								ItemEntry.builder(SevenElementsItems.TEARDROP_OF_THE_MOON)
							)
							.conditionally(
								AllOfLootCondition.builder(
									KilledByPlayerLootCondition.builder(),
									RandomChanceWithEnchantedBonusLootCondition.builder(
										this.wrapperLookup,
										0.15f,
										0.01f
									)
								)
							)
					)
					.randomSequenceId(SevenElements.identifier("entities/special/wilderness"))
			);
		}
	}

	static class BlockContextGenerator extends BaseLootTableGenerator {	
		BlockContextGenerator(RegistryWrapper.WrapperLookup wrapperLookup) {
			super(wrapperLookup);
		}
		
		@Override
		public void accept(BiConsumer<RegistryKey<LootTable>, Builder> lootTableBiConsumer) {
			lootTableBiConsumer.accept(
				SevenElementsLootTables.INFUSION_TABLE_BLOCK,
				LootTable.builder()
					.pool(
						LootPool.builder()
							.with(ItemEntry.builder(SevenElementsItems.INFUSION_TABLE))
							.conditionally(SurvivesExplosionLootCondition.builder())
					)
					.randomSequenceId(SevenElements.identifier("blocks/infusion_table"))
			);
		}
	}
}
