package io.github.xrickastley.sevenelements.events;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;

import net.minecraft.world.entity.LivingEntity;

public record ReactionTriggerContext(
	ElementalReaction reaction,
	@Nullable ElementalApplication auraElement,
	@NotNull ElementalApplication triggeringElement,
	double reducedGauge,
	LivingEntity target,
	@Nullable LivingEntity origin
) {
	/**
	 * {@return the {@code ElementComponent} instance of the target}
	 */
	public ElementComponent targetComponent() {
		return ElementComponent.KEY.get(this.target());
	}
}
