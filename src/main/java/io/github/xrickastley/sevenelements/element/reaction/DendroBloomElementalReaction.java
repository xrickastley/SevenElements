package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class DendroBloomElementalReaction extends AbstractBloomElementalReaction {
	DendroBloomElementalReaction() {
		super(
			new Settings("Bloom", SevenElements.identifier("bloom_dendro"), TextHelper.reaction("reaction.seven-elements.bloom", Colors.QUICKEN))
				.reactionCoefficient(2)
				.auraElement(Element.HYDRO)
				.triggeringElement(Element.DENDRO, 4)
		);
	}
}
