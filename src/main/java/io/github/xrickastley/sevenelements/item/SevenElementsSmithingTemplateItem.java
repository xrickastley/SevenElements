package io.github.xrickastley.sevenelements.item;

import java.util.List;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementalAttributeComponent;
import io.github.xrickastley.sevenelements.component.ElementalAttunementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.mixin.SmithingTemplateItemAccessor;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;

public class SevenElementsSmithingTemplateItem extends SmithingTemplateItem {
	private static final Identifier EMPTY_ARMOR_SLOT_HELMET_TEXTURE = SmithingTemplateItemAccessor.getEmptyArmorSlotHelmetTexture();
	private static final Identifier EMPTY_ARMOR_SLOT_CHESTPLATE_TEXTURE = SmithingTemplateItemAccessor.getEmptyArmorSlotChestplateTexture();
	private static final Identifier EMPTY_ARMOR_SLOT_LEGGINGS_TEXTURE = SmithingTemplateItemAccessor.getEmptyArmorSlotLeggingsTexture();
	private static final Identifier EMPTY_ARMOR_SLOT_BOOTS_TEXTURE = SmithingTemplateItemAccessor.getEmptyArmorSlotBootsTexture();
	private static final Identifier EMPTY_SLOT_AXE_TEXTURE = SmithingTemplateItemAccessor.getEmptySlotAxeTexture();
	private static final Identifier EMPTY_SLOT_SWORD_TEXTURE = SmithingTemplateItemAccessor.getEmptySlotSwordTexture();
	private static final Identifier EMPTY_SLOT_SPEAR_TEXTURE = SmithingTemplateItemAccessor.getEmptySlotSpearTexture();
	private static final Identifier EMPTY_SLOT_TRIDENT_TEXTURE = SevenElements.identifier("container/slot/trident");
	private static final Identifier EMPTY_SLOT_MACE_TEXTURE = SevenElements.identifier("container/slot/mace");
	private static final Identifier EMPTY_SLOT_RUNE_TEXTURE = SevenElements.identifier("container/slot/rune");
	static final Identifier EMPTY_SLOT_TEARDROP_TEXTURE = SevenElements.identifier("container/slot/teardrop");

	private final Component titleText;
	private final DataComponentPatch changes;

	private SevenElementsSmithingTemplateItem(
		DataComponentPatch changes,
		Component appliesToText,
		Component ingredientsText,
		Component titleText,
		Component baseSlotDescriptionText,
		Component additionsSlotDescriptionText,
		List<Identifier> emptyBaseSlotTextures,
		List<Identifier> emptyAdditionsSlotTextures,
		Properties settings
	) {
		super(
			appliesToText,
			ingredientsText,
			baseSlotDescriptionText,
			additionsSlotDescriptionText,
			emptyBaseSlotTextures,
			emptyAdditionsSlotTextures,
			settings
		);

		this.titleText = titleText;
		this.changes = changes;
	}

	public static SevenElementsSmithingTemplateItem ofAttunement(Element attunement, Item.Properties settings) {
		return new SevenElementsSmithingTemplateItem(
			DataComponentPatch.builder()
				.set(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT, new ElementalAttunementComponent(attunement))
				.build(),
			ElementalAttunementFormat.APPLIES_TO_TEXT,
			ElementalAttunementFormat.INGREDIENTS_TEXT,
			ElementalAttunementFormat.createTranslationKey(attunement, "title").withStyle(SmithingTemplateItemAccessor.getTitleFormatting()),
			ElementalAttunementFormat.BASE_SLOT_DESCRIPTION_TEXT,
			ElementalAttunementFormat.ADDITIONS_SLOT_DESCRIPTION_TEXT,
			ElementalAttunementFormat.getEmptyBaseSlotTextures(),
			ElementalAttunementFormat.getEmptyAdditionsSlotTextures(),
			settings
		);
	}

	public static SevenElementsSmithingTemplateItem ofAttribute(ElementalAttribute attribute, Identifier emptyAdditionSlotTexture, Item.Properties settings) {
		return new SevenElementsSmithingTemplateItem(
			DataComponentPatch.builder()
				.set(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT, new ElementalAttributeComponent(attribute))
				.build(),
			ElementalAttributeFormat.APPLIES_TO_TEXT,
			ElementalAttributeFormat.createTranslationKey(attribute, "ingredients").withStyle(SmithingTemplateItemAccessor.getDescriptionFormatting()),
			ElementalAttributeFormat.createTranslationKey(attribute, "title").withStyle(SmithingTemplateItemAccessor.getTitleFormatting()),
			ElementalAttributeFormat.BASE_SLOT_DESCRIPTION_TEXT,
			ElementalAttributeFormat.createTranslationKey(attribute, "additions_slot_description"),
			ElementalAttributeFormat.getEmptyBaseSlotTextures(),
			List.of(emptyAdditionSlotTexture),
			settings
		);
	}

	public DataComponentPatch getComponentChanges() {
		return this.changes;
	}

	private static final class ElementalAttunementFormat {
		private static final Component APPLIES_TO_TEXT = Component.translatable(
				Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attunement.applies_to"))
			)
			.withStyle(SmithingTemplateItemAccessor.getDescriptionFormatting());
		private static final Component INGREDIENTS_TEXT = Component.translatable(
				Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attunement.ingredients"))
			)
			.withStyle(SmithingTemplateItemAccessor.getDescriptionFormatting());
		private static final Component BASE_SLOT_DESCRIPTION_TEXT = Component.translatable(
			Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attunement.base_slot_description"))
		);
		private static final Component ADDITIONS_SLOT_DESCRIPTION_TEXT = Component.translatable(
			Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attunement.additions_slot_description"))
		);

		private static MutableComponent createTranslationKey(Element element, String key) {
			return Component.translatable(
				Util.makeDescriptionId(
					Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attunement")),
					element.getId().withSuffix("/" + key)
				)
			);
		}

		private static List<Identifier> getEmptyBaseSlotTextures() {
			return List.of(
				EMPTY_ARMOR_SLOT_HELMET_TEXTURE,
				EMPTY_SLOT_SWORD_TEXTURE,
				EMPTY_ARMOR_SLOT_CHESTPLATE_TEXTURE,
				EMPTY_SLOT_AXE_TEXTURE,
				EMPTY_ARMOR_SLOT_LEGGINGS_TEXTURE,
				EMPTY_SLOT_MACE_TEXTURE,
				EMPTY_ARMOR_SLOT_BOOTS_TEXTURE,
				EMPTY_SLOT_TRIDENT_TEXTURE,
				EMPTY_SLOT_SPEAR_TEXTURE
			);
		}

		private static List<Identifier> getEmptyAdditionsSlotTextures() {
			return List.of(
				EMPTY_SLOT_RUNE_TEXTURE
			);
		}
	}

	private static final class ElementalAttributeFormat {
		private static final Component APPLIES_TO_TEXT = Component.translatable(
				Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attribute.applies_to"))
			)
			.withStyle(SmithingTemplateItemAccessor.getDescriptionFormatting());
		private static final Component BASE_SLOT_DESCRIPTION_TEXT = Component.translatable(
			Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attribute.base_slot_description"))
		);

		private static MutableComponent createTranslationKey(ElementalAttribute attribute, String key) {
			return Component.translatable(
				Util.makeDescriptionId(
					Util.makeDescriptionId("item", SevenElements.identifier("smithing_template.elemental_attribute")),
					attribute.getId().withSuffix("/" + key)
				)
			);
		}

		private static List<Identifier> getEmptyBaseSlotTextures() {
			return List.of(
				EMPTY_SLOT_SWORD_TEXTURE,
				EMPTY_SLOT_AXE_TEXTURE,
				EMPTY_SLOT_MACE_TEXTURE,
				EMPTY_SLOT_TRIDENT_TEXTURE
			);
		}
	}

	@ApiStatus.Internal
	public Component getTitleText() {
		return this.titleText;
	}
}
