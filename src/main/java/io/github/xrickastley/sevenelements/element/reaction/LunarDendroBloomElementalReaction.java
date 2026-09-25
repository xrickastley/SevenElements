package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

public final class LunarDendroBloomElementalReaction extends AbstractLunarBloomElementalReaction {
	LunarDendroBloomElementalReaction() {
		super(
			new Settings("Lunar-Bloom", SevenElements.identifier("lunar-bloom_dendro"), TextHelper.specialReaction("reaction.seven-elements.lunar-bloom", Colors.LUNAR_BLOOM))
				.reactionConsumption(2)
				.auraElement(Element.HYDRO)
				.triggeringElement(Element.DENDRO, 4)
				.reactionKey(ElementalReactions.DENDRO_BLOOM)
		);
	}
}
