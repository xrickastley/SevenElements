package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class LunarQuickenBloomElementalReaction extends AbstractLunarBloomElementalReaction {
	LunarQuickenBloomElementalReaction() {
		super(
			new Settings(SevenElements.identifier("lunar-bloom/quicken"), TextHelper.specialReaction("reaction.seven-elements.lunar-bloom", Colors.LUNAR_BLOOM))
				.reactionConsumption(2.0)
				.auraElement(Element.QUICKEN)
				.triggeringElement(Element.HYDRO, 4)
				.reactionKey(ElementalReactions.QUICKEN_BLOOM)
				.allowDoubleAura()
		);
	}
}
