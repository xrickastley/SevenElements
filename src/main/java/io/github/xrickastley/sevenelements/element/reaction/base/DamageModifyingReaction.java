package io.github.xrickastley.sevenelements.element.reaction.base;

import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Functions;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public sealed interface DamageModifyingReaction
	extends Comparable<DamageModifyingReaction>
	permits AdditiveElementalReaction, AmplifyingElementalReaction
{
	public static float applyModifiers(float damage, World world, @Nullable Entity origin, Phase phase, List<ElementalReaction> reactions) {
		return reactions
			.stream()
			.<DamageModifyingReaction>mapMulti((reaction, mapper) ->
				ClassInstanceUtil.ifInstanceOfAnd(reaction, DamageModifyingReaction.class, Functions.composePredicate(DamageModifyingReaction::getPhase, Predicate.isEqual(phase)), mapper)
			)
			.reduce(damage, (acc, reaction) -> reaction.modifyDamage(acc, world, origin), Float::sum);
	}

	default float modifyDamage(float damage, @NotNull Entity origin) {
		return this.modifyDamage(damage, origin.getWorld(), origin);
	}

	default float modifyDamage(float damage, World world) {
		return this.modifyDamage(damage, world, null);
	}

	public float modifyDamage(float damage, World world, @Nullable Entity origin);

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
