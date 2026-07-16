package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class CryoSwirlElementalReaction extends AbstractSwirlElementalReaction {
	CryoSwirlElementalReaction() {
		super(
			new Settings("Swirl", SevenElements.identifier("swirl_cryo"), TextHelper.reaction("reaction.seven-elements.swirl", Colors.ANEMO))
				.reactionCoefficient(0.5)
				.auraElement(Element.CRYO, 3)
				.triggeringElement(Element.ANEMO, 4)
				.reversible()
				.preventsReactionsAfter(SevenElements.identifier("swirl_frozen"))
		);
	}
}
