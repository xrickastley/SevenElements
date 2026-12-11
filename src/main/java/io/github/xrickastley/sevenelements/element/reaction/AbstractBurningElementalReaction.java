package io.github.xrickastley.sevenelements.element.reaction;

import java.util.function.Predicate;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent.TickedReactionData;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementHolder;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.InternalCooldownType;
import io.github.xrickastley.sevenelements.element.reaction.base.TickingElementalReaction;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public abstract sealed class AbstractBurningElementalReaction
	extends TickingElementalReaction
	permits BurningElementalReaction, QuickenBurningElementalReaction
{
	private static final Identifier DATA_KEY = SevenElements.identifier("burning");

	@ApiStatus.Internal
	public static final InternalCooldownType BURNING_PYRO_ICD = InternalCooldownType.registered(SevenElements.identifier("reactions/burning/pyro_icd"), 40, Integer.MAX_VALUE);

	AbstractBurningElementalReaction(Settings settings) {
		super(
			settings
				.reactionCoefficient(0.25)
				.reactionBonusAttributes(SevenElementsAttributes.BURNING_DMG_BONUS),
			5
		);
	}

	@Override
	public boolean isTriggerable(LivingEntity entity) {
		final ElementComponent component = ElementComponent.KEY.get(entity);

		final ElementalApplication auraElement = component.getElementalApplication(this.auraElement.element());
		final ElementalApplication trigElement = component.getElementalApplication(this.triggeringElement.element());

		return super.isTriggerable(entity)
			&& !component.hasElementalApplication(Element.BURNING)
			&& Boolean.logicalXor(auraElement.isAuraElement(), trigElement.isAuraElement());
	}

	@Override
	public boolean isTriggerableWithoutCooldown(LivingEntity entity) {
		return this.isTriggerable(entity);
	}

	@Override
	public final Identifier getDataKey() {
		return AbstractBurningElementalReaction.DATA_KEY;
	}

	@Override
	protected boolean shouldTickFor(LivingEntity entity) {
		return ElementComponent.KEY.get(entity).hasElementalApplication(Element.BURNING);
	}

	@Override
	protected final void tickFor(LivingEntity entity) {
		final ElementComponent component = ElementComponent.KEY.get(entity);

		if (component.hasElementalApplication(Element.BURNING) && !component.hasElementalApplication(Element.DENDRO) && !component.hasElementalApplication(Element.QUICKEN))
			component.clearElementalApplication(Element.BURNING);

		if (!(entity.level() instanceof final ServerLevel world) || !component.hasElementalApplication(Element.BURNING) || this.isOnCooldownFor(entity))
			return;

		final TickedReactionData.View data = this.getReactionData(entity);

		for (
			final LivingEntity target : ElementalReaction
				.createAoEContext(LivingEntity.class)
				.of(entity, 1.0, Predicate.not(this::isOnCooldownFor))
		) {
			final float damage = ElementalReactions.BURNING.getReactionStrength(entity.level(), data.getOrigin());
			final ElementalDamageSource source = new ElementalDamageSource(
				entity
					.damageSources()
					.source(SevenElementsDamageTypes.BURNING, entity, data.getOrigin()),
				ElementalApplication.builder()
					.element(Element.PYRO)
					.gaugeUnits(1),
				InternalCooldownContext.ofType(entity, "seven-elements:reactions/burning", AbstractBurningElementalReaction.BURNING_PYRO_ICD)
			).disableModifierTypes(ModifierType.DMG_BONUS);

			target.hurtServer(world, source, damage);
			target.setSharedFlagOnFire(true);
			target.setRemainingFireTicks(Math.max(0, target.getRemainingFireTicks()) + this.cooldown);

			this.triggerCooldownFor(target);
		}
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		final ElementComponent component = ElementComponent.KEY.get(target);
		final InternalCooldownContext context = InternalCooldownContext.ofType(origin, "seven-elements:reactions/burning", AbstractBurningElementalReaction.BURNING_PYRO_ICD);
		final ElementHolder holder = component.getElementHolder(Element.PYRO);
		final TickedReactionData.View data = this.getReactionData(target);

		if (context.hasOrigin() && context.getInternalCooldown(holder).handleInternalCooldown())
			component.addElementalApplicationDirect(ElementalApplication.create(target, Element.PYRO, 1.0, true).addContributor(origin));

		component.addElementalApplicationDirect(ElementalApplication.create(target, Element.BURNING, 2.0, false).addContributor(origin));

		data.triggerCooldown();
		data.setOrRetainOrigin(origin);
	}
}
