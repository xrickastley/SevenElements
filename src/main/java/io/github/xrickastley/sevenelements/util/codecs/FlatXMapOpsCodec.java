package io.github.xrickastley.sevenelements.util.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

public class FlatXMapOpsCodec<T, A> implements Codec<A> {
	private final Codec<T> elementCodec;
	private final MappingFunction<T, A> mappingFunction;

	public FlatXMapOpsCodec(Codec<T> elementCodec, MappingFunction<T, A> mappingFunction) {
		this.elementCodec = elementCodec;
		this.mappingFunction = mappingFunction;
	}

	public <U extends Object> DataResult<Pair<A, U>> decode(DynamicOps<U> ops, U input) {
		return this.elementCodec
			.decode(ops, input)
			.flatMap(pair -> 
				this.mappingFunction
					.to(ops, pair.getFirst())
					.map(v -> Pair.of(v, pair.getSecond()))
			);
	};

	public <U extends Object> DataResult<U> encode(A input, DynamicOps<U> ops, U prefix) {
		return this.mappingFunction
			.from(ops, input)
			.flatMap(v -> this.elementCodec.encode(v, ops, prefix));
	};

	@Override
	public String toString() {
		return "FlatXMapOpsCodec[" + this.mappingFunction + "/" + this.elementCodec + "]"; 
	}

	static interface MappingFunction<B, T> {
		<U extends Object> DataResult<T> to(DynamicOps<U> ops, B input);

		<U extends Object> DataResult<B> from(DynamicOps<U> ops, T input);
	}
}
