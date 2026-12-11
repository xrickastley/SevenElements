package io.github.xrickastley.sevenelements.interfaces;

import net.minecraft.world.damagesource.DamageSource;

public interface IPlayerEntity {
	/**
	 * Returns if the provided {@code DamageSource} corresponds to a "critical hit" from this
	 * {@code PlayerEntity}.
	 *
	 * @param source The {@code DamageSource} to test.
	 */
	default boolean sevenelements$isCrit(DamageSource source) {
		throw new AssertionError("Implemented by mixin");
	}

	/**
	 * Returns the critical damage used for {@code DamageSource}.
	 *
	 * @param source The {@code DamageSource} to get the critical damage of.
	 */
	default float sevenelements$getCritDMGFor(DamageSource source) {
		throw new AssertionError("Implemented by mixin");
	}
}
