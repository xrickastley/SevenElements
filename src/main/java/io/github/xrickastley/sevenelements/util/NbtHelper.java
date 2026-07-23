package io.github.xrickastley.sevenelements.util;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import io.github.xrickastley.sevenelements.SevenElements;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;

public final class NbtHelper {
	private static final Logger LOGGER = SevenElements.sublogger();

	private NbtHelper() {}

	public static <T> T get(NbtCompound nbt, String key, Codec<T> codec) {
		return NbtHelper.get(nbt, key, codec, null);
	}

	public static <T> T get(NbtCompound nbt, String key, Codec<T> codec, @Nullable RegistryWrapper.WrapperLookup registry) {
		final DynamicOps<NbtElement> dynamicOps = registry != null
			? registry.getOps(NbtOps.INSTANCE)
			: NbtOps.INSTANCE;

		return codec
			.parse(dynamicOps, nbt.get(key))
			.resultOrPartial(LOGGER::error)
			.orElseThrow(() -> new NbtException("Expected valid value for required field: " + key));
	}

	public static <T> Optional<T> getOptional(NbtCompound nbt, String key, Codec<T> codec) {
		return NbtHelper.getOptional(nbt, key, codec, null);
	}

	public static <T> Optional<T> getOptional(NbtCompound nbt, String key, Codec<T> codec, @Nullable RegistryWrapper.WrapperLookup registry) {
		return nbt.contains(key)
			? Optional.of(NbtHelper.get(nbt, key, codec, registry))
			: Optional.empty();
	}

	public static <T> void put(NbtCompound nbt, String key, Codec<T> codec, T value) {
		NbtHelper.put(nbt, key, codec, value, null);
	}

	public static <T> void put(NbtCompound nbt, String key, Codec<T> codec, T value, @Nullable RegistryWrapper.WrapperLookup registry) {
		final DynamicOps<NbtElement> dynamicOps = registry != null
			? registry.getOps(NbtOps.INSTANCE)
			: NbtOps.INSTANCE;

		nbt.put(
			key, 
			codec
				.encodeStart(dynamicOps, value)
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
		);
	}

	public static <T> void putOptional(NbtCompound nbt, String key, Codec<T> codec, Optional<T> value) {
		NbtHelper.putOptional(nbt, key, codec, value, null);
	}

	public static <T> void putOptional(NbtCompound nbt, String key, Codec<T> codec, Optional<T> value, @Nullable RegistryWrapper.WrapperLookup registry) {
		value.ifPresent(v -> NbtHelper.put(nbt, key, codec, v, registry));
	}
}