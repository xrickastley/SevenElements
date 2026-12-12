package io.github.xrickastley.sevenelements.interfaces;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.CritMultiplierContext;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public interface ILivingEntity {
	/**
	 * Gets the "planned" attacker. This is updated at the <i>very</i> start of the damage method,
	 * meaning that the attacker may not be able to attack after all succeeding conditions are
	 * checked.
	 *
	 * <p>This is the attacker of the <i>most recent</i> {@code DamageSource} passed through
	 * {@link LivingEntity#hurtServer LivingEntity#damage}.
	 *
	 * @see LivingEntity#getLastHurtByMob()
	 */
	default @Nullable Entity sevenelements$getPlannedAttacker() {
		return null;
	}

	/**
	 * Gets the "planned" damage source. This is updated at the <i>very</i> start of the damage
	 * method, meaning that the damage source may not be applied after all succeeding conditions
	 * are checked.
	 *
	 * <p>This is the <i>most recent</i> {@code DamageSource} passed through
	 * {@link LivingEntity#hurtServer LivingEntity#damage}.
	 */
	default @Nullable DamageSource sevenelements$getPlannedDamageSource() {
		return null;
	}

	/**
	 * Sets whether the damage was blocked by the Crystallize Shield.
	 *
	 * <p>To <b>only</b> be used by subclasses of {@code LivingEntity} that don't call upon
	 * {@link LivingEntity#actuallyHurt LivingEntity#applyDamage}.
	 */
	default void sevenelements$setBlockedByCrystallizeShield(boolean blocked) {}

	/**
	 * {@return whether this entity is touching water, is being rained on, or is touching a bubble
	 * column} <br> <br>
	 *
	 * Seven Elements's reimplementation of {@code Entity#isWet}, on living entities handled via
	 * Mixin and Interface Injection.
	 *
	 * @see net.minecraft.world.entity.Entity#isInWater()
	 * @see net.minecraft.world.entity.Entity#isInRain()
	 */
	default boolean sevenelements$isWet() {
		return false;
	}

	/**
	 * Generates and returns the critical multiplier.
	 *
	 * <p>A value of {@code 0} may be <b>intentionally</b> returned if the critical rate check
	 * fails. Otherwise, a number representing the multiplier is returned. To get the actual
	 * multiplier, use {@link ILivingEntity#sevenelements$getCritMultiplier()}.
	 *
	 * @see ILivingEntity#sevenelements$getCritMultiplier()
	 */
	default double sevenelements$generateCritMultiplier() {
		return this.sevenelements$generateCritMultiplierContext().multiplier();
	}

	/**
	 * Generates and returns a critical multiplier context.
	 *
	 * <p>A value of {@code 0} may be <b>intentionally</b> returned if the critical rate check
	 * fails. Otherwise, a number representing the multiplier is returned. To get the actual
	 * multiplier, use {@link ILivingEntity#sevenelements$getCritMultiplier()}.
	 *
	 * @see ILivingEntity#sevenelements$getCritMultiplier()
	 */
	default CritMultiplierContext sevenelements$generateCritMultiplierContext() {
		throw new AssertionError("Implemented by mixin");
	}

	/**
	 * Returns the entity's critical damage multiplier.
	 *
	 * <p>For player entities, this will <b>not</b> factor in the 50% critical damage provided
	 * by Minecraft's combat system when performing a critical hit.
	 */
	default double sevenelements$getCritMultiplier() {
		throw new AssertionError("Implemented by mixin");
	}
}
