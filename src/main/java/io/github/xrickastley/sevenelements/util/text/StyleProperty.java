package io.github.xrickastley.sevenelements.util.text;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.interfaces.ISevenElementsStyle;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.codecs.FieldDispatchCodec;

import net.minecraft.text.Style;
import net.minecraft.util.Identifier;

public class StyleProperty<T> {
	private static final Map<Identifier, StyleProperty<?>> KEYS = new ConcurrentHashMap<>();

	private final Identifier id;
	private final Codec<T> codec;
	private final @Nullable T defaultValue;

	private StyleProperty(Identifier id, Codec<T> codec, @Nullable T defaultValue) {
		if (StyleProperty.KEYS.containsKey(id))
			throw new IllegalArgumentException("The id '" + id + "' has already been registered!");

		this.id = id;
		this.codec = codec;
		this.defaultValue = defaultValue;

		StyleProperty.KEYS.put(id, this);
	}

	@ApiStatus.Internal
	public static Set<Identifier> getRegisteredProperties() {
		return Set.copyOf(StyleProperty.KEYS.keySet());
	}

	@ApiStatus.Internal
	public static StyleProperty<?> getProperty(Identifier id) {
		return StyleProperty.KEYS.get(id);
	}

	/**
	 * Creates a new style property key.
	 * @param <T> The type of the data held by this key.
	 * @param id The unique id of this key.
	 * @param codec The codec used to serialize the data held by this key.
	 */
	public static <T> StyleProperty<T> create(Identifier id, Codec<T> codec) {
		return new StyleProperty<T>(id, codec, null);
	}

	/**
	 * Creates a new style property key with a default value.
	 * @param <T> The type of the data held by this key.
	 * @param id The unique id of this key.
	 * @param codec The codec used to serialize the data held by this key.
	 * @param defaultValue The default value of this key.
	 */
	public static <T> StyleProperty<T> createDefaulted(Identifier id, Codec<T> codec, T defaultValue) {
		return new StyleProperty<T>(id, codec, defaultValue);
	}

	@ApiStatus.Internal
	public static MapCodec<Style> createStyleCodec(MapCodec<Style> base) {
		return FieldDispatchCodec.withBase(
			base,
			() -> StyleProperty.KEYS.values()
				.stream()
				.map(StyleProperty::createDispatchField)
				.collect(Collectors.toList())
		);
	}

	public Identifier getId() {
		return this.id;
	}

	public Codec<T> getCodec() {
		return this.codec;
	}

	public @Nullable T getDefaultValue() {
		return this.defaultValue;
	}

	public @Nullable T getValue(T currentValue) {
		return JavaScriptUtil.nullishCoalesing(currentValue, this.defaultValue);
	}

	private FieldDispatchCodec.Field<Style, Optional<T>> createDispatchField() {
		return new FieldDispatchCodec.Field<>(
			this.codec.optionalFieldOf(this.id.toString()),
			style -> Optional.ofNullable(style.getProperty(this)),
			(style, property) -> ((ISevenElementsStyle)(Object) style).sevenelements$setProperty(this, property.orElse(this.defaultValue))
		);
	}
}
