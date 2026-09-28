package io.github.xrickastley.sevenelements.attribute;

import java.util.HashMap;
import java.util.Map;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.EntityContext;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierCondition;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import net.minecraft.entity.LivingEntity;

public final class ElementalDamageModifierRegistry {
	private static final Map<Element, ElementalDamageModifier> INSTANCE = new HashMap<>();

	public static void register(Element element, ElementalDamageModifier.Builder builder) {
		if (ElementalDamageModifierRegistry.INSTANCE.containsKey(element))
			throw new IllegalStateException("Element " + element + " already has a registered damage modifier!");

		ElementalDamageModifierRegistry.INSTANCE.put(element, builder.build());
	}

	/**
	 * Modifies the provided damage, applying Resistances and DMG Bonus to it.
	 * @param target The target that will receive the DMG.
	 * @param source The {@link ElementalDamageSource} to use in modifying the damage.
	 * @param amount The current amount of DMG being dealt.
	 * @return The modified amount of DMG that should be dealt.
	 */
	public static float modifyDamage(LivingEntity target, ElementalDamageSource source, float amount) {
		final Element element = source.getElementalApplication().getElement();

		if (!ElementalDamageModifierRegistry.INSTANCE.containsKey(element))
			return amount;

		return ElementalDamageModifierRegistry.INSTANCE.get(element)
			.modifyDamage(target, source, amount);
	}

	static {
		ElementalDamageModifierRegistry.register(
			Element.PHYSICAL,
			ElementalDamageModifier.baseBuilder(SevenElementsAttributes.PHYSICAL_DMG_BONUS, SevenElementsAttributes.PHYSICAL_RES)
		);
		
		ElementalDamageModifierRegistry.register(
			Element.PYRO,
			ElementalDamageModifier.baseBuilder(SevenElementsAttributes.PYRO_DMG_BONUS, SevenElementsAttributes.PYRO_RES)
		);

		ElementalDamageModifierRegistry.register(
			Element.HYDRO,
			ElementalDamageModifier.baseBuilder(SevenElementsAttributes.HYDRO_DMG_BONUS, SevenElementsAttributes.HYDRO_RES)
		);

		ElementalDamageModifierRegistry.register(
			Element.ANEMO,
			ElementalDamageModifier.baseBuilder(SevenElementsAttributes.ANEMO_DMG_BONUS, SevenElementsAttributes.ANEMO_RES)
		);
		
		ElementalDamageModifierRegistry.register(
			Element.ELECTRO,
			ElementalDamageModifier.builder()
				.addProvided(ModifierType.BASE_REACTION_COEFFICIENT,
					ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
					ElementalReactions.LUNAR_CHARGED::getReactionCoefficient, EntityContext.ATTACKER
				)
				.addAttribute(ModifierType.DMG_BONUS,
					ModifierCondition.not(ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN)),
					SevenElementsAttributes.ELECTRO_DMG_BONUS, EntityContext.ATTACKER
				)
				.addProvided(ModifierType.REACTION_DMG_BONUS,
					ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
					ElementalReactions.LUNAR_CHARGED::getBonusReactionMultiplier, EntityContext.ATTACKER
				)
				.addAttribute(ModifierType.ELEVATION, SevenElementsAttributes.ELEVATION)
				.addAttribute(ModifierType.RES, SevenElementsAttributes.ELECTRO_RES, EntityContext.TARGET)
		);

		ElementalDamageModifierRegistry.register(
			Element.DENDRO,
			ElementalDamageModifier.builder()
				.addProvided(ModifierType.BASE_REACTION_COEFFICIENT,
					ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
					ElementalReactions.LUNAR_DENDRO_BLOOM::getReactionCoefficient, EntityContext.ATTACKER
				)
				.addAttribute(ModifierType.DMG_BONUS,
					ModifierCondition.not(ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN)),
					SevenElementsAttributes.DENDRO_DMG_BONUS, EntityContext.ATTACKER
				)
				.addProvided(ModifierType.REACTION_DMG_BONUS,
					ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
					ElementalReactions.LUNAR_DENDRO_BLOOM::getBonusReactionMultiplier, EntityContext.ATTACKER
				)
				.addAttribute(ModifierType.ELEVATION, SevenElementsAttributes.ELEVATION)
				.addAttribute(ModifierType.RES, SevenElementsAttributes.DENDRO_RES, EntityContext.TARGET)
		);

		ElementalDamageModifierRegistry.register(
			Element.CRYO,
			ElementalDamageModifier.baseBuilder(SevenElementsAttributes.CRYO_DMG_BONUS, SevenElementsAttributes.CRYO_RES)
		);

		ElementalDamageModifierRegistry.register(
			Element.GEO,
			ElementalDamageModifier.builder()
				.addProvided(ModifierType.BASE_REACTION_COEFFICIENT,
					ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
					ElementalReactions.LUNAR_CRYSTALLIZE::getReactionCoefficient, EntityContext.ATTACKER
				)
				.addAttribute(ModifierType.DMG_BONUS,
					ModifierCondition.not(ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN)),
					SevenElementsAttributes.GEO_DMG_BONUS, EntityContext.ATTACKER
				)
				.addProvided(ModifierType.REACTION_DMG_BONUS,
					ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
					ElementalReactions.LUNAR_CRYSTALLIZE::getBonusReactionMultiplier, EntityContext.ATTACKER
				)
				.addAttribute(ModifierType.ELEVATION, SevenElementsAttributes.ELEVATION)
				.addAttribute(ModifierType.RES, SevenElementsAttributes.GEO_RES, EntityContext.TARGET)
		);
	}
}
