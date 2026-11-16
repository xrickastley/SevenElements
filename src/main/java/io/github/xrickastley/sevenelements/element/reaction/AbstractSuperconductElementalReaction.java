package io.github.xrickastley.sevenelements.element.reaction;

import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.effect.SevenElementsStatusEffects;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

public abstract sealed class AbstractSuperconductElementalReaction
	extends ElementalReaction
	permits SuperconductElementalReaction, FrozenSuperconductElementalReaction
{
	AbstractSuperconductElementalReaction(Settings settings) {
		super(
			settings
				.reactionCoefficient(1.5)
				.reactionBonusAttributes(SevenElementsAttributes.SUPERCONDUCT_DMG_BONUS)
		);
	}

	@Override
	protected void onReaction(LivingEntity mainTarget, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		for (
			final LivingEntity target : ElementalReaction
				.createAoEContext(LivingEntity.class)
				.of(mainTarget, 3, Predicate.not(Predicate.isEqual(origin)))
		) {
			final float damage = this.getReactionStrength(mainTarget.getWorld(), origin);
			final ElementalDamageSource source = new ElementalDamageSource(
				mainTarget
					.getDamageSources()
					.create(SevenElementsDamageTypes.SUPERCONDUCT, origin),
				ElementalApplication.builder()
					.element(Element.CRYO)
					.gaugeUnits(0),
				InternalCooldownContext.ofNone(origin)
			).disableModifierTypes(ModifierType.DMG_BONUS);

			target.damage(source, damage);
			target.addStatusEffect(new StatusEffectInstance(SevenElementsStatusEffects.SUPERCONDUCT, 240, 0, false, true), origin);
		}
	}
}
