package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class HydroCrystallizeElementalReaction extends AbstractCrystallizeElementalReaction {
	HydroCrystallizeElementalReaction() {
		super(
			new Settings(SevenElements.identifier("crystallize/hydro"), TextHelper.reaction("reaction.seven-elements.crystallize", Colors.CRYSTALLIZE))
				.reactionConsumption(0.5)
				.auraElement(Element.HYDRO)
				.triggeringElement(Element.GEO, 4)
		);
	}
}
