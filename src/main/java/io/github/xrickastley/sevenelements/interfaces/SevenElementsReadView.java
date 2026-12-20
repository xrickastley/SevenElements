package io.github.xrickastley.sevenelements.interfaces;

import com.mojang.serialization.Codec;

import java.util.Optional;

public interface SevenElementsReadView {
	default <T> Optional<T> readAs(Codec<T> codec) {
		return Optional.empty();
	}
}
