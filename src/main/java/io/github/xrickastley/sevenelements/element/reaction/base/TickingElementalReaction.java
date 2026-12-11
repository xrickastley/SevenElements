package io.github.xrickastley.sevenelements.element.reaction.base;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.collect.Multimaps;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent.TickedReactionData;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.util.Consumers;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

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
		final Multimap<Identifier, TickingElementalReaction> multimap = TickingElementalReaction.INSTANCES
			.stream()
			.collect(Multimaps.toMultimap(
				TickingElementalReaction::getDataKey,
				Function.identity(),
				() -> MultimapBuilder
					.hashKeys()
					.treeSetValues(Comparator.comparingInt(ElementalReaction::getReactionPriority).reversed())
					.build()
			));

		for (final Map.Entry<Identifier, Collection<TickingElementalReaction>> entry : multimap.asMap().entrySet()) {
			entry
				.getValue()
				.stream()
				.filter(Predicates.with(TickingElementalReaction::shouldTickFor, entity))
				.findFirst()
				.ifPresent(Consumers.with(TickingElementalReaction::tickFor, entity));
		}
	}

	public final int getCooldown() {
		return this.cooldown;
	}

	/**
	 * Whether this elemental reaction is triggerable, without considering the cooldown.
	 * @param entity The entity to trigger this reaction on.
	 */
	public abstract boolean isTriggerableWithoutCooldown(LivingEntity entity);

	/**
	 * {@return the data key of this ticking elemental reaction}
	 *
	 * <p>The data key determines which reactions are grouped together. Reactions with the same
	 * data key will share cooldown values, and only a <b>single</b> reaction out of all other
	 * reactions is ticked, determined by the reaction with the highest priority that has the
	 * return value of {@link #isTriggerableWithoutCooldown()} as {@code true}.
	 */
	public abstract Identifier getDataKey();

	/**
	 * Whether this elemental reaction should be ticked for {@code entity}.
	 * @param entity The entity to tick this reaction for.
	 */
	protected boolean shouldTickFor(LivingEntity entity) {
		return this.isTriggerableWithoutCooldown(entity);
	}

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
