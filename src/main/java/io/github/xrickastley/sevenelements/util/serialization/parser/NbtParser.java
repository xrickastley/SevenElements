package io.github.xrickastley.sevenelements.util.serialization.parser;

import com.mojang.serialization.DataResult;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.serialization.DataException;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

public final class NbtParser implements DynamicParser<NbtElement> {
	public static final NbtParser INSTANCE = new NbtParser();

	private NbtParser() {}

	@Override
	public boolean contains(NbtElement input, NbtElement key) {
		if (!(input instanceof final NbtCompound compound))
			throw new DataException("Not a map " + input);

		return key.asString()
			.map(compound::contains)
			.orElse(false);
	}

	@Override
	public DataResult<NbtElement> get(NbtElement input, NbtElement key) {
		if (!(input instanceof final NbtCompound compound))
			return DataResult.error(() -> "Not a map " + input);

		final @Nullable String nbtKey = key.asString().orElse(null);

		return nbtKey != null
			? DataResult.error(() -> key + " is not a valid NBT string")
			: compound.contains(nbtKey)
				? DataResult.success(compound.get(nbtKey))
				: DataResult.error(() -> "No element " + key + " in the map " + input);
	}

	@Override
	public void set(NbtElement input, NbtElement key, NbtElement value) {
		if (!(input instanceof final NbtCompound compound))
			throw new DataException("Not a map " + input);

		compound.put(key.asString().get(), value);
	}

	@Override
	public void remove(NbtElement input, NbtElement key) {
		if (!(input instanceof final NbtCompound compound))
			throw new DataException("Not a map " + input);

		compound.remove(key.asString().get());
	}

	@Override
	public boolean isEmpty(NbtElement input) {
		if (!(input instanceof final NbtList list))
			throw new DataException("Not a list " + input);

		return list.isEmpty();
	}

	@Override
	public void addElement(NbtElement input, NbtElement value) {
		if (!(input instanceof final NbtList list))
			throw new DataException("Not a list " + input);

		list.add(value);
	}
}
