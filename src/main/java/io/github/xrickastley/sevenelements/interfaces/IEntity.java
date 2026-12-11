package io.github.xrickastley.sevenelements.interfaces;

import io.github.xrickastley.sevenelements.component.cca.SpecialStatesComponent;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;

public interface IEntity {
	/**
	 * {@return whether the entity is fully submerged in a fluid in {@code fluidTag}}
	 *
	 * <p>This is a stricter version of {@link Entity#isEyeInFluid(TagKey) isSubmergedIn},
	 * requiring the entity to be fully submerged in a fluid in {@code fluidTag} instead of just
	 * checking whether the fluid in the entity's eye level is a fluid in {@code fluidTag}.
	 *
	 * <p>This method takes into account the entire height of the entity, as given by
	 * {@link Entity#getBbHeight getHeight}.
	 *
	 * @see Entity#isEyeInFluid(TagKey)
	 */
	default boolean sevenelements$isFullySubmergedIn(TagKey<Fluid> fluidTag) {
		return false;
	}

	/**
	 * {@return the special states of this entity}
	 */
	default SpecialStatesComponent sevenelements$getSpecialStates() {
		throw new AssertionError();
	}
}
