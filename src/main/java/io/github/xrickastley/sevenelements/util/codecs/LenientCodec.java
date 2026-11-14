package io.github.xrickastley.sevenelements.util.codecs;

import java.util.Optional;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

public class LenientCodec<A> implements Codec<Optional<A>> {
	private final Codec<A> elementCodec;

	public LenientCodec(final Codec<A> elementCodec) {
    	this.elementCodec = elementCodec;
    }

	public static <A> LenientCodec<A> of(final Codec<A> elementCodec) {
		return new LenientCodec<>(elementCodec);
	}

	@Override
	public <T> DataResult<Pair<Optional<A>, T>> decode(DynamicOps<T> ops, T input) {
		return this.elementCodec
			.decode(ops, input)
			.map(pair -> Pair.of(Optional.of(pair.getFirst()), pair.getSecond()));
	}

	@Override
	public <T> DataResult<T> encode(Optional<A> input, DynamicOps<T> ops, T prefix) {
		return input
			.map(v -> this.elementCodec.encode(v, ops, prefix))
			.orElse(DataResult.success(prefix));
	}

	@Override
	public String toString() {
		return "LenientCodec[" + this.elementCodec + "]";
	}
}
