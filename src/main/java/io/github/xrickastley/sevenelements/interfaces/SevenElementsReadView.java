package io.github.xrickastley.sevenelements.interfaces;

import com.mojang.serialization.Codec;

import java.util.Optional;

import org.spongepowered.asm.mixin.Unique;

public interface SevenElementsReadView {
	@Unique
	default <T> Optional<T> readAs(Codec<T> codec) {
		return Optional.empty();
	}
}
