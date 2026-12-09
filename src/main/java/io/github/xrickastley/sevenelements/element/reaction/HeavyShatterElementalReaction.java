package io.github.xrickastley.sevenelements.element.reaction;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypeTags;
import io.github.xrickastley.sevenelements.registry.SevenElementsItemTags;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.entity.LivingEntity;

public final class HeavyShatterElementalReaction extends AbstractShatterElementalReaction {
	HeavyShatterElementalReaction() {
		super(
			new Settings(SevenElements.identifier("shatter/heavy"), TextHelper.reaction("reaction.seven-elements.shatter", Colors.SHATTER))
				.auraElement(Element.FREEZE)
				.triggeringElement(Element.PHYSICAL, 0)
		);
	}

	@Override
	public boolean isTriggerable(LivingEntity entity) {
		return ElementComponent.KEY.get(entity).hasElementalApplication(Element.FREEZE)
			&& entity.sevenelements$getPlannedAttacker() instanceof final LivingEntity attacker
			&& entity.sevenelements$getPlannedDamageSource() != null
			&& !entity.sevenelements$getPlannedDamageSource().isIndirect()
			&& (
				attacker.sevenelements$getWeaponStack().isIn(SevenElementsItemTags.HEAVY_WEAPON)
				|| entity.sevenelements$getPlannedDamageSource().isIn(SevenElementsDamageTypeTags.IS_BLUNT)
			);
	}
}
