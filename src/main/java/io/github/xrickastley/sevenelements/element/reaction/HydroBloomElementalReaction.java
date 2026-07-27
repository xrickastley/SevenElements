package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class HydroBloomElementalReaction extends AbstractBloomElementalReaction {
	HydroBloomElementalReaction() {
		super(
			new Settings("Bloom", SevenElements.identifier("bloom_hydro"), TextHelper.reaction("reaction.seven-elements.bloom", Colors.QUICKEN))
				.reactionCoefficient(0.5)
				.auraElement(Element.DENDRO)
				.triggeringElement(Element.HYDRO, 4)
				.preventsReactionsAfter(SevenElements.identifier("spread"), SevenElements.identifier("bloom_quicken"))
		);
	}
}
