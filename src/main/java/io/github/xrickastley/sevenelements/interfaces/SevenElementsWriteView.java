package io.github.xrickastley.sevenelements.interfaces;

import com.mojang.serialization.Codec;

public interface SevenElementsWriteView {
	default <T> void writeAs(Codec<T> codec, T value) {}
}
