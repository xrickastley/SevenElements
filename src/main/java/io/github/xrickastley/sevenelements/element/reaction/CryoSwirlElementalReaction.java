package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class CryoSwirlElementalReaction extends AbstractSwirlElementalReaction {
	CryoSwirlElementalReaction() {
		super(
			new Settings("Swirl", SevenElements.identifier("swirl_cryo"), TextHelper.reaction("reaction.seven-elements.swirl", Colors.ANEMO))
				.reactionConsumption(0.5)
				.auraElement(Element.CRYO, 3)
				.triggeringElement(Element.ANEMO, 4)
				.reversible()
				// .preventsReactionsAfter(SevenElements.identifier("swirl_frozen"))
		);
	}

	@Override
	protected double reduceElementalGauges(ElementalApplication auraElement, ElementalApplication triggeringElement) {
		double reducedGauge = super.reduceElementalGauges(auraElement, triggeringElement);
		
		final ElementComponent component = ElementComponent.KEY.get(auraElement.getOwner());

		if (component.hasElementalApplication(Element.FREEZE)) {
			reducedGauge += component.reduceElementalApplication(Element.FREEZE, triggeringElement.getCurrentGauge());
			
			triggeringElement.reduceGauge(Double.MAX_VALUE); // Prevents further reactions from triggering.
		}

		return reducedGauge;
	}
}
