package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.base.AmplifyingElementalReaction;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class CryoMeltElementalReaction extends AmplifyingElementalReaction {
	CryoMeltElementalReaction() {
		super(
			new Settings(SevenElements.identifier("melt/cryo"), TextHelper.reaction("reaction.seven-elements.melt", Colors.PYRO_AMPLIFY))
				.reactionConsumption(0.5)
				.reactionCoefficient(1.5)
				.auraElement(Element.PYRO)
				.triggeringElement(Element.CRYO, 2)
				.reactionBonusAttributes(SevenElementsAttributes.MELT_DMG_BONUS)
		);
	}
}
