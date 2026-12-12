package io.github.xrickastley.sevenelements.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.util.functions.TriConsumer;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.RegistryOps.RegistryInfo;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

public final class DataHelper {
	/**
	 * A registry info getter instance for static registries.
	 *
	 * <p>Use this along with {@link RegistryOps#of} to create a dynamic ops instance that can
	 * serialize and deserialize entries of static registries.
	 */
	public static final RegistryInfoLookup STATIC_REGISTRY_LOOKUP = new StaticRegistryInfoGetter();

	private static final Logger LOGGER = SevenElements.sublogger();

	private DataHelper() {}

	private static <T> Optional<T> baseGet(CompoundTag nbt, String key, Codec<T> codec, @Nullable HolderLookup.Provider registry) {
		final DynamicOps<Tag> dynamicOps = registry != null
			? registry.createSerializationContext(NbtOps.INSTANCE)
			: RegistryOps.create(NbtOps.INSTANCE, DataHelper.STATIC_REGISTRY_LOOKUP);

		return codec
			.parse(dynamicOps, nbt.get(key))
			.resultOrPartial(LOGGER::error);
	}

	public static <T> T get(CompoundTag nbt, String key, Codec<T> codec) {
		return DataHelper.get(nbt, key, codec, null);
	}

	public static <T> T get(CompoundTag nbt, String key, Codec<T> codec, @Nullable HolderLookup.Provider registry) {
		return DataHelper
			.baseGet(nbt, key, codec, registry)
			.orElseThrow(() -> new NbtException("Expected valid value for required field: " + key));
	}

	public static <T> Optional<T> getStrictOptional(CompoundTag nbt, String key, Codec<T> codec) {
		return DataHelper.getStrictOptional(nbt, key, codec, null);
	}

	public static <T> Optional<T> getStrictOptional(CompoundTag nbt, String key, Codec<T> codec, @Nullable HolderLookup.Provider registry) {
		return nbt.contains(key)
			? Optional.of(DataHelper.get(nbt, key, codec, registry))
			: Optional.empty();
	}

	public static <T> Optional<T> getOptional(CompoundTag nbt, String key, Codec<T> codec) {
		return DataHelper.getOptional(nbt, key, codec, null);
	}

	public static <T> Optional<T> getOptional(CompoundTag nbt, String key, Codec<T> codec, @Nullable HolderLookup.Provider registry) {
		return nbt.contains(key)
			? DataHelper.baseGet(nbt, key, codec, registry)
			: Optional.empty();
	}

	public static <T> @Nullable T getOptional(CompoundTag nbt, BiFunction<CompoundTag, String, T> getter, String key) {
		return nbt.contains(key)
			? getter.apply(nbt, key)
			: null;
	}

	public static <T> void put(CompoundTag nbt, String key, Codec<T> codec, T value) {
		DataHelper.put(nbt, key, codec, value, null);
	}

	public static <T> void put(CompoundTag nbt, String key, Codec<T> codec, T value, @Nullable HolderLookup.Provider registry) {
		final DynamicOps<Tag> dynamicOps = registry != null
			? registry.createSerializationContext(NbtOps.INSTANCE)
			: RegistryOps.create(NbtOps.INSTANCE, DataHelper.STATIC_REGISTRY_LOOKUP);

		nbt.put(
			key,
			codec
				.encodeStart(dynamicOps, value)
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
		);
	}

	public static <T> void putOptional(CompoundTag nbt, TriConsumer<CompoundTag, String, @NotNull T> setter, String key, @Nullable T value) {
		if (value != null)
			setter.accept(nbt, key, value);
	}

	public static <T> void putOptional(CompoundTag nbt, String key, Codec<T> codec, @Nullable T value) {
		DataHelper.putOptional(nbt, key, codec, Optional.ofNullable(value), null);
	}

	public static <T> void putOptional(CompoundTag nbt, String key, Codec<T> codec, @Nullable T value, @Nullable HolderLookup.Provider registry) {
		DataHelper.putOptional(nbt, key, codec, Optional.ofNullable(value), registry);
	}

	public static <T> void putOptional(CompoundTag nbt, String key, Codec<T> codec, Optional<T> value) {
		value.ifPresent(v -> DataHelper.put(nbt, key, codec, v, null));
	}

	public static <T> void putOptional(CompoundTag nbt, String key, Codec<T> codec, Optional<T> value, @Nullable HolderLookup.Provider registry) {
		value.ifPresent(v -> DataHelper.put(nbt, key, codec, v, registry));
	}

	public static <E, T extends Collection<E>> void overwrite(CompoundTag nbt, String key, Codec<T> codec, T collection) {
		DataHelper.overwrite(nbt, key, codec, collection, null);
	}

	public static <E, T extends Collection<E>> void overwrite(CompoundTag nbt, String key, Codec<T> codec, T collection, @Nullable HolderLookup.Provider registry) {
		if (!nbt.contains(key))
			return;

		final T newColl = DataHelper.get(nbt, key, codec, registry);

		collection.clear();
		collection.addAll(newColl);
	}

	public static <K, V, T extends Map<K, V>> void overwrite(CompoundTag nbt, String key, Codec<T> codec, T map) {
		DataHelper.overwrite(nbt, key, codec, map, null);
	}

	public static <K, V, T extends Map<K, V>> void overwrite(CompoundTag nbt, String key, Codec<T> codec, T map, @Nullable HolderLookup.Provider registry) {
		if (!nbt.contains(key))
			return;

		final T newMap = DataHelper.get(nbt, key, codec, registry);

		map.clear();
		map.putAll(newMap);
	}

	public static <K, V, T> void overwrite(CompoundTag nbt, String key, Codec<T> codec, SynchedEntityData dataTracker, EntityDataAccessor<T> trackedData) {
		DataHelper.overwrite(nbt, key, codec, dataTracker, trackedData, null);
	}

	public static <K, V, T> void overwrite(CompoundTag nbt, String key, Codec<T> codec, SynchedEntityData dataTracker, EntityDataAccessor<T> trackedData, @Nullable HolderLookup.Provider registry) {
		if (!nbt.contains(key))
			return;

		final T newData = DataHelper.get(nbt, key, codec, registry);

		dataTracker.set(trackedData, newData);
	}

	private static final class StaticRegistryInfoGetter implements RegistryOps.RegistryInfoLookup {
		private final Map<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryOps.RegistryInfo<?>>> cache = new HashMap<>();

		@Override
		@SuppressWarnings("unchecked")
		public <T> Optional<RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryRef) {
			return (Optional<RegistryInfo<T>>) cache.computeIfAbsent(
				registryRef,
				ref -> Optional
					.ofNullable((Registry<T>) BuiltInRegistries.REGISTRY.getValue(ClassInstanceUtil.castOrNull(ref, ResourceKey.class)))
					.map(registry -> new RegistryInfo<T>(registry, BuiltInRegistries.acquireBootstrapRegistrationLookup(registry), registry.registryLifecycle()))
			);
		}
	}
}
