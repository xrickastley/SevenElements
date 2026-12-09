package io.github.xrickastley.sevenelements.data.server.recipe;

import com.google.gson.JsonObject;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.recipe.SevenElementsRecipeSerializer;

import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.CriterionMerger;
import net.minecraft.advancement.criterion.CriterionConditions;
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion;
import net.minecraft.data.server.recipe.CraftingRecipeJsonBuilder;
import net.minecraft.data.server.recipe.RecipeJsonProvider;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.util.Identifier;

public class SmithingModificationRecipeJsonBuilder {
	private final RecipeCategory category;
	private final Ingredient template;
	private final Ingredient base;
	private final Ingredient addition;
	private final Advancement.Builder advancement = Advancement.Builder.createUntelemetered();
	private final RecipeSerializer<?> serializer;

	public SmithingModificationRecipeJsonBuilder(RecipeSerializer<?> serializer, RecipeCategory category, Ingredient template, Ingredient base, Ingredient addition) {
		this.category = category;
		this.template = template;
		this.base = base;
		this.addition = addition;
		this.serializer = serializer;
	}

	public static SmithingModificationRecipeJsonBuilder create(RecipeCategory category, Ingredient template, Ingredient base, Ingredient addition) {
		return new SmithingModificationRecipeJsonBuilder(SevenElementsRecipeSerializer.SMITHING_MODIFICATION, category, template, base, addition);
	}

	public SmithingModificationRecipeJsonBuilder criterion(String name, CriterionConditions criterion) {
		this.advancement.criterion(name, criterion);
		return this;
	}

	public void offerTo(Consumer<RecipeJsonProvider> exporter, String recipeId) {
		this.offerTo(exporter, Identifier.of(Identifier.DEFAULT_NAMESPACE, recipeId));
	}

	public void offerTo(Consumer<RecipeJsonProvider> exporter, Identifier recipeId) {
		this.validate(recipeId);

		this.advancement
			.parent(CraftingRecipeJsonBuilder.ROOT)
			.criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeId))
			.rewards(AdvancementRewards.Builder.recipe(recipeId))
			.criteriaMerger(CriterionMerger.OR);

		exporter.accept(
			new SmithingModificationRecipeJsonBuilder.SmithingModificationRecipeJsonProvider(
				recipeId, this.serializer, this.template, this.base, this.addition, this.advancement, recipeId.withPrefixedPath("recipes/" + this.category.getName() + "/")
			)
		);
	}

	private void validate(Identifier recipeId) {
		if (this.advancement.getCriteria().isEmpty()) {
			throw new IllegalStateException("No way of obtaining recipe " + recipeId);
		}
	}

	public record SmithingModificationRecipeJsonProvider(
		Identifier id, RecipeSerializer<?> type, Ingredient template, Ingredient base, Ingredient addition, Advancement.Builder advancement, Identifier advancementId
	) implements RecipeJsonProvider {
		@Override
		public void serialize(JsonObject json) {
			json.add("template", this.template.toJson());
			json.add("base", this.base.toJson());
			json.add("addition", this.addition.toJson());
		}

		@Override
		public Identifier getRecipeId() {
			return this.id;
		}

		@Override
		public RecipeSerializer<?> getSerializer() {
			return this.type;
		}

		@Override
		public @Nullable JsonObject toAdvancementJson() {
			return this.advancement.toJson();
		}

		@Override
		public @Nullable Identifier getAdvancementId() {
			return this.advancementId;
		}
	}

}
