package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

public class SevenElementsRecipeProvider extends FabricRecipeProvider {
	public SevenElementsRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected RecipeProvider createRecipeProvider(Provider registryLookup, RecipeOutput exporter) {
		return new SevenElementsRecipeGenerator(registryLookup, exporter);
	}

	@Override
	public String getName() {
		return "Recipes";
	}
}
