package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class PyroCrystallizeElementalReaction extends AbstractCrystallizeElementalReaction {
	PyroCrystallizeElementalReaction() {
		super(
			new Settings("Crystallize", SevenElements.identifier("crystallize_pyro"), TextHelper.reaction("reaction.seven-elements.crystallize", Colors.CRYSTALLIZE))
				.reactionConsumption(0.5)
				.auraElement(Element.PYRO)
				.triggeringElement(Element.GEO, 3)
		);
	}
}
