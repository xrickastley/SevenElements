package io.github.xrickastley.sevenelements.element.reaction;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;

import net.minecraft.world.entity.LivingEntity;

public abstract sealed class AbstractLunarBloomElementalReaction
	extends AbstractBloomElementalReaction
	permits LunarDendroBloomElementalReaction, LunarHydroBloomElementalReaction, LunarQuickenBloomElementalReaction
{
	AbstractLunarBloomElementalReaction(Settings settings) {
		super(
			settings
				.type(Type.SPECIAL)
				.reactionCoefficient(1.0)
				.reactionPriority(1)
				.condition(ReactionPredicates.hasAttribute(ElementalAttributes.MOONSIGN))
				.reactionBonusAttributesFinal(SevenElementsAttributes.LUNAR_REACTION_DMG_BONUS, SevenElementsAttributes.LUNAR_BLOOM_DMG_BONUS)
		);
	}

	@Override
	protected void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin) {
		super.onReaction(target, auraElement, triggeringElement, reducedGauge, origin);

		for (final LivingEntity contributor : this.getContributors(origin, auraElement, triggeringElement)) {
			ElementComponent.KEY.get(contributor)
				.getVerdantDew()
				.resetDuration();

			ElementComponent.sync(contributor);
		}
	}
}
