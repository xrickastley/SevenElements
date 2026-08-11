package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.entity.LivingEntity;

public final class QuickenElementalReaction extends ElementalReaction {
	QuickenElementalReaction() {
		super(
			new Settings("Quicken", SevenElements.identifier("quicken"), TextHelper.reaction("reaction.seven-elements.quicken", Colors.QUICKEN))
				.reactionCoefficient(1.0)
				.auraElement(Element.DENDRO, 2)
				.triggeringElement(Element.ELECTRO, 8)
				.reversible()
				.preventsPriorityUpgrade()
				.preventsReactionsAfter(SevenElements.identifier("spread"), SevenElements.identifier("aggravate"))
		);
	}

	@Override
	protected void onReaction(LivingEntity entity, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		final double quickenAuraGauge = Math.min(auraElement.getCurrentGauge() + reducedGauge, triggeringElement.getCurrentGauge() + reducedGauge);

		ElementComponent.KEY
			.get(entity)
			.addElementalApplicationDirect(
				ElementalApplication.create(entity, Element.QUICKEN, quickenAuraGauge, false).addOriginEntity(origin)
			);
	}
}
