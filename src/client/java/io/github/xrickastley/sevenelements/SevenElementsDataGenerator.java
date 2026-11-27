package io.github.xrickastley.sevenelements;

import io.github.xrickastley.sevenelements.datagen.SevenElementsAdvancementProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsLootTableProvider;
import io.github.xrickastley.sevenelements.datagen.SevenElementsRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class SevenElementsDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		final FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(SevenElementsAdvancementProvider::new);
		pack.addProvider(SevenElementsLootTableProvider::new);
		pack.addProvider(SevenElementsRecipeProvider::new);
	}
}
