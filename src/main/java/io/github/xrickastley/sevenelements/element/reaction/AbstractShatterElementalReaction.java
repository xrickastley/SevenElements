package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.effect.SevenElementsStatusEffects;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;

/*
 * DEV NOTE: No concept of "Poise" exists within Seven Elements, therefore the implementation of
 * Shatter has been modified slightly.
 *
 * When the target takes **any** Geo DMG (considering ICD) or when they are hit with a "Heavy Weapon",
 * Shatter is triggered and the Frozen Aura is removed.
 */
public abstract sealed class AbstractShatterElementalReaction
	extends ElementalReaction
	permits GeoShatterElementalReaction, HeavyShatterElementalReaction
{
	AbstractShatterElementalReaction(Settings settings) {
		super(
			settings
				.reactionConsumption(8.0)
				.reactionCoefficient(3.0)
				.reactionBonusAttributes(SevenElementsAttributes.SHATTER_DMG_BONUS)
				.reactionPriority(Integer.MAX_VALUE)
		);
	}

	@Override
	protected ApplicationContext getElementalApplications(ElementComponent component) {
		return new ApplicationContext(
			component.getElementalApplication(this.auraElement.element()),
			JavaScriptUtil.nullishCoalesing(
				component.getElementalApplication(this.triggeringElement.element()),
				ElementalApplication.create(component.getOwner(), Element.PHYSICAL, 0.0)
			)
		);
	}

	@Override
	protected double reduceElementalGauges(ElementalApplication auraElement, ElementalApplication triggeringElement) {
		return auraElement.reduceGauge(this.reactionConsumption);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		if (!(target.getEntityWorld() instanceof final ServerWorld world)) return;

		final float damage = this.getReactionStrength(world, origin);
		final ElementalDamageSource source = new ElementalDamageSource(
			target
				.getDamageSources()
				.create(SevenElementsDamageTypes.SHATTER, origin),
			ElementalApplication.builder()
				.element(Element.PHYSICAL)
				.gaugeUnits(0)
				.isFromAttack(false),
			InternalCooldownContext.ofNone(target)
		).disableModifierTypes(ModifierType.DMG_BONUS).shouldInfuse(false);

		target.damage(world, source, damage);
		target.removeStatusEffect(SevenElementsStatusEffects.FROZEN);
	}
}
