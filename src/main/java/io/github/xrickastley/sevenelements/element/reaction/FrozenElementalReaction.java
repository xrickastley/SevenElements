package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.effect.ElementalStatusEffect;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.world.entity.LivingEntity;

public final class FrozenElementalReaction extends ElementalReaction {
	FrozenElementalReaction() {
		super(
			new Settings(SevenElements.identifier("frozen"), TextHelper.reaction("reaction.seven-elements.frozen", Colors.FREEZE))
				.reactionConsumption(1)
				.auraElement(Element.CRYO, 4)
				.triggeringElement(Element.HYDRO, 3)
				.reversible()
				.preventsReactionsAfter(SevenElements.identifier("shatter/geo"), SevenElements.identifier("shatter/heavy"))
		);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		// Gauge_FreezeAura = 2 * min(Gauge_OriginAura, Gauge_TriggerElement)
		final double freezeAuraGauge = reducedGauge;

		final ElementalApplication application = ElementalApplication.create(target, Element.FREEZE, freezeAuraGauge, false).addContributor(origin);
		final ElementComponent component = ElementComponent.KEY.get(target);

		component.addElementalApplicationDirect(application);

		ElementalStatusEffect.applyPossibleStatusEffect(application);
	}
}
