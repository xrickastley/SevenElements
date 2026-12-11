package io.github.xrickastley.sevenelements.element;

import java.util.Set;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.text.StyleProperties;

import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class ElementalAttributes {
	public static final ElementalAttribute MOONSIGN
		 = ElementalAttribute.builder(Component.translatable("elemental_attribute.seven-elements.moonsign"), SevenElements.identifier("moonsign"))
		 	.symbol(Component.translatable("symbols.seven-elements.elemental_attribute.seven-elements.moonsign"))
			.color(Colors.MOONSIGN)
			.validElements(Element.HYDRO, Element.ELECTRO, Element.DENDRO, Element.GEO)
		 	.styleModifier(
				style -> style
					.withItalic(true)
					.withProperty(StyleProperties.GRADIENT_COLOR, Colors.WHITE.asTextColor())
			)
			.elementStyleModifier(
				Element.HYDRO,
				style -> style
					.withItalic(false)
					.withProperty(StyleProperties.GRADIENT_COLOR, null)
			)
			.elementStyleModifier(Element.ELECTRO, style -> style.withColor(Colors.LUNAR_CHARGED.asTextColor()))
			.elementStyleModifier(Element.DENDRO, style -> style.withColor(Colors.LUNAR_BLOOM.asTextColor()))
			.elementStyleModifier(Element.GEO, style -> style.withColor(Colors.LUNAR_CRYSTALLIZE.asTextColor()))
			.damageMultiplier(Set.of(Element.ELECTRO, Element.DENDRO, Element.GEO), 0.7)
			.attributeModifier(
				Set.of(Element.ELECTRO),
				SevenElementsAttributes.ELECTRO_DMG_BONUS,
				new AttributeModifier(
					SevenElements.identifier("attribute/moonsign"),
					-15,
					Operation.ADD_VALUE
				)
			)
			.attributeModifier(
				Set.of(Element.DENDRO),
				SevenElementsAttributes.DENDRO_DMG_BONUS,
				new AttributeModifier(
					SevenElements.identifier("attribute/moonsign"),
					-15,
					Operation.ADD_VALUE
				)
			)
			.attributeModifier(
				Set.of(Element.GEO),
				SevenElementsAttributes.GEO_DMG_BONUS,
				new AttributeModifier(
					SevenElements.identifier("attribute/moonsign"),
					-15,
					Operation.ADD_VALUE
				)
			)
			.elementModifiers(
				Set.of(Element.ELECTRO, Element.DENDRO, Element.GEO),
				application -> application.gaugeUnits(0)
			)
			.build();

	public static void register() {
		register(ElementalAttributes.MOONSIGN);
	}

	private static void register(ElementalAttribute attribute) {
		Registry.register(SevenElementsRegistries.ELEMENTAL_ATTRIBUTE, attribute.getId(), attribute);
	}
}
