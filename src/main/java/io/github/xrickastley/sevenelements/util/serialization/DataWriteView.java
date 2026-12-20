package io.github.xrickastley.sevenelements.util.serialization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import java.util.Optional;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.serialization.parser.DynamicParser;

import net.minecraft.world.level.storage.ValueOutput;

/**
 * An abstraction over writing towards a map-like serialization format, mainly done by {@link Codec}.
 */
public interface DataWriteView {
	/**
	 * Wraps a Minecraft {@link ValueOutput} around the Seven Elements {@link DataWriteView}
	 * interface, for simpler multi-version porting.
	 *
	 * @param writeView The {@code WriteView} to wrap.
	 * @return A {@code DataWriteView} instance for {@code ReadView}.
	 */
	public static DataWriteView wrap(ValueOutput writeView) {
		return new ViewImpls.WrappedWriteView(writeView);
	}

	/**
	 * Sets the {@code value} serialized with {@code codec} to be associated with {@code key}.
	 *
	 * @param <A> The type to be serialized with {@code codec}.
	 *
	 * @param key The key to associate.
	 * @param value The value serialize and associate with {@code key}.
	 * @param codec The codec to use in serializing {@code value}
	 */
	public <A> void put(String key, A value, Codec<A> codec);

	/**
	 * Sets the {@code value} serialized with {@code codec} to be associated with {@code key}, if
	 * it is non-null.
	 *
	 * @param <A> The type to be serialized with {@code codec}.
	 *
	 * @param key The key to associate.
	 * @param value The value serialize and associate with {@code key}.
	 * @param codec The codec to use in serializing {@code value}
	 */
	default <A> void putNullable(String key, @Nullable A value, Codec<A> codec) {
		this.putOptional(key, Optional.ofNullable(value), codec);
	}

	/**
	 * Sets the {@code value} serialized with {@code codec} to be associated with {@code key}, of
	 * it is present.
	 *
	 * @param <A> The type to be serialized with {@code codec}.
	 *
	 * @param key The key to associate.
	 * @param value The value serialize and associate with {@code key}.
	 * @param codec The codec to use in serializing {@code value}
	 */
	default <A> void putOptional(String key, Optional<A> value, Codec<A> codec) {
		value.ifPresent(v -> this.put(key, v, codec));
	}

	default void putByte(String key, byte value) {
		this.put(key, value, Codec.BYTE);
	}

	default void putShort(String key, short value) {
		this.put(key, value, Codec.SHORT);
	}

	default void putInt(String key, int value) {
		this.put(key, value, Codec.INT);
	}

	default void putLong(String key, long value) {
		this.put(key, value, Codec.LONG);
	}

	default void putFloat(String key, float value) {
		this.put(key, value, Codec.FLOAT);
	}

	default void putDouble(String key, double value) {
		this.put(key, value, Codec.DOUBLE);
	}

	default void putString(String key, String value) {
		this.put(key, value, Codec.STRING);
	}

	default void putBoolean(String key, boolean value) {
		this.put(key, value, Codec.BOOL);
	}

	public ListView createList(String key);

	public <A> TypedListView<A> createTypedList(String key, Codec<A> codec);

	public DataWriteView createObject(String key);

	public void remove(String key);

	public interface ListView {
		public static <T> ListView create(T list, DynamicOps<T> ops, DynamicParser<T> parser, WriteViewCreator<T> writeViewCreator) {
			return new ViewImpls.AbstractListViewImpl<>(list, ops, parser, writeViewCreator.withArguments(ops, parser));
		}

		public DataWriteView addElement();

		public boolean isEmpty();
	}

	public interface TypedListView<T> {
		public static <T, A> TypedListView<A> create(T list, Codec<A> codec, DynamicOps<T> ops, DynamicParser<T> parser, WriteViewCreator<T> writeViewCreator) {
			return new ViewImpls.AbstractTypedListViewImpl<>(list, codec, ops, parser, writeViewCreator.withArguments(ops, parser));
		}

		public void add(T value);

		public boolean isEmpty();
	}

	public interface WriteViewCreator<T> {
		public DataWriteView create(T data, DynamicOps<T> ops, DynamicParser<T> parser);

		default Function<T, DataWriteView> withArguments(DynamicOps<T> ops, DynamicParser<T> parser) {
			return Functions.with(this::create, ops, parser);
		}
	}
}
