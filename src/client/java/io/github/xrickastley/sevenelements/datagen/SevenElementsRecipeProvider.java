package io.github.xrickastley.sevenelements.datagen;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import io.github.xrickastley.sevenelements.data.server.recipe.SmithingModificationRecipeJsonBuilder;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.registry.SevenElementsItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

public class SevenElementsRecipeProvider extends FabricRecipeProvider {
	public SevenElementsRecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	public void generate(RecipeExporter exporter) {
		ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, SevenElementsItems.ELEMENTAL_RUNE, 2)
			.pattern("GPH")
			.pattern("CBA")
			.pattern("D E")
			.input('B', Items.SMOOTH_STONE)
			.input('P', Items.FIRE_CHARGE)
			.input('H', Items.WATER_BUCKET)
			.input('A', Items.WIND_CHARGE)
			.input('E', Items.LIGHTNING_ROD)
			.input('D', ItemTags.LEAVES)
			.input('C', Items.ICE)
			.input('G', ItemTags.STONE_CRAFTING_MATERIALS)
			.criterion(hasItem(SevenElementsItems.ELEMENTAL_RUNE), conditionsFromItem(SevenElementsItems.ELEMENTAL_RUNE))
			.offerTo(exporter);

		// apparently a crafting table, smithing table, enchanting table, etc. are decorations??
		ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, SevenElementsItems.INFUSION_TABLE, 2)
			.pattern("R")
			.pattern("|")
			.pattern("_")
			.input('R', SevenElementsItems.ELEMENTAL_RUNE)
			.input('|', Items.GOLD_BLOCK)
			.input('_', Items.SMOOTH_STONE_SLAB)
			.criterion(hasItem(SevenElementsItems.INFUSION_TABLE), conditionsFromItem(SevenElementsItems.INFUSION_TABLE))
			.offerTo(exporter);

		ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE, 2)
			.input('#', Items.DIAMOND)
			.input('S', SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE)
			.input('T', Items.TOTEM_OF_UNDYING)
			.input('R', SevenElementsItems.ELEMENTAL_RUNE)
			.pattern("#S#")
			.pattern("#T#")
			.pattern("#R#")
			.criterion(hasItem(SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE), conditionsFromItem(SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE))
			.offerTo(exporter);

		streamSmithingTemplates().forEach(generateSmithingRelatedRecipes(exporter));
	}

	record SmithingTemplate(Item template, Item ingredient, Identifier id) {};

	private static Stream<SmithingTemplate> streamSmithingTemplates() {
		return Stream.of(
			Stream.of(
					SevenElementsItems.PYRO_ATTUNEMENT_SMITHING_TEMPLATE,
					SevenElementsItems.HYDRO_ATTUNEMENT_SMITHING_TEMPLATE,
					SevenElementsItems.ANEMO_ATTUNEMENT_SMITHING_TEMPLATE,
					SevenElementsItems.ELECTRO_ATTUNEMENT_SMITHING_TEMPLATE,
					SevenElementsItems.DENDRO_ATTUNEMENT_SMITHING_TEMPLATE,
					SevenElementsItems.CRYO_ATTUNEMENT_SMITHING_TEMPLATE,
					SevenElementsItems.GEO_ATTUNEMENT_SMITHING_TEMPLATE
				)
				.map(toSmithingTemplate(SevenElementsItems.ELEMENTAL_RUNE, "_smithing_attunement")),
			Map.of(
					SevenElementsItems.MOONSIGN_ENHANCEMENT_SMITHING_TEMPLATE, SevenElementsItems.TEARDROP_OF_THE_MOON
				)
				.entrySet()
				.stream()
				.map(entryToSmithingTemplate("_smithing_alignment"))
		)
		.flatMap(Function.identity());
	}

	private static Function<Item, SmithingTemplate> toSmithingTemplate(final Item duplicator, final String recipeIdSuffix) {
		return template -> new SmithingTemplate(template, duplicator, Registries.ITEM.getId(template).withSuffixedPath(recipeIdSuffix));
	}

	private static Function<Map.Entry<Item, Item>, SmithingTemplate> entryToSmithingTemplate(final String recipeIdSuffix) {
		return entry -> new SmithingTemplate(entry.getKey(), entry.getValue(), Registries.ITEM.getId(entry.getKey()).withSuffixedPath(recipeIdSuffix));
	}

	private static Consumer<SmithingTemplate> generateSmithingRelatedRecipes(final RecipeExporter exporter) {
		return template -> {
			offerSmithingModificationRecipe(exporter, template.template, template.ingredient, template.id);
			offerSpecialSmithingTemplateCopyingRecipe(exporter, template.template, template.ingredient);
		};
	}



	public static void offerSmithingModificationRecipe(RecipeExporter exporter, Item template, Item ingredient, Identifier recipeId) {
		SmithingModificationRecipeJsonBuilder
			.create(
				RecipeCategory.MISC,
				Ingredient.ofItems(template),
				Ingredient.fromTag(SevenElementsItemTags.ALL_SMITHABLE),
				Ingredient.ofItems(ingredient)
			)
			.criterion(hasItem(template), conditionsFromItem(template))
			.offerTo(exporter, recipeId);
	}

	public static void offerSpecialSmithingTemplateCopyingRecipe(RecipeExporter exporter, Item template, Item duplicator) {
		ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, template, 2)
			.pattern("S")
			.pattern("B")
			.pattern("#")
			.input('S', template)
			.input('B', SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE)
			.input('#', duplicator)
			.criterion(hasItem(template), conditionsFromItem(template))
			.offerTo(exporter);
	}
}
