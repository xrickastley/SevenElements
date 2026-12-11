package io.github.xrickastley.sevenelements.interfaces;

import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.ApiStatus;

public interface SevenElementsCommandBossBarSerialized {
	default Optional<UUID> sevenelements$entity() {
		throw new AssertionError("Implemented by mixin");
	}

	@ApiStatus.Internal
	default void sevenelements$entity(Optional<UUID> uuid) {
		throw new AssertionError("Implemented by mixin");
	}
}
