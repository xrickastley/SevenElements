package io.github.xrickastley.sevenelements.interfaces;

import net.minecraft.world.damagesource.DamageSource;

public interface IDamageSource {
	/**
	 * Sets whether the damage text should be displayed.
	 *
	 * @param display Whether the damage text associated with this damage source should be
	 * displayed.
	 */
	default DamageSource sevenelements$shouldDisplayDamage(boolean display) {
		throw new AssertionError("Implemented by mixin");
	}

	/**
	 * Sets whether the damage attributed with this source should be considered a critical hit.
	 *
	 * <p>This will <b>not</b> modify anything else, other than the way it is rendered on the
	 * client.
	 *
	 * @param is Whether the damage attributed with this damage source is considered a critical
	 * hit.
	 */
	default DamageSource sevenelements$isCrit(boolean isCrit) {
		throw new AssertionError("Implemented by mixin");
	}

	/**
	 * {@return whether the damage text should be displayed}
	 */
	default boolean sevenelements$displayDamage() {
		return true;
	}

	/**
	 * {@return whether the damage attributed with this damage source is considered a critical hit}
	 */
	default boolean sevenelements$isCrit() {
		return false;
	}
}
