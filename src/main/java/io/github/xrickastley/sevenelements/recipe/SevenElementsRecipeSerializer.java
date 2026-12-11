package io.github.xrickastley.sevenelements.recipe;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SevenElementsRecipeSerializer {
	public static final RecipeSerializer<SmithingModificationRecipe> SMITHING_MODIFICATION = new SmithingModificationRecipe.Serializer();

	public static void register() {
		register("smithing_modification", SevenElementsRecipeSerializer.SMITHING_MODIFICATION);
	}

	public static <S extends RecipeSerializer<T>, T extends Recipe<?>> void register(String id, S serializer) {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, SevenElements.identifier(id), serializer);
	}
}
