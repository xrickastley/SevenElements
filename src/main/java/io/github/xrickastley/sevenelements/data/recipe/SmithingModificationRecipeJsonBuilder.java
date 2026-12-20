package io.github.xrickastley.sevenelements.data.recipe;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.recipe.SmithingModificationRecipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public class SmithingModificationRecipeJsonBuilder {
	private final RecipeCategory category;
	private final Ingredient template;
	private final Ingredient base;
	private final @Nullable Ingredient addition;
	private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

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
		this.criteria.put(name, criterion);
		return this;
	}

	public void save(RecipeOutput exporter, ResourceKey<Recipe<?>> recipeId) {
		this.validate(recipeId);

		final Advancement.Builder builder = exporter.advancement()
			.addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
			.rewards(net.minecraft.advancements.AdvancementRewards.Builder.recipe(recipeId))
			.requirements(AdvancementRequirements.Strategy.OR);

		this.criteria.forEach(builder::addCriterion);

		final SmithingModificationRecipe smithingModificationRecipe = new SmithingModificationRecipe(new Recipe.CommonInfo(true), this.template, this.base, Optional.ofNullable(this.addition));

		exporter.accept(recipeId, smithingModificationRecipe, builder.build(recipeId.identifier().withPrefix("recipes/" + this.category.getFolderName() + "/")));
	}

	private void validate(ResourceKey<Recipe<?>> recipeKey) {
		if (this.criteria.isEmpty()) {
			throw new IllegalStateException("No way of obtaining recipe " + recipeKey.identifier());
		}
	}

}
