package io.github.xrickastley.sevenelements.util.codecs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.codecs.KeyDispatchCodec;

import java.util.function.Function;

public class DefaultedKeyDispatchCodec<K, V> extends KeyDispatchCodec<K, V> {
	private static final String COMPRESSED_VALUE_KEY = "value";
	private final MapCodec<K> keyCodec;
	private final Function<? super V, ? extends DataResult<? extends K>> type;
	private final Function<? super K, ? extends DataResult<? extends MapDecoder<? extends V>>> decoder;
	private final MapCodec<V> defaultCodec;


	protected DefaultedKeyDispatchCodec(final String typeKey, final Codec<K> keyCodec, final Function<? super V, ? extends DataResult<? extends K>> type, final Function<? super K, ? extends DataResult<? extends MapDecoder<? extends V>>> decoder, final Function<? super V, ? extends DataResult<? extends MapEncoder<V>>> encoder, MapCodec<V> defaultCodec) {
		this(keyCodec.fieldOf(typeKey), type, decoder, encoder, defaultCodec);
	}

	protected DefaultedKeyDispatchCodec(final MapCodec<K> keyCodec, final Function<? super V, ? extends DataResult<? extends K>> type, final Function<? super K, ? extends DataResult<? extends MapDecoder<? extends V>>> decoder, final Function<? super V, ? extends DataResult<? extends MapEncoder<V>>> encoder, MapCodec<V> defaultCodec) {
		super(keyCodec, type, decoder, encoder);

		this.keyCodec = keyCodec;
		this.type = type;
		this.decoder = decoder;
		this.defaultCodec = defaultCodec;
	}

	/**
	 * Assumes codec(type(V)) is MapCodec<V>
	 */
	public DefaultedKeyDispatchCodec(final String typeKey, final Codec<K> keyCodec, final Function<? super V, ? extends DataResult<? extends K>> type, final Function<? super K, ? extends DataResult<? extends MapCodec<? extends V>>> codec, MapCodec<V> defaultCodec) {
		this(typeKey, keyCodec, type, codec, v -> getCodec(type, codec, v), defaultCodec);
	}

	public static <E, A> MapCodec<E> defaultedDispatch(final Codec<A> keyCodec, final Function<? super E, ? extends A> type, final Function<? super A, ? extends MapCodec<? extends E>> codec, MapCodec<E> defaultCodec) {
		return defaultedDispatch("type", keyCodec, type, codec, defaultCodec);
	}

	public static <E, A> MapCodec<E> defaultedDispatch(final String typeKey, final Codec<A> keyCodec, final Function<? super E, ? extends A> type, final Function<? super A, ? extends MapCodec<? extends E>> codec, MapCodec<E> defaultCodec) {
		return new DefaultedKeyDispatchCodec<>(typeKey, keyCodec, type.andThen(DataResult::success), codec.andThen(DataResult::success), defaultCodec);
	}

	@Override
	public <T> DataResult<V> decode(final DynamicOps<T> ops, final MapLike<T> input) {
		return keyCodec.decode(ops, input).flatMap(type ->
			decoder.apply(type).flatMap(elementDecoder -> {
				if (ops.compressMaps()) {
					final T value = input.get(ops.createString(COMPRESSED_VALUE_KEY));

					if (value == null)
						return defaultCodec.decode(ops, input);

					return elementDecoder.decoder().parse(ops, value).map(Function.identity());
				}
				return elementDecoder.decode(ops, input).map(Function.identity());
			})
		);
	}

	@SuppressWarnings("unchecked")
	private static <K, V> DataResult<? extends MapEncoder<V>> getCodec(final Function<? super V, ? extends DataResult<? extends K>> type, final Function<? super K, ? extends DataResult<? extends MapEncoder<? extends V>>> encoder, final V input) {
		return type.apply(input)
			.<MapEncoder<? extends V>>flatMap(key -> encoder.apply(key).map(Function.identity()))
			.map(c -> ((MapEncoder<V>) c));
	}

	@Override
	public String toString() {
		return "DefaultedKeyDispatchCodec[" + keyCodec.toString() + " " + type + " " + decoder + "]";
	}
}
