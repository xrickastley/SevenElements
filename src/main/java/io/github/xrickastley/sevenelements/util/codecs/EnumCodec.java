package io.github.xrickastley.sevenelements.util.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import net.minecraft.util.ExtraCodecs;

public class EnumCodec<E extends Enum<E>, R> implements Codec<E> {
	private final Class<E> enumClass;
	private final Codec<R> baseCodec;
	private final Function<? super R, ? extends E> to;
	private final Function<? super E, ? extends R> from;

	private EnumCodec(final Class<E> enumClass, final Codec<R> baseCodec, final Function<? super R, ? extends E> to, final Function<? super E, ? extends R> from) {
		this.enumClass = enumClass;
		this.baseCodec = baseCodec;
		this.to = to;
		this.from = from;
	}

	public static <E extends Enum<E>> Codec<E> byConstant(final Class<E> enumClass) {
		return new EnumCodec<>(
			enumClass,
			Codec.STRING,
			s -> Enum.valueOf(enumClass, s),
			Enum::toString
		);
	}

	public static <E extends Enum<E>> Codec<E> byLenientConstant(final Class<E> enumClass) {
		final Set<String> values = new HashSet<>();

		for (final E value : enumClass.getEnumConstants()) {
			if (!values.add(value.toString().toUpperCase(Locale.ROOT)))
				throw new IllegalArgumentException("Two enum values share the same implicit value: " + value.toString().toUpperCase(Locale.ROOT));
		}

		return new EnumCodec<>(
			enumClass,
			Codec.STRING,
			s -> Stream.of(enumClass.getEnumConstants())
				.filter(e -> e.toString().equalsIgnoreCase(s))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("No enum constant with the implicit value: " + s)),
			Enum::toString
		);
	}

	public static <E extends Enum<E>> Codec<E> byIndex(final Class<E> enumClass) {
		return new EnumCodec<>(
			enumClass,
			ExtraCodecs.NON_NEGATIVE_INT,
			i -> enumClass.getEnumConstants()[i],
			Enum::ordinal
		);
	}

	@Override
	public String toString() {
		return "EnumCodec[" + this.enumClass.getName() + "/" + this.baseCodec.toString() + "]";
	}

	@Override
	public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> ops, T input) {
		return baseCodec
			.decode(ops, input)
			.flatMap(p -> this.wrappedTo(p.getFirst()).map(r -> Pair.of(r, p.getSecond())));
	}

	@Override
	public <T> DataResult<T> encode(E input, DynamicOps<T> ops, T prefix) {
		return baseCodec
			.encode(this.from.apply(input), ops, prefix);
	}

	private DataResult<? extends E> wrappedTo(R value) {
		try {
			return DataResult.success(this.to.apply(value));
		} catch (IllegalArgumentException e) {
			return DataResult.error(() -> "Invalid " + this.enumClass.getClass().getSimpleName() + " value: " + value.toString() + ", " + e.getMessage());
		}
	}
}
