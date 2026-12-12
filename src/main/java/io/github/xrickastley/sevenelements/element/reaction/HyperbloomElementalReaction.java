package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.entity.DendroCoreEntity;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.world.entity.LivingEntity;

public final class HyperbloomElementalReaction extends AbstractDendroCoreElementalReaction {
	HyperbloomElementalReaction() {
		super(
			new Settings(SevenElements.identifier("hyperbloom"), TextHelper.reaction("reaction.seven-elements.hyperbloom", Colors.ELECTRO))
				.reactionCoefficient(3.0)
				.triggeringElement(Element.ELECTRO)
				.reactionBonusAttributes(SevenElementsAttributes.HYPERBLOOM_DMG_BONUS)
		);
	}

	@Override
	protected void onReaction(DendroCoreEntity dendroCore, @Nullable LivingEntity origin) {
		dendroCore.addOwner(origin).setAsHyperbloom();
	}
}
