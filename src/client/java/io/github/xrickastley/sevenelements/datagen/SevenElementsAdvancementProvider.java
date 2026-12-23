package io.github.xrickastley.sevenelements.datagen;

import java.util.function.Consumer;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.advancement.criterion.ElementalInfusionCriterion;
import io.github.xrickastley.sevenelements.advancement.criterion.PerformAttunementCriterion;
import io.github.xrickastley.sevenelements.block.SevenElementsBlocks;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.item.SevenElementsItems;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementFrame;
import net.minecraft.advancement.criterion.InventoryChangedCriterion;
import net.minecraft.advancement.criterion.ItemCriterion;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public class SevenElementsAdvancementProvider extends FabricAdvancementProvider {
	public SevenElementsAdvancementProvider(FabricDataOutput output) {
		super(output);
	}

	@Override
	public void generateAdvancement(Consumer<AdvancementEntry> consumer) {
		final AdvancementEntry root = Advancement.Builder.createUntelemetered()
			.display(
				Items.NETHER_STAR,
				Text.translatable("advancements.seven-elements.root.title"),
				Text.translatable("advancements.seven-elements.root.description"),
				Identifier.of(Identifier.DEFAULT_NAMESPACE, "textures/gui/advancements/backgrounds/stone.png"),
				AdvancementFrame.TASK,
				true,
				true,
				false
			)
			.criterion("infusion_table", InventoryChangedCriterion.Conditions.items(SevenElementsItems.INFUSION_TABLE))
			.build(consumer, SevenElements.identifier("root").toString());

		final AdvancementEntry elemental_awakening = Advancement.Builder.createUntelemetered()
			.parent(root)
			.display(
				SevenElementsItems.INFUSION_TABLE,
				Text.translatable("advancements.seven-elements.elemental_awakening.title"),
				Text.translatable("advancements.seven-elements.elemental_awakening.description"),
				null,
				AdvancementFrame.TASK,
				true,
				true,
				false
			)
			.criterion("place_infusion_table", ItemCriterion.Conditions.createPlacedBlock(SevenElementsBlocks.INFUSION_TABLE))
			.build(consumer, SevenElements.identifier("elemental_awakening").toString());

		final AdvancementEntry power_of_the_elements = Advancement.Builder.createUntelemetered()
			.parent(elemental_awakening)
			.display(
				SevenElementsItems.INFUSION_TABLE,
				Text.translatable("advancements.seven-elements.power_of_the_elements.title"),
				Text.translatable("advancements.seven-elements.power_of_the_elements.description"),
				null,
				AdvancementFrame.TASK,
				true,
				true,
				false
			)
			.criterion("infuse_item", ElementalInfusionCriterion.Conditions.infusion())
			.build(consumer, SevenElements.identifier("power_of_the_elements").toString());

		final AdvancementEntry elements_reborn = Advancement.Builder.createUntelemetered()
			.parent(power_of_the_elements)
			.display(
				SevenElementsItems.INFUSION_TABLE,
				Text.translatable("advancements.seven-elements.elements_reborn.title"),
				Text.translatable("advancements.seven-elements.elements_reborn.description"),
				null,
				AdvancementFrame.TASK,
				true,
				true,
				false
			)
			.criterion("obtain_template", InventoryChangedCriterion.Conditions.items(SevenElementsItems.ELEMENTAL_ATTUNEMENT_SMITHING_TEMPLATE))
			.build(consumer, SevenElements.identifier("elements_reborn").toString());

		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.PYRO_ATTUNEMENT_SMITHING_TEMPLATE, "this_is_fine", "perform_pyro_attunement", Element.PYRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.HYDRO_ATTUNEMENT_SMITHING_TEMPLATE, "shipwreck_sailor_experience", "perform_hydro_attunement", Element.HYDRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.ANEMO_ATTUNEMENT_SMITHING_TEMPLATE, "fly_like_a_feather", "perform_anemo_attunement", Element.ANEMO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.ELECTRO_ATTUNEMENT_SMITHING_TEMPLATE, "stormy_execution", "perform_electro_attunement", Element.ELECTRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.DENDRO_ATTUNEMENT_SMITHING_TEMPLATE, "let_it_grow", "perform_dendro_attunement", Element.DENDRO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.CRYO_ATTUNEMENT_SMITHING_TEMPLATE, "freeze", "perform_cryo_attunement", Element.CRYO, consumer);
		this.generateInfusionAdvancement(elements_reborn, SevenElementsItems.GEO_ATTUNEMENT_SMITHING_TEMPLATE, "the_wrath_of_the_rock", "perform_geo_attunement", Element.GEO, consumer);

		Advancement.Builder.createUntelemetered()
			.parent(power_of_the_elements)
			.display(
				SevenElementsItems.TEARDROP_OF_THE_MOON,
				Text.translatable("advancements.seven-elements.the_eternal_trilune.title"),
				TextHelper.join(
					Text.translatable("advancements.seven-elements.the_eternal_trilune.description.0"),
					Text.translatable("symbols.seven-elements.elemental_attribute.seven-elements.moonsign")
						.styled(style -> style.withColor(Colors.MOONSIGN.asTextColor()))
						.append(" ")
						.append(ElementalAttributes.MOONSIGN.getName()),
					Text.translatable("advancements.seven-elements.the_eternal_trilune.description.1")
				),
				null,
				AdvancementFrame.GOAL,
				true,
				true,
				true
			)
			.criterion(
				"has_moonsign_aligned_weapon",
				InventoryChangedCriterion.Conditions.items(
					ItemPredicate.Builder.create()
						.nbt(this.generateMoonsignNbtPath())
						.build()
				)
			)
			.build(consumer, SevenElements.identifier("the_eternal_trilune").toString());
	}



	private AdvancementEntry generateInfusionAdvancement(AdvancementEntry parent, Item display, String id, String criteriaId, Element attunementElement, Consumer<AdvancementEntry> consumer) {
		final Identifier advId = SevenElements.identifier(id);

		return Advancement.Builder.createUntelemetered()
			.parent(parent)
			.display(
				display,
				Text.translatable(Util.createTranslationKey("advancements", advId.withSuffixedPath("/title"))),
				Text.translatable(Util.createTranslationKey("advancements", advId.withSuffixedPath("/description"))),
				null,
				AdvancementFrame.GOAL,
				true,
				false,
				true
			)
			.criterion(criteriaId, PerformAttunementCriterion.Conditions.attunement(attunementElement))
			.build(consumer, advId.toString());
	}

	private NbtCompound generateMoonsignNbtPath() {
		final NbtCompound elemental_attribute = new NbtCompound();
		final NbtCompound attribute_component = new NbtCompound();
		final NbtElement attribute = ElementalAttribute.NON_ENTRY_REGISTRY_CODEC
			.encodeStart(NbtOps.INSTANCE, ElementalAttributes.MOONSIGN)
			.result()
			.get();

		attribute_component.put("attribute", attribute);
		elemental_attribute.put("seven-elements:elemental_attribute", attribute_component);

		return elemental_attribute;
	}
}
