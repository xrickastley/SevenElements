package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.RecipeGenerator;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.registry.RegistryWrapper;

public class SevenElementsRecipeProvider extends FabricRecipeProvider {
	public SevenElementsRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected RecipeGenerator getRecipeGenerator(WrapperLookup registryLookup, RecipeExporter exporter) {
		return new SevenElementsRecipeGenerator(registryLookup, exporter);
	}

	@Override
	public String getName() {
		return "Recipes";
	}
}
