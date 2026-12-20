package io.github.xrickastley.sevenelements.datagen;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import io.github.xrickastley.sevenelements.data.recipe.SmithingModificationRecipeJsonBuilder;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.registry.SevenElementsItemTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

public final class SevenElementsRecipeGenerator extends RecipeProvider {
	private final HolderGetter<Item> itemLookup;

	SevenElementsRecipeGenerator(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		super(recipes, advancements);

		this.itemLookup = registries.lookupOrThrow(Registries.ITEM);
	}

	@Override
	public void buildRecipes() {
		this.shaped(RecipeCategory.MISC, SevenElementsItems.ELEMENTAL_RUNE, 2)
			.pattern("GPH")
			.pattern("CBA")
			.pattern("D E")
			.define('B', Items.SMOOTH_STONE)
			.define('P', Items.FIRE_CHARGE)
			.define('H', Items.WATER_BUCKET)
			.define('A', Items.WIND_CHARGE)
			.define('E', Items.LIGHTNING_ROD.weathering().unaffected())
			.define('D', ItemTags.LEAVES)
			.define('C', Items.ICE)
			.define('G', ItemTags.STONE_CRAFTING_MATERIALS)
			.unlockedBy(getHasName(SevenElementsItems.ELEMENTAL_RUNE), has(SevenElementsItems.ELEMENTAL_RUNE))
			.save(output);

		// apparently a crafting table, smithing table, enchanting table, etc. are decorations??
		this.shaped(RecipeCategory.DECORATIONS, SevenElementsItems.INFUSION_TABLE, 2)
			.pattern("R")
			.pattern("|")
			.pattern("_")
			.define('R', SevenElementsItems.ELEMENTAL_RUNE)
			.define('|', Items.GOLD_BLOCK)
			.define('_', Items.SMOOTH_STONE_SLAB)
			.unlockedBy(getHasName(SevenElementsItems.INFUSION_TABLE), has(SevenElementsItems.INFUSION_TABLE))
			.save(output);

		this.shaped(RecipeCategory.MISC, SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE, 2)
			.define('#', Items.DIAMOND)
			.define('S', SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE)
			.define('T', Items.TOTEM_OF_UNDYING)
			.define('R', SevenElementsItems.ELEMENTAL_RUNE)
			.pattern("#S#")
			.pattern("#T#")
			.pattern("#R#")
			.unlockedBy(getHasName(SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE), has(SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE))
			.save(output);

		streamSmithingTemplates().forEach(generateSmithingRelatedRecipes(output));
	}

		record SmithingTemplate(Item template, Item ingredient, Identifier id) {};

	private Stream<SmithingTemplate> streamSmithingTemplates() {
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
				.map(this.toSmithingTemplate(SevenElementsItems.ELEMENTAL_RUNE, "_smithing_attunement")),
			Map.of(
					SevenElementsItems.MOONSIGN_ENHANCEMENT_SMITHING_TEMPLATE, SevenElementsItems.TEARDROP_OF_THE_MOON
				)
				.entrySet()
				.stream()
				.map(this.entryToSmithingTemplate("_smithing_alignment"))
		)
		.flatMap(Function.identity());
	}

	private Function<Item, SmithingTemplate> toSmithingTemplate(final Item duplicator, final String recipeIdSuffix) {
		return template -> new SmithingTemplate(template, duplicator, BuiltInRegistries.ITEM.getKey(template).withSuffix(recipeIdSuffix));
	}

	private Function<Map.Entry<? extends Item, ? extends Item>, SmithingTemplate> entryToSmithingTemplate(final String recipeIdSuffix) {
		return entry -> new SmithingTemplate(entry.getKey(), entry.getValue(), BuiltInRegistries.ITEM.getKey(entry.getKey()).withSuffix(recipeIdSuffix));
	}

	private Consumer<SmithingTemplate> generateSmithingRelatedRecipes(final RecipeOutput exporter) {
		return template -> {
			offerSmithingModificationRecipe(exporter, template.template, template.ingredient, template.id);
			offerSpecialSmithingTemplateCopyingRecipe(exporter, template.template, template.ingredient);
		};
	}



	public void offerSmithingModificationRecipe(RecipeOutput exporter, Item template, Item ingredient, Identifier recipeId) {
		SmithingModificationRecipeJsonBuilder
			.smithingModification(
				Ingredient.of(template),
				tag(SevenElementsItemTags.ALL_SMITHABLE),
				Ingredient.of(ingredient),
				RecipeCategory.MISC
			)
			.unlocks(getHasName(template), has(template))
			.save(exporter, ResourceKey.create(Registries.RECIPE, recipeId));
	}

	public void offerSpecialSmithingTemplateCopyingRecipe(RecipeOutput exporter, Item template, Item duplicator) {
		ShapedRecipeBuilder.shaped(this.itemLookup, RecipeCategory.MISC, template, 2)
			.pattern("S")
			.pattern("B")
			.pattern("#")
			.define('S', template)
			.define('B', SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE)
			.define('#', duplicator)
			.unlockedBy(getHasName(template), has(template))
			.save(output);
	}
}
