package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.base.AmplifyingElementalReaction;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class PyroVaporizeElementalReaction extends AmplifyingElementalReaction {
	PyroVaporizeElementalReaction() {
		super(
			new Settings(SevenElements.identifier("vaporize/pyro"), TextHelper.reaction("reaction.seven-elements.vaporize", Colors.PYRO_AMPLIFY))
				.reactionConsumption(0.5)
				.reactionCoefficient(1.5)
				.auraElement(Element.HYDRO)
				.triggeringElement(Element.PYRO, 5)
				.reactionBonusAttributes(SevenElementsAttributes.VAPORIZE_DMG_BONUS)
		);
	}
}
