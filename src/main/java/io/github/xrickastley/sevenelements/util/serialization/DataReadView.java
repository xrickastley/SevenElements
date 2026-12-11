package io.github.xrickastley.sevenelements.util.serialization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.serialization.parser.DynamicParser;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;

/**
 * An abstraction over reading from a map-like serialization format, mainly done by {@link Codec}.
 */
public interface DataReadView {
	/**
	 * Wraps a Minecraft {@link ValueInput} around the Seven Elements {@link DataReadView} interface,
	 * for simpler multi-version porting.
	 *
	 * @param readView The {@code ReadView} to wrap.
	 * @return A {@code DataReadView} instance for {@code ReadView}.
	 */
	public static DataReadView wrap(ValueInput readView) {
		return new ViewImpls.WrappedReadView(readView);
	}

	/**
	 * {@return whether {@code key} exists}
	 * @param key The key to check for.
	 */
	public boolean contains(String key);

	/**
	 * {@return the value associated with {@code key}, read with the provided {@code codec}}
	 *
	 * @param <A> The expected type of the decoded value.
	 *
	 * @param key The key to retrieve.
	 * @param codec The codec to use in reading the value associated with {@code key}.
	 */
	public <A> A get(String key, Codec<A> codec);

	/**
	 * {@return the value associated with {@code key}, read with the provided {@code codec}}
	 *
	 * <p>If deserialization fails, or if the key does not exist, an empty {@link Optional} is
	 * returned.
	 *
	 * @param <A> The expected type of the decoded value.
	 *
	 * @param key The key to retrieve.
	 * @param codec The codec to use in reading the value associated with {@code key}.
	 * @see #getStrictOptional(String, Codec) for strict optional parsing.
	 */
	public <A> Optional<A> getOptional(String key, Codec<A> codec);

	default <A> @Nullable A getNullable(String key, Codec<A> codec) {
		return this
			.getOptional(key, codec)
			.orElse(null);
	}

	/**
	 * {@return the value associated with {@code key}, read with the provided {@code codec}}
	 *
	 * <p>If the key does not exist, an empty {@link Optional} is returned. If deserialization
	 * fails, a {@link DataException} is thrown.
	 *
	 * @param <A> The expected type of the decoded value.
	 *
	 * @param key The key to retrieve.
	 * @param codec The codec to use in reading the value associated with {@code key}.
	 */
	default <A> Optional<A> getStrictOptional(String key, Codec<A> codec) {
		return this.contains(key)
			? Optional.of(this.get(key, codec))
			: Optional.empty();
	}

	default byte getByte(String key) {
		return this.getOptional(key, Codec.BYTE).orElse((byte) 0);
	}

	default short getShort(String key) {
		return this.getOptional(key, Codec.SHORT).orElse((short) 0);
	}

	default int getInt(String key) {
		return this.getOptional(key, Codec.INT).orElse(0);
	}

	default long getLong(String key) {
		return this.getOptional(key, Codec.LONG).orElse(0L);
	}

	default float getFloat(String key) {
		return this.getOptional(key, Codec.FLOAT).orElse(0f);
	}

	default double getDouble(String key) {
		return this.getOptional(key, Codec.DOUBLE).orElse(0d);
	}

	default String getString(String key) {
		return this.getOptional(key, Codec.STRING).orElse("");
	}

	default boolean getBoolean(String key) {
		return this.getOptional(key, Codec.BOOL).orElse(false);
	}

	public ListView<DataReadView> getList(String key);

	public <A> ListView<A> getTypedList(String key, Codec<A> codec);

	public DataReadView getObject(String key);

	/**
	 * Overwrites all elements in the provided {@code collection} with the deserialized values.
	 *
	 * <p>The codec used in reading the value associated with {@code key} <b>must</b> decode to a
	 * {@link Collection}.
	 *
	 * @param <A> The type of the elements of the collection.
	 * @param <C> The full type of the collection.
	 *
	 * @param key The key to retrieve.
	 * @param codec The codec to use in reading the value associated with {@code key}.
	 * @param collection The collection to overwrite values for.
	 */
	default <A, C extends Collection<A>> void overwrite(String key, Codec<C> codec, C collection) {
		if (!this.contains(key))
			return;

		final C newColl = this.get(key, codec);

		collection.clear();
		collection.addAll(newColl);
	}

	/**
	 * Overwrites all entries in the provided {@code map} with the deserialized values.
	 *
	 * <p>The codec used in reading the value associated with {@code key} <b>must</b> decode to a
	 * {@link Map}.
	 *
	 * @param <K> The type of the map keys.
	 * @param <V> The type of the map elements.
	 * @param <M> The full type of the map.
	 *
	 * @param key The key to retrieve.
	 * @param codec The codec to use in reading the value associated with {@code key}.
	 * @param map The map to overwrite values for.
	 */
	default <K, V, M extends Map<K, V>> void overwrite(String key, Codec<M> codec, M map) {
		if (!this.contains(key))
			return;

		final M newMap = this.get(key, codec);

		map.clear();
		map.putAll(newMap);
	}

	/**
	 * Overwrites the data tracked value associated with {@code trackedData} with the deserialized
	 * value.
	 *
	 * @param <A> The type of the data tracked value.
	 *
	 * @param key The key to retrieve.
	 * @param codec The codec to use in reading the value associated with {@code key}.
	 * @param dataTracker The data tracker holding the tracked data.
	 * @param trackedData The tracked data to overwrite the value for.
	 */
	default <A> void overwrite(String key, Codec<A> codec, SynchedEntityData dataTracker, EntityDataAccessor<A> trackedData) {
		if (!this.contains(key))
			return;

		final A newData = this.get(key, codec);

		dataTracker.set(trackedData, newData);
	}

	default <O extends Overwritable<O>> void overwrite(String key, Codec<O> codec, O overwritable) {
		if (!this.contains(key))
			return;

		final O newData = this.get(key, codec);

		overwritable.overwrite(newData);
	}

	public interface ListView<T> extends Iterable<T> {
		public static <T> ListView<T> ofStream(Supplier<Stream<T>> streamSupplier) {
			return new ViewImpls.StreamListViewImpl<>(streamSupplier);
		}

		public boolean isEmpty();

		public Stream<T> stream();
	}

	public interface ReadViewCreator<T> {
		public DataReadView create(T data, DynamicOps<T> ops, DynamicParser<T> parser);

		default Function<T, DataReadView> withArguments(DynamicOps<T> ops, DynamicParser<T> parser) {
			return Functions.with(this::create, ops, parser);
		}
	}
}
