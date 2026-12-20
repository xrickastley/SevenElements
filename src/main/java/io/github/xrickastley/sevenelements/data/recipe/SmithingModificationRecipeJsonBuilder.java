package io.github.xrickastley.sevenelements.data.recipe;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.recipe.SmithingModificationRecipe;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public class SmithingModificationRecipeJsonBuilder {
	private final RecipeCategory category;
	private final Ingredient template;
	private final Ingredient base;
	private final @Nullable Ingredient addition;
	private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();

	public SmithingModificationRecipeJsonBuilder(RecipeCategory category, Ingredient template, Ingredient base, @Nullable Ingredient addition) {
		this.category = category;
		this.template = template;
		this.base = base;
		this.addition = addition;
	}

	public static SmithingModificationRecipeJsonBuilder smithingModification(Ingredient template, Ingredient base, @Nullable Ingredient addition, RecipeCategory category) {
		return new SmithingModificationRecipeJsonBuilder(category, template, base, addition);
	}

	public SmithingModificationRecipeJsonBuilder unlocks(String name, Criterion<?> criterion) {
		this.advancementBuilder.unlockedBy(name, criterion);
		return this;
	}

	public void save(RecipeOutput exporter, ResourceKey<Recipe<?>> recipeId) {
		final SmithingModificationRecipe smithingModificationRecipe = new SmithingModificationRecipe(new Recipe.CommonInfo(true), this.template, this.base, Optional.ofNullable(this.addition));

		exporter.accept(recipeId, smithingModificationRecipe, advancementBuilder.build(exporter, recipeId, this.category));
	}
}
