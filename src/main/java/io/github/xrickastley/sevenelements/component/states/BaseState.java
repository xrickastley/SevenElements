package io.github.xrickastley.sevenelements.component.states;

import net.minecraft.world.entity.Entity;

public interface BaseState<E extends Entity> {
	default void onSet(E owner) {}

	default void onRemove(E owner) {}

	default void clientTick(E owner) {}

	default void serverTick(E owner) {}
}
