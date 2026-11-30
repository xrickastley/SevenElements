package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class QuickenBloomElementalReaction extends AbstractBloomElementalReaction {
	QuickenBloomElementalReaction() {
		super(
			new Settings( SevenElements.identifier("bloom/quicken"), TextHelper.reaction("reaction.seven-elements.bloom", Colors.QUICKEN))
				.reactionConsumption(2.0)
				.auraElement(Element.QUICKEN)
				.triggeringElement(Element.HYDRO, 4)
				.allowDoubleAura()
		);
	}
}
