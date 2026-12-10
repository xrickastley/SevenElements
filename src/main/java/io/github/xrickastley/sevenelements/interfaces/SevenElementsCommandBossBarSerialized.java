package io.github.xrickastley.sevenelements.interfaces;

import java.util.UUID;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

public interface SevenElementsCommandBossBarSerialized {
	default @Nullable UUID sevenelements$entity() {
		throw new AssertionError("Implemented by mixin");
	}

	@ApiStatus.Internal
	default void sevenelements$entity(UUID uuid) {
		throw new AssertionError("Implemented by mixin");
	}
}
