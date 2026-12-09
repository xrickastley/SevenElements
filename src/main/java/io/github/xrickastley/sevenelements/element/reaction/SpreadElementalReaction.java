package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.base.AdditiveElementalReaction;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class SpreadElementalReaction extends AdditiveElementalReaction {
	SpreadElementalReaction() {
		super(
			new Settings(SevenElements.identifier("spread"), TextHelper.reaction("reaction.seven-elements.spread", Colors.QUICKEN))
				.reactionConsumption(0)
				.reactionCoefficient(1.25)
				.auraElement(Element.QUICKEN)
				.triggeringElement(Element.DENDRO, 1)
				.reactionBonusAttributes(SevenElementsAttributes.SPREAD_DMG_BONUS)
				.applyResultAsAura()
		);
	}
}
