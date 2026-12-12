package io.github.xrickastley.sevenelements.util.serialization;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;

import io.github.xrickastley.sevenelements.util.serialization.parser.DynamicParser;
import io.github.xrickastley.sevenelements.util.serialization.parser.JsonParser;
import io.github.xrickastley.sevenelements.util.serialization.parser.NbtParser;

import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

public class SerializationContext<T> {
	public static final SerializationContext<Tag> NBT = new SerializationContext<>(NbtOps.INSTANCE, NbtParser.INSTANCE);
	public static final SerializationContext<JsonElement> JSON = new SerializationContext<>(JsonOps.INSTANCE, JsonParser.INSTANCE);

	final DynamicOps<T> ops;
	final DynamicParser<T> parser;

	public SerializationContext(final DynamicOps<T> ops, final DynamicParser<T> parser) {
		this.ops = ops;
		this.parser = parser;
	}
}
