package io.github.xrickastley.sevenelements.interfaces;

import com.mojang.serialization.Codec;

import org.spongepowered.asm.mixin.Unique;

public interface SevenElementsWriteView {
	@Unique
	default <T> void writeAs(Codec<T> codec, T value) {}
}
