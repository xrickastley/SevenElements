package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.base.AmplifyingElementalReaction;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class HydroVaporizeElementalReaction extends AmplifyingElementalReaction {
	HydroVaporizeElementalReaction() {
		super(
			new Settings("Vaporize", SevenElements.identifier("vaporize_hydro"), TextHelper.reaction("reaction.seven-elements.vaporize", Colors.PYRO_AMPLIFY))
				.reactionConsumption(2.0)
				.reactionCoefficient(2.0)
				.auraElement(Element.PYRO)
				.triggeringElement(Element.HYDRO, 1)
		);
	}
}
