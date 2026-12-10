package io.github.xrickastley.sevenelements.interfaces;

import com.mojang.serialization.Codec;

import java.util.Optional;

import io.github.xrickastley.sevenelements.SevenElements;

public interface SevenElementsReadView {
	default <T> Optional<T> readAs(Codec<T> codec) {
		SevenElements.sublogger()
			.warn("{} does not implement the readAs operation, returning empty Optional!", this.getClass().getTypeName());

		return Optional.empty();
	}
}
