package io.github.xrickastley.sevenelements.element.reaction.base;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public sealed interface DamageModifyingReaction
	permits AdditiveElementalReaction, AmplifyingElementalReaction
{
	default float modifyDamage(float damage, @NotNull Entity origin) {
		return this.modifyDamage(damage, origin.getWorld(), origin);
	}

	default float modifyDamage(float damage, World world) {
		return this.modifyDamage(damage, world, null);
	}

	public float modifyDamage(float damage, World world, @Nullable Entity origin);

	public Phase getPhase();

	public static enum Phase {
		BASE, TOTAL
	}
}
