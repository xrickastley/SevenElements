package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.advancement.criterion.ElementalInfusionCriterion;
import io.github.xrickastley.sevenelements.advancement.criterion.PerformAttunementCriterion;
import io.github.xrickastley.sevenelements.block.SevenElementsBlocks;
import io.github.xrickastley.sevenelements.component.ElementalAttributeComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.ItemUsedOnLocationTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class SevenElementsAdvancementProvider extends FabricAdvancementProvider {
	public SevenElementsAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	public void generateAdvancement(HolderLookup.Provider registryLookup, Consumer<AdvancementHolder> consumer) {
		final AdvancementHolder root = Advancement.Builder.recipeAdvancement()
			.display(
				Items.NETHER_STAR,
				Component.translatable("advancements.seven-elements.root.title"),
				Component.translatable("advancements.seven-elements.root.description"),
				Identifier.withDefaultNamespace("gui/advancements/backgrounds/stone"),
				AdvancementType.TASK,
				true,
				true,
				false
			)
			.addCriterion("infusion_table", InventoryChangeTrigger.TriggerInstance.hasItems(SevenElementsItems.INFUSION_TABLE))
			.save(consumer, SevenElements.identifier("root").toString());

		final AdvancementHolder elemental_awakening = Advancement.Builder.recipeAdvancement()
			.parent(root)
			.display(
				SevenElementsItems.INFUSION_TABLE,
				Component.translatable("advancements.seven-elements.elemental_awakening.title"),
				Component.translatable("advancements.seven-elements.elemental_awakening.description"),
				null,
				AdvancementType.TASK,
				true,
				true,
				false
			)
			.addCriterion("place_infusion_table", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(SevenElementsBlocks.INFUSION_TABLE))
			.save(consumer, SevenElements.identifier("elemental_awakening").toString());

		final AdvancementHolder power_of_the_elements = Advancement.Builder.recipeAdvancement()
			.parent(elemental_awakening)
			.display(
				SevenElementsItems.INFUSION_TABLE,
				Component.translatable("advancements.seven-elements.power_of_the_elements.title"),
				Component.translatable("advancements.seven-elements.power_of_the_elements.description"),
				null,
				AdvancementType.TASK,
				true,
				true,
				false
			)
			.addCriterion("infuse_item", ElementalInfusionCriterion.Conditions.infusion())
			.save(consumer, SevenElements.identifier("power_of_the_elements").toString());

		final AdvancementHolder elements_reborn = Advancement.Builder.recipeAdvancement()
			.parent(power_of_the_elements)
			.display(
				SevenElementsItems.INFUSION_TABLE,
				Component.translatable("advancements.seven-elements.elements_reborn.title"),
				Component.translatable("advancements.seven-elements.elements_reborn.description"),
				null,
				AdvancementType.TASK,
				true,
				true,
				false
			)
			.addCriterion("obtain_template", InventoryChangeTrigger.TriggerInstance.hasItems(SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE))
			.save(consumer, SevenElements.identifier("elements_reborn").toString());

		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.PYRO_ATTUNEMENT_SMITHING_TEMPLATE, "this_is_fine", "perform_pyro_attunement", Element.PYRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.HYDRO_ATTUNEMENT_SMITHING_TEMPLATE, "shipwreck_sailor_experience", "perform_hydro_attunement", Element.HYDRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.ANEMO_ATTUNEMENT_SMITHING_TEMPLATE, "fly_like_a_feather", "perform_anemo_attunement", Element.ANEMO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.ELECTRO_ATTUNEMENT_SMITHING_TEMPLATE, "stormy_execution", "perform_electro_attunement", Element.ELECTRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.DENDRO_ATTUNEMENT_SMITHING_TEMPLATE, "let_it_grow", "perform_dendro_attunement", Element.DENDRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.CRYO_ATTUNEMENT_SMITHING_TEMPLATE, "freeze", "perform_cryo_attunement", Element.CRYO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.GEO_ATTUNEMENT_SMITHING_TEMPLATE, "the_wrath_of_the_rock", "perform_geo_attunement", Element.GEO, consumer);

		Advancement.Builder.recipeAdvancement()
			.parent(power_of_the_elements)
			.display(
				SevenElementsItems.TEARDROP_OF_THE_MOON,
				Component.translatable("advancements.seven-elements.the_eternal_trilune.title"),
				TextHelper.join(
					Component.translatable("advancements.seven-elements.the_eternal_trilune.description.0"),
					Component.translatable("symbols.seven-elements.elemental_attribute.seven-elements.moonsign")
						.withColor(Colors.MOONSIGN.asRGB())
						.append(" ")
						.append(ElementalAttributes.MOONSIGN.getName()),
					Component.translatable("advancements.seven-elements.the_eternal_trilune.description.1")
				),
				null,
				AdvancementType.GOAL,
				true,
				true,
				true
			)
			.addCriterion(
				"has_moonsign_aligned_weapon",
				InventoryChangeTrigger.TriggerInstance.hasItems(
					ItemPredicate.Builder.item()
						.withComponents(
							DataComponentMatchers.Builder.components()
								.exact(
									DataComponentExactPredicate.expect(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT, new ElementalAttributeComponent(ElementalAttributes.MOONSIGN))
								)
								.build()
						)
				)
			)
			.save(consumer, SevenElements.identifier("the_eternal_trilune").toString());
	}



	private AdvancementHolder generateInfusionAdvancement(AdvancementHolder parent, Item display, String id, String criteriaId, Element attunementElement, Consumer<AdvancementHolder> consumer) {
		final Identifier advId = SevenElements.identifier(id);

		return Advancement.Builder.recipeAdvancement()
			.parent(parent)
			.display(
				display,
				Component.translatable(Util.makeDescriptionId("advancements", advId.withSuffix("/title"))),
				Component.translatable(Util.makeDescriptionId("advancements", advId.withSuffix("/description"))),
				null,
				AdvancementType.GOAL,
				true,
				false,
				true
			)
			.addCriterion(criteriaId, PerformAttunementCriterion.Conditions.attunement(attunementElement))
			.save(consumer, advId.toString());
	}
}
