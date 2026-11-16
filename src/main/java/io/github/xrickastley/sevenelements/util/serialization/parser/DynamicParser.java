package io.github.xrickastley.sevenelements.util.serialization.parser;

import com.mojang.serialization.DataResult;

import io.github.xrickastley.sevenelements.util.serialization.DataSerializer;

/**
 * An adapter for parsing different data formats supporting sequential (array) and map-like 
 * (key-value) structures.
 * 
 * <p>This interface allows {@link DataSerializer} to read and write to various serialization formats
 * without knowing the specific format being used.
 * 
 * @param <T> The base type this interface parses.
 */
public interface DynamicParser<T> {
	/**
	 * {@return whether or not the specified {@code key} exists in {@code input}}
	 * @param input The serialized value.
	 * @param key The key to check for.
	 */
	public boolean contains(T input, T key);

	/**
	 * {@return a {@link DataResult} representing the value associated with {@code key} in 
	 * {@code input}}
	 * @param input The serialized value.
	 * @param key The key to retreive.
	 */
	public DataResult<T> get(T input, T key);

	/**
	 * Set {@code key} in {@code input} to be associated with {@code value}.
	 * @param input The serialized value.
	 * @param key The key to set.
	 * @param value The value to associate with the key.
	 */
	public void set(T input, T key, T value);

	/**
	 * Removes {@code key} and its associated {@code value} from {@code input}.
	 * @param input The serialized value.
	 * @param key The key to set.
	 */
	public void remove(T input, T key);

	public boolean isEmpty(T input);

	public void addElement(T input, T value);
}
