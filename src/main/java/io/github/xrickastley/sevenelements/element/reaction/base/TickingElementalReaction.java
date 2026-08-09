package io.github.xrickastley.sevenelements.element.reaction.base;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.component.ElementComponent.TickedReactionData;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.util.Functions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

public abstract class TickingElementalReaction extends ElementalReaction {
	private static final List<TickingElementalReaction> INSTANCES = new ArrayList<>();

	protected final int cooldown;

	protected TickingElementalReaction(Settings settings, int cooldown) {
		super(settings);

		TickingElementalReaction.INSTANCES.add(this);

		this.cooldown = cooldown;
	}

	@ApiStatus.Internal
	public static void tickAllFor(LivingEntity entity) {
		TickingElementalReaction.INSTANCES
			.stream()
			.sorted(Comparator.comparingInt(ElementalReaction::getReactionPriority).reversed())
			.forEach(Functions.withArgument(TickingElementalReaction::tickFor, entity));
	}

	public final int getCooldown() {
		return this.cooldown;
	}

	public abstract Identifier getDataKey();

	protected abstract void tickFor(LivingEntity entity);

	protected final TickedReactionData.View getReactionData(LivingEntity entity) {
		return ElementComponent.KEY.get(entity).getTickedReactionData(this);
	}

	protected final boolean isOnCooldownFor(LivingEntity entity) {
		return this.getReactionData(entity).isOnCooldown();
	}

	protected final void triggerCooldownFor(LivingEntity entity) {
		this.getReactionData(entity).triggerCooldown();
	}

	protected final boolean triggerWithDataOrigin(LivingEntity entity) {
		final TickedReactionData.View data = this.getReactionData(entity);

		return this.trigger(entity, data.getOrigin());
	}
}
