package io.github.xrickastley.sevenelements.util.serialization.parser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;

import io.github.xrickastley.sevenelements.util.serialization.DataException;

public final class JsonParser implements DynamicParser<JsonElement> {
	public static final JsonParser INSTANCE = new JsonParser();

	private JsonParser() {}

	@Override
	public boolean contains(JsonElement input, JsonElement key) {
		if (!(input instanceof final JsonObject compound))
			throw new DataException("Not a map " + input);

		return compound.has(key.getAsString());
	}

	@Override
	public DataResult<JsonElement> get(JsonElement input, JsonElement key) {
		if (!(input instanceof final JsonObject compound))
			return DataResult.error(() -> "Not a map " + input);

		return compound.has(key.getAsString())
			? DataResult.success(compound.get(key.getAsString()))
			: DataResult.error(() -> "No element " + key + " in the map " + input);
	}

	@Override
	public void set(JsonElement input, JsonElement key, JsonElement value) {
		if (!(input instanceof final JsonObject compound))
			throw new DataException("Not a map " + input);

		compound.add(key.getAsString(), value);
	}

	@Override
	public void remove(JsonElement input, JsonElement key) {
		if (!(input instanceof final JsonObject compound))
			throw new DataException("Not a map " + input);

		compound.remove(key.getAsString());
	}

	@Override
	public boolean isEmpty(JsonElement input) {
		if (!(input instanceof final JsonArray array))
			throw new DataException("Not a list " + input);

		return array.isEmpty();
	}

	@Override
	public void addElement(JsonElement input, JsonElement value) {
		if (!(input instanceof final JsonArray list))
			throw new DataException("Not a list " + input);

		list.add(value);
	}
}
