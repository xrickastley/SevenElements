package io.github.xrickastley.sevenelements;

import io.github.xrickastley.sevenelements.datagen.SevenElementsAdvancementProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsBlockTagProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsDamageTypeTagProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsDynamicRegistryProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsElementalReactionTagProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsEntityTypeTagProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsItemTagProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsRecipeProvider;
import io.github.xrickastley.sevenelements.datagen.registry.SevenElementsDamageTypeGenerator;
import io.github.xrickastley.sevenelements.datagen.registry.SevenElementsLootTableGenerator;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

public class SevenElementsDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		final FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(SevenElementsAdvancementProvider::new);
		pack.addProvider(SevenElementsRecipeProvider::new);
		pack.addProvider(SevenElementsDynamicRegistryProvider::new);

		pack.addProvider(SevenElementsBlockTagProvider::new);
		pack.addProvider(SevenElementsDamageTypeTagProvider::new);
		pack.addProvider(SevenElementsElementalReactionTagProvider::new);
		pack.addProvider(SevenElementsEntityTypeTagProvider::new);
		pack.addProvider(SevenElementsItemTagProvider::new);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.DAMAGE_TYPE, SevenElementsDamageTypeGenerator::bootstrap);
	}

	@Override
	public void buildReloadableRegistry(RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.LOOT_TABLE, SevenElementsLootTableGenerator::bootstrap);
	}
}
