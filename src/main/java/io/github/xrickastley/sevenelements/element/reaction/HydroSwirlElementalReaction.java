package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class HydroSwirlElementalReaction extends AbstractSwirlElementalReaction {
	HydroSwirlElementalReaction() {
		super(
			new Settings("Swirl", SevenElements.identifier("swirl_hydro"), TextHelper.reaction("reaction.seven-elements.swirl", Colors.ANEMO))
				.reactionConsumption(0.5)
				.auraElement(Element.HYDRO, 2)
				.triggeringElement(Element.ANEMO, 3)
				.reversible(),
			true
		);
	}
}
