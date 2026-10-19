package io.github.xrickastley.sevenelements.interfaces;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.ElementalDamageSource;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;

/**
 * A Seven Elements-extension of {@link ProjectileEntity}, mainly for use cases where a projectile
 * (that isn't already an {@link PersistentProjectileEntity}) needs to <b>now</b> account for the
 * projectile stack, and if applicable, the origin stack due to elements.
 * 
 * <p>This injected interface should allow for a smoother integration between Seven Elements and 
 * Minecraft itself, and possibly, other mods that contain projectiles that previously did not need
 * to consider the item stacks used to throw it.
 */
public interface InfusableProjectile {
	/**
	 * Sets the <b>origin stack</b> of this {@code InfusableProjectile}.
	 * 
	 * <p>This refers to the item used to shoot the projectile, if any. For example, when an arrow
	 * is shot with a bow, the item stack containing the bow used to shoot the arrow is the 
	 * <b>origin stack</b>.
	 * 
	 * <p>You may opt to not call this method of no such item exists. However, if one does, you 
	 * should consider calling this method, as elemental infusions on the origin stack will not 
	 * properly take effect if left unset.
	 * 
	 * @param originStack The item used to shoot the projectile, if any.
	 */
	default void sevenelements$setOriginStack(@Nullable ItemStack originStack) {
		throw new AssertionError("Implemented by mixin");
	}

	/**
	 * Sets the <b>projectile stack</b> of this {@code InfusableProjectile}.
	 * 
	 * <p>This refers to the projectile item itself. For example, when an arrow is shot with a bow,
	 * the item stack containing the shot arrow is the <b>projectile stack</b>.
	 * 
	 * <p>You should call this method, otherwise, elemental infusions on the projectile itself will
	 * not properly take effect if left unset.
	 * 
	 * @param originStack The item used to shoot the projectile, if any.
	 */
	default void sevenelements$setProjectileStack(ItemStack projectileStack) {
		throw new AssertionError("Implemented by mixin");
	}

	/**
	 * {@return the <b>origin stack</b> of this {@code InfusableProjectile}, if any is set}
	 */
	default @Nullable ItemStack sevenelements$getOriginStack() {
		throw new AssertionError("Implemented by mixin");
	}

	/**
	 * {@return the <b>projectile stack</b> of this {@code InfusableProjectile}, if any is set}
	 */
	default @Nullable ItemStack sevenelements$getProjectileStack() {
		throw new AssertionError("Implemented by mixin");
	}

	default Optional<ElementalDamageSource> sevenelements$attemptInfusion(DamageSource source) {
		throw new AssertionError("Implemented by mixin");
	}
}
