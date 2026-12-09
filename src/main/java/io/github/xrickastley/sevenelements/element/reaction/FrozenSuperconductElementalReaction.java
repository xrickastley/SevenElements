package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class FrozenSuperconductElementalReaction extends AbstractSuperconductElementalReaction {
	FrozenSuperconductElementalReaction() {
		super(
			new Settings(SevenElements.identifier("superconduct/frozen"), TextHelper.reaction("reaction.seven-elements.superconduct", Colors.SUPERCONDUCT))
				.reactionConsumption(1.0)
				.auraElement(Element.FREEZE, 2)
				.triggeringElement(Element.ELECTRO, 7)
				.reversible()
				.preventsPriorityUpgrade()
				.allowDoubleAura()
		);
	}
}
