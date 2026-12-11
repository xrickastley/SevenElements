package io.github.xrickastley.sevenelements.interfaces;

import com.mojang.serialization.Codec;

import io.github.xrickastley.sevenelements.SevenElements;

public interface SevenElementsWriteView {
	default <T> void writeAs(Codec<T> codec, T value) {
		SevenElements.sublogger()
			.warn("{} does not implement the writeAs operation, ignoring!", this.getClass().getTypeName());
	}
}
