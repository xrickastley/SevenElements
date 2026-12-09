package io.github.xrickastley.sevenelements.recipe;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class SevenElementsRecipeSerializer {
	public static final RecipeSerializer<SmithingModificationRecipe> SMITHING_MODIFICATION = new SmithingModificationRecipe.Serializer();

	public static void register() {
		register("smithing_modification", SevenElementsRecipeSerializer.SMITHING_MODIFICATION);
	}

	public static <S extends RecipeSerializer<T>, T extends Recipe<?>> void register(String id, S serializer) {
		Registry.register(Registries.RECIPE_SERIALIZER, SevenElements.identifier(id), serializer);
	}
}
