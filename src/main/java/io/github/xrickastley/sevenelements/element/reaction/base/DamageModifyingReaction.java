package io.github.xrickastley.sevenelements.element.reaction.base;

import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public sealed interface DamageModifyingReaction
	extends Comparable<DamageModifyingReaction>
	permits AdditiveElementalReaction, AmplifyingElementalReaction
{
	public static float applyModifiers(float damage, ServerLevel world, @Nullable Entity origin, Phase phase, List<ElementalReaction> reactions) {
		return reactions
			.stream()
			.<DamageModifyingReaction>mapMulti((reaction, mapper) ->
				ClassInstanceUtil.ifInstanceOfAnd(reaction, DamageModifyingReaction.class, Predicates.map(DamageModifyingReaction::getPhase, Predicate.isEqual(phase)), mapper)
			)
			.reduce(damage, (acc, reaction) -> reaction.modifyDamage(acc, world, origin), Float::sum);
	}

	default float modifyDamage(float damage, @NotNull Entity origin) {
		return origin.level() instanceof final ServerLevel world
			? this.modifyDamage(damage, world, origin)
			: damage;
	}

	default float modifyDamage(float damage, ServerLevel world) {
		return this.modifyDamage(damage, world, null);
	}

	public float modifyDamage(float damage, ServerLevel world, @Nullable Entity origin);

	public Phase getPhase();

	public int getOrder();

	@Override
	default int compareTo(DamageModifyingReaction o) {
		return Integer.compare(this.getOrder(), o.getOrder());
	}

	public static enum Phase {
		BASE, TOTAL
	}
}
