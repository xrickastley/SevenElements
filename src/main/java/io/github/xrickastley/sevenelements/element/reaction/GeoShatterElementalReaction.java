package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class GeoShatterElementalReaction extends AbstractShatterElementalReaction {
	GeoShatterElementalReaction() {
		super(
			new Settings("Shatter", SevenElements.identifier("shatter_geo"), TextHelper.reaction("reaction.seven-elements.shatter", Colors.SHATTER))
				.reactionConsumption(0)
				.auraElement(Element.FREEZE)
				.triggeringElement(Element.GEO, 1)
		);
	}
}
