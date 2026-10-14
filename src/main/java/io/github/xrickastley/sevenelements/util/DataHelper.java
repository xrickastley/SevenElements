package io.github.xrickastley.sevenelements.util;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.util.functions.TriConsumer;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryOps.RegistryInfo;
import net.minecraft.registry.RegistryOps.RegistryInfoGetter;
import net.minecraft.registry.RegistryWrapper;

public final class DataHelper {
	/**
	 * A registry info getter instance for static registries.
	 * 
	 * <p>Use this along with {@link RegistryOps#of} to create a dynamic ops instance that can
	 * serialize and deserialize entries of static registries.
	 */
	public static final RegistryInfoGetter STATIC_REGISTRY_LOOKUP = new StaticRegistryInfoGetter();

	private static final Logger LOGGER = SevenElements.sublogger();

	private DataHelper() {}

	private static <T> Optional<T> baseGet(NbtCompound nbt, String key, Codec<T> codec, @Nullable RegistryWrapper.WrapperLookup registry) {
		final DynamicOps<NbtElement> dynamicOps = registry != null
			? registry.getOps(NbtOps.INSTANCE)
			: RegistryOps.of(NbtOps.INSTANCE, DataHelper.STATIC_REGISTRY_LOOKUP);

		return codec
			.parse(dynamicOps, nbt.get(key))
			.resultOrPartial(LOGGER::error);
	}

	public static <T> T get(NbtCompound nbt, String key, Codec<T> codec) {
		return DataHelper.get(nbt, key, codec, null);
	}

	public static <T> T get(NbtCompound nbt, String key, Codec<T> codec, @Nullable RegistryWrapper.WrapperLookup registry) {
		return DataHelper
			.baseGet(nbt, key, codec, registry)
			.orElseThrow(() -> new NbtException("Expected valid value for required field: " + key));
	}

	public static <T> Optional<T> getStrictOptional(NbtCompound nbt, String key, Codec<T> codec) {
		return DataHelper.getStrictOptional(nbt, key, codec, null);
	}

	public static <T> Optional<T> getStrictOptional(NbtCompound nbt, String key, Codec<T> codec, @Nullable RegistryWrapper.WrapperLookup registry) {
		return nbt.contains(key)
			? Optional.of(DataHelper.get(nbt, key, codec, registry))
			: Optional.empty();
	}

	public static <T> Optional<T> getOptional(NbtCompound nbt, String key, Codec<T> codec) {
		return DataHelper.getOptional(nbt, key, codec, null);
	}

	public static <T> Optional<T> getOptional(NbtCompound nbt, String key, Codec<T> codec, @Nullable RegistryWrapper.WrapperLookup registry) {
		return nbt.contains(key)
			? DataHelper.baseGet(nbt, key, codec, registry)
			: Optional.empty();
	}

	public static <T> @Nullable T getOptional(NbtCompound nbt, BiFunction<NbtCompound, String, T> getter, String key) {
		return nbt.contains(key)
			? getter.apply(nbt, key)
			: null;
	}

	public static <T> void put(NbtCompound nbt, String key, Codec<T> codec, T value) {
		DataHelper.put(nbt, key, codec, value, null);
	}

	public static <T> void put(NbtCompound nbt, String key, Codec<T> codec, T value, @Nullable RegistryWrapper.WrapperLookup registry) {
		final DynamicOps<NbtElement> dynamicOps = registry != null
			? registry.getOps(NbtOps.INSTANCE)
			: RegistryOps.of(NbtOps.INSTANCE, DataHelper.STATIC_REGISTRY_LOOKUP);

		nbt.put(
			key, 
			codec
				.encodeStart(dynamicOps, value)
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
		);
	}

	public static <T> void putOptional(NbtCompound nbt, TriConsumer<NbtCompound, String, @NotNull T> setter, String key, @Nullable T value) {
		if (value != null)
			setter.accept(nbt, key, value);
	}

	public static <T> void putOptional(NbtCompound nbt, String key, Codec<T> codec, @Nullable T value) {
		DataHelper.putOptional(nbt, key, codec, Optional.ofNullable(value), null);
	}

	public static <T> void putOptional(NbtCompound nbt, String key, Codec<T> codec, @Nullable T value, @Nullable RegistryWrapper.WrapperLookup registry) {
		DataHelper.putOptional(nbt, key, codec, Optional.ofNullable(value), registry);
	}

	public static <T> void putOptional(NbtCompound nbt, String key, Codec<T> codec, Optional<T> value) {
		value.ifPresent(v -> DataHelper.put(nbt, key, codec, v, null));
	}

	public static <T> void putOptional(NbtCompound nbt, String key, Codec<T> codec, Optional<T> value, @Nullable RegistryWrapper.WrapperLookup registry) {
		value.ifPresent(v -> DataHelper.put(nbt, key, codec, v, registry));
	}

	public static <E, T extends Collection<E>> void overwrite(NbtCompound nbt, String key, Codec<T> codec, T collection) {
		DataHelper.overwrite(nbt, key, codec, collection, null);
	}

	public static <E, T extends Collection<E>> void overwrite(NbtCompound nbt, String key, Codec<T> codec, T collection, @Nullable RegistryWrapper.WrapperLookup registry) {
		if (!nbt.contains(key))
			return;

		final T newColl = DataHelper.get(nbt, key, codec, registry);

		collection.clear();
		collection.addAll(newColl);
	}

	public static <K, V, T extends Map<K, V>> void overwrite(NbtCompound nbt, String key, Codec<T> codec, T map) {
		DataHelper.overwrite(nbt, key, codec, map, null);
	}

	public static <K, V, T extends Map<K, V>> void overwrite(NbtCompound nbt, String key, Codec<T> codec, T map, @Nullable RegistryWrapper.WrapperLookup registry) {
		if (!nbt.contains(key))
			return;

		final T newMap = DataHelper.get(nbt, key, codec, registry);

		map.clear();
		map.putAll(newMap);
	}

	public static <K, V, T> void overwrite(NbtCompound nbt, String key, Codec<T> codec, DataTracker dataTracker, TrackedData<T> trackedData) {
		DataHelper.overwrite(nbt, key, codec, dataTracker, trackedData, null);
	}

	public static <K, V, T> void overwrite(NbtCompound nbt, String key, Codec<T> codec, DataTracker dataTracker, TrackedData<T> trackedData, @Nullable RegistryWrapper.WrapperLookup registry) {
		if (!nbt.contains(key))
			return;

		final T newData = DataHelper.get(nbt, key, codec, registry);

		dataTracker.set(trackedData, newData);
	}

	private static final class StaticRegistryInfoGetter implements RegistryOps.RegistryInfoGetter {
		private final Map<RegistryKey<? extends Registry<?>>, Optional<? extends RegistryOps.RegistryInfo<?>>> cache = new HashMap<>();

		@Override
		@SuppressWarnings("unchecked")
		public <T> Optional<RegistryInfo<T>> getRegistryInfo(RegistryKey<? extends Registry<? extends T>> registryRef) {
			return (Optional<RegistryInfo<T>>) cache.computeIfAbsent(
				registryRef, 
				ref -> Optional
					.ofNullable((Registry<T>) Registries.REGISTRIES.get(ClassInstanceUtil.castOrNull(ref, RegistryKey.class)))
					.map(registry -> new RegistryInfo<T>(registry.getEntryOwner(), registry.getReadOnlyWrapper(), registry.getLifecycle()))
			);
		}
	}
}