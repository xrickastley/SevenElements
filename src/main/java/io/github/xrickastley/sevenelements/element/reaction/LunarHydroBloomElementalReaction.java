package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class LunarHydroBloomElementalReaction extends AbstractLunarBloomElementalReaction {
	LunarHydroBloomElementalReaction() {
		super(
			new Settings("Lunar-Bloom", SevenElements.identifier("lunar-bloom_hydro"), TextHelper.specialReaction("reaction.seven-elements.lunar-bloom", Colors.LUNAR_BLOOM))
				.reactionConsumption(0.5)
				.auraElement(Element.DENDRO)
				.triggeringElement(Element.HYDRO, 4)
				.reactionKey(ElementalReactions.HYDRO_BLOOM)
				.preventsReactionsAfter(SevenElements.identifier("spread"), SevenElements.identifier("bloom_quicken"))
		);
	}
}
