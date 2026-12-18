package io.github.xrickastley.sevenelements.interfaces;

import io.github.xrickastley.sevenelements.component.cca.SpecialStatesComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;

public interface IEntity {
	/**
	 * {@return whether the entity is fully submerged in a fluid of {@code fluidId}}
	 *
	 * <p>This is a stricter version of {@link Entity#isEyeInFluid(TagKey) isSubmergedIn},
	 * requiring the entity to be fully submerged in a fluid of {@code fluidId} instead of just
	 * checking whether the fluid of the entity's eye level is a fluid of {@code fluidId}.
	 *
	 * This method takes into account the entire height of the entity, as given by
	 * {@link Entity#getBbHeight getHeight}.
	 *
	 * @see Entity#isEyeInFluid(TagKey)
	 */
	default boolean sevenelements$isFullySubmergedIn(ResourceKey<Fluid> fluidId) {
		return false;
	}

	/**
	 * {@return the special states of this entity}
	 */
	default SpecialStatesComponent sevenelements$getSpecialStates() {
		throw new AssertionError();
	}
}
