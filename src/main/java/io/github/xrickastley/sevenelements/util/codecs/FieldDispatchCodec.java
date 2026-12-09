package io.github.xrickastley.sevenelements.util.codecs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;

import java.util.Collection;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * A class that allows the aggregation of an arbitrary amount of map codecs into a single codec for
 * some type. This allows builidng a codec for a type that has functionality extended by tools like
 * Mixin.
 *
 * @param <A> The type of the object.
 */
public final class FieldDispatchCodec<A> extends MapCodec<A> {
	private final MapCodec<A> baseCodec;
	private final Supplier<Collection<Field<A, ?>>> fieldsSupplier;

	private FieldDispatchCodec(MapCodec<A> baseCodec, Supplier<Collection<Field<A, ?>>> fieldSupplier) {
		this.baseCodec = baseCodec;
		this.fieldsSupplier = fieldSupplier;
	}

	/**
	 * Creates a {@code FieldDispatchCodec} with the provided {@code baseCodec}.
	 *
	 * <p>If a field exists such that it exists on both the {@code baseCodec} and the collection
	 * returned by {@code fieldSupplier}, the added field <i>effectively</i> has the higher
	 * priority.
	 *
	 * @param <A> The type of the object.
	 * @param baseCodec The codec for the type.
	 * @param fieldsSupplier A supplier containing a collection of {@code FieldDispatchCodec.Field}.
	 */
	public static <A> FieldDispatchCodec<A> withBase(MapCodec<A> baseCodec, Supplier<Collection<Field<A, ?>>> fieldsSupplier) {
		return new FieldDispatchCodec<>(baseCodec, fieldsSupplier);
	}

	@Override
	public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
		final DataResult<A> baseResult = this.baseCodec.decode(ops, input);

		return this.fieldsSupplier.get()
			.stream()
			.map(field -> field.decode(ops, input))
			.reduce(
				baseResult,
				(a, fieldResult) -> fieldResult.apply(a),
				(a, b) -> a.apply2stable((a2, ignore) -> a2, b)
			);
	}

	@Override
	public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
		this.baseCodec.encode(input, ops, prefix);
		this.fieldsSupplier.get()
			.stream()
			.forEach(field -> field.encode(input, ops, prefix));

		return prefix;
	}

	@Override
	public <T> Stream<T> keys(DynamicOps<T> ops) {
		return Stream.concat(
			this.baseCodec.keys(ops),
			this.fieldsSupplier.get()
				.stream()
				.flatMap(field -> field.keys(ops))
		).distinct();
	}

	@Override
	public String toString() {
		return "FieldDispatchCodec[" + this.baseCodec.toString() + "]";
	}

	public static record Field<O, A>(MapCodec<A> mapCodec, Function<O, A> getter, BiFunction<O, A, O> setter) {
		public Field(String key, Codec<A> codec, Function<O, A> getter, BiFunction<O, A, O> setter) {
			this(codec.fieldOf(key), getter, setter);
		}

		private <T> Result<O, A> decode(DynamicOps<T> ops, MapLike<T> input) {
			return new Result<>(this, this.mapCodec.decode(ops, input));
		}

		private <T> RecordBuilder<T> encode(O input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
			this.mapCodec.encode(this.getter.apply(input), ops, prefix);

			return prefix;
		}

		private <T> Stream<T> keys(DynamicOps<T> ops) {
			return this.mapCodec.keys(ops);
		}

		private static record Result<O, A>(Field<O, A> field, DataResult<A> result) {
			private <T> DataResult<O> apply(DataResult<O> baseResult) {
				return baseResult.apply2stable(this.field.setter, this.result);
			}
		}
	}
}
