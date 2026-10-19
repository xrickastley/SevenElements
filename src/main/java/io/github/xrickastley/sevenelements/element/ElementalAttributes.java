package io.github.xrickastley.sevenelements.element;

import java.util.Set;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.text.StyleProperties;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ElementalAttributes {
	public static final ElementalAttribute MOONSIGN
		 = ElementalAttribute.builder(Text.translatable("elemental_attribute.seven-elements.moonsign"), SevenElements.identifier("moonsign"))
		 	.symbol(Text.translatable("symbols.seven-elements.elemental_attribute.seven-elements.moonsign"))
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
			.attributeModifier(
				Set.of(Element.ELECTRO, Element.DENDRO, Element.GEO),
				EntityAttributes.GENERIC_ATTACK_DAMAGE,
				new EntityAttributeModifier(
					SevenElements.identifier("attribute/moonsign"),
					-0.30,
					Operation.ADD_MULTIPLIED_TOTAL
				)
			)
			.build();

	public static void register() {
		register(ElementalAttributes.MOONSIGN);
	}

	private static void register(ElementalAttribute attribute) {
		Registry.register(SevenElementsRegistries.ELEMENTAL_ATTRIBUTE, attribute.getId(), attribute);
	}
}
