package io.github.xrickastley.sevenelements.data.server.recipe;

import java.util.LinkedHashMap;
import java.util.Map;

import io.github.xrickastley.sevenelements.recipe.SmithingModificationRecipe;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.util.Identifier;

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

	public void offerTo(RecipeExporter exporter, String recipeId) {
		this.offerTo(exporter, Identifier.of(recipeId));
	}

	public void offerTo(RecipeExporter exporter, Identifier recipeId) {
		this.validate(recipeId);

		final Advancement.Builder builder = exporter.getAdvancementBuilder()
			.criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeId))
			.rewards(AdvancementRewards.Builder.recipe(recipeId))
			.criteriaMerger(AdvancementRequirements.CriterionMerger.OR);

		this.criteria.forEach(builder::criterion);

		final SmithingModificationRecipe smithingTransformRecipe = new SmithingModificationRecipe(this.template, this.base, this.addition);
		
		exporter.accept(recipeId, smithingTransformRecipe, builder.build(recipeId.withPrefixedPath("recipes/" + this.category.getName() + "/")));
	}

	private void validate(Identifier recipeId) {
		if (this.criteria.isEmpty()) {
			throw new IllegalStateException("No way of obtaining recipe " + recipeId);
		}
	}
	
}
