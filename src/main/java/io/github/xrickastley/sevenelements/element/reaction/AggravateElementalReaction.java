package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.base.AdditiveElementalReaction;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class AggravateElementalReaction extends AdditiveElementalReaction {
	AggravateElementalReaction() {
		super(
			new Settings(SevenElements.identifier("aggravate"), TextHelper.reaction("reaction.seven-elements.aggravate", Colors.ELECTRO))
				.reactionConsumption(0)
				.reactionCoefficient(1.15)
				.auraElement(Element.QUICKEN)
				.triggeringElement(Element.ELECTRO, 2)
				.reactionBonusAttributes(SevenElementsAttributes.AGGRAVATE_DMG_BONUS)
				.applyResultAsAura()
		);
	}
}
