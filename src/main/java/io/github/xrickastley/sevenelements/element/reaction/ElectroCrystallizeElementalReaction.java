package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class ElectroCrystallizeElementalReaction extends AbstractCrystallizeElementalReaction {
	ElectroCrystallizeElementalReaction() {
		super(
			new Settings("Crystallize", SevenElements.identifier("crystallize_electro"), TextHelper.reaction("reaction.seven-elements.crystallize", Colors.CRYSTALLIZE))
				.reactionCoefficient(0.5)
				.auraElement(Element.ELECTRO)
				.triggeringElement(Element.GEO, 2)
		);
	}
}
