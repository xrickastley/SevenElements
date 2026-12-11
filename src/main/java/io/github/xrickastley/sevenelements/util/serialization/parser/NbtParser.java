package io.github.xrickastley.sevenelements.util.serialization.parser;

import com.mojang.serialization.DataResult;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.serialization.DataException;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class NbtParser implements DynamicParser<Tag> {
	public static final NbtParser INSTANCE = new NbtParser();

	private NbtParser() {}

	@Override
	public boolean contains(Tag input, Tag key) {
		if (!(input instanceof final CompoundTag compound))
			throw new DataException("Not a map " + input);

		return key.asString()
			.map(compound::contains)
			.orElse(false);
	}

	@Override
	public DataResult<Tag> get(Tag input, Tag key) {
		if (!(input instanceof final CompoundTag compound))
			return DataResult.error(() -> "Not a map " + input);

		final @Nullable String nbtKey = key.asString().orElse(null);

		return nbtKey != null
			? DataResult.error(() -> key + " is not a valid NBT string")
			: compound.contains(nbtKey)
				? DataResult.success(compound.get(nbtKey))
				: DataResult.error(() -> "No element " + key + " in the map " + input);
	}

	@Override
	public void set(Tag input, Tag key, Tag value) {
		if (!(input instanceof final CompoundTag compound))
			throw new DataException("Not a map " + input);

		compound.put(key.asString().get(), value);
	}

	@Override
	public void remove(Tag input, Tag key) {
		if (!(input instanceof final CompoundTag compound))
			throw new DataException("Not a map " + input);

		compound.remove(key.asString().get());
	}

	@Override
	public boolean isEmpty(Tag input) {
		if (!(input instanceof final ListTag list))
			throw new DataException("Not a list " + input);

		return list.isEmpty();
	}

	@Override
	public void addElement(Tag input, Tag value) {
		if (!(input instanceof final ListTag list))
			throw new DataException("Not a list " + input);

		list.add(value);
	}
}
