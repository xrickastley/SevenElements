package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.entity.MoondriftFormationEntity;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class LunarHydroCrystallizeElementalReaction extends ElementalReaction {
	LunarHydroCrystallizeElementalReaction() {
		super(
			new Settings(SevenElements.identifier("lunar-crystallize/hydro"), TextHelper.specialReaction("reaction.seven-elements.lunar-crystallize", Colors.LUNAR_CRYSTALLIZE))
				.type(Type.SPECIAL)
				.reactionConsumption(0.5)
				.reactionCoefficient(1.6)
				.auraElement(Element.HYDRO)
				.triggeringElement(Element.GEO, 4)
				.reactionBonusAttributes(SevenElementsAttributes.LUNAR_REACTION_DMG_BONUS, SevenElementsAttributes.LUNAR_CRYSTALLIZE_DMG_BONUS)
				.reactionKey(ElementalReactions.HYDRO_CRYSTALLIZE)
				.reactionPriority(1)
				.condition(ReactionPredicates.hasAttribute(ElementalAttributes.MOONSIGN))
		);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		if (!(target.getEntityWorld() instanceof final ServerWorld world)) return;

		MoondriftFormationEntity
			.getOrCreate(world, target)
			.trigger(target, this.getContributors(origin, auraElement, triggeringElement));
	}
}
