package io.github.xrickastley.sevenelements.data.server.recipe;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import io.github.xrickastley.sevenelements.recipe.SmithingModificationRecipe;

import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryKey;

public class SmithingModificationRecipeJsonBuilder {
	private final RecipeCategory category;
	private final Ingredient template;
	private final Ingredient base;
	private final Ingredient addition;
	private final Map<String, AdvancementCriterion<?>> criteria = new LinkedHashMap<>();

	public SmithingModificationRecipeJsonBuilder(RecipeCategory category, Ingredient template, Ingredient base, Ingredient addition) {
		this.category = category;
		this.template = template;
		this.base = base;
		this.addition = addition;
	}

	public static SmithingModificationRecipeJsonBuilder create(RecipeCategory category, Ingredient template, Ingredient base, Ingredient addition) {
		return new SmithingModificationRecipeJsonBuilder(category, template, base, addition);
	}

	public SmithingModificationRecipeJsonBuilder criterion(String name, AdvancementCriterion<?> criterion) {
		this.criteria.put(name, criterion);
		return this;
	}

	public void offerTo(RecipeExporter exporter, RegistryKey<Recipe<?>> recipeId) {
		this.validate(recipeId);

		final Advancement.Builder builder = exporter.getAdvancementBuilder()
			.criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeId))
			.rewards(AdvancementRewards.Builder.recipe(recipeId))
			.criteriaMerger(AdvancementRequirements.CriterionMerger.OR);

		this.criteria.forEach(builder::criterion);

		final SmithingModificationRecipe smithingTransformRecipe = new SmithingModificationRecipe(Optional.of(this.template), Optional.of(this.base), Optional.of(this.addition));

		exporter.accept(recipeId, smithingTransformRecipe, builder.build(recipeId.getValue().withPrefixedPath("recipes/" + this.category.getName() + "/")));
	}

	private void validate(RegistryKey<Recipe<?>> recipeKey) {
		if (this.criteria.isEmpty()) {
			throw new IllegalStateException("No way of obtaining recipe " + recipeKey.getValue());
		}
	}

}
