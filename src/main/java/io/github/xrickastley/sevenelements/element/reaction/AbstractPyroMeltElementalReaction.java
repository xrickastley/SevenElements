package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.base.AmplifyingElementalReaction;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public abstract sealed class AbstractPyroMeltElementalReaction
	extends AmplifyingElementalReaction
	permits PyroCryoMeltElementalReaction, PyroFrozenMeltElementalReaction
{
	AbstractPyroMeltElementalReaction(String name, String idPath, Element auraElement) {
		super(
			new Settings(SevenElements.identifier(idPath), TextHelper.reaction("reaction.seven-elements.melt", Colors.PYRO_AMPLIFY))
				.reactionConsumption(2.0)
				.reactionCoefficient(2.0)
				.auraElement(auraElement)
				.triggeringElement(Element.PYRO, 5)
				.reactionBonusAttributes(SevenElementsAttributes.MELT_DMG_BONUS)
				.preventsReactionsAfter(SevenElements.identifier("vaporize/pyro"), SevenElements.identifier("melt/pyro/frozen"))
		);
	}
}
