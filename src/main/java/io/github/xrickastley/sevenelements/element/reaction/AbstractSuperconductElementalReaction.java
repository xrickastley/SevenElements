package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.effect.SevenElementsStatusEffects;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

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
		if (!(mainTarget.level() instanceof final ServerLevel world)) return;

		for (
			final LivingEntity target : ElementalReaction
				.createAoEContext(LivingEntity.class)
				.of(mainTarget, 5)
				.ignored(origin)
		) {
			final float damage = this.getReactionStrength(world, origin);

			final ElementalDamageSource source = new ElementalDamageSource(
				mainTarget
					.damageSources()
					.source(SevenElementsDamageTypes.SUPERCONDUCT, origin),
				ElementalApplication.builder()
					.element(Element.CRYO)
					.gaugeUnits(0),
				InternalCooldownContext.ofNone(origin)
			).disableModifierTypes(ModifierType.DMG_BONUS);

			target.hurtServer(world, source, damage);
			target.addEffect(new MobEffectInstance(SevenElementsStatusEffects.SUPERCONDUCT, 240, 0, false, true), origin);
		}
	}
}
