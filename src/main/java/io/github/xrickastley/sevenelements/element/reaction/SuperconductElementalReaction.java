package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class SuperconductElementalReaction extends AbstractSuperconductElementalReaction {
	SuperconductElementalReaction() {
		super(
			new Settings("Superconduct", SevenElements.identifier("superconduct"), TextHelper.reaction("reaction.seven-elements.superconduct", Colors.SUPERCONDUCT))
				.reactionConsumption(1.0)
				.auraElement(Element.CRYO, 1)
				.triggeringElement(Element.ELECTRO, 6)
				.reversible()
				.preventsReactionsAfter(SevenElements.identifier("superconduct_frozen"))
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
