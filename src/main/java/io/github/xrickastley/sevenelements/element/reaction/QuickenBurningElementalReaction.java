package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class QuickenBurningElementalReaction extends AbstractBurningElementalReaction {
	QuickenBurningElementalReaction() {
		super(
			new Settings(SevenElements.identifier("burning/quicken"), TextHelper.reaction("reaction.seven-elements.burning", Colors.PYRO))
				.reactionConsumption(0) // Coefficient: 0 since Burning is "special", removes itself when Dendro is gone/by natural causes.
				.auraElement(Element.QUICKEN)
				.triggeringElement(Element.PYRO, 6)
				.applyResultAsAura()
				.allowDoubleAura()
		);
	}
}
