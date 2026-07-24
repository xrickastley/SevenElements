package io.github.xrickastley.sevenelements.util;

import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.util.codecs.DefaultedKeyDispatchCodec;

import net.minecraft.text.Style;

/**
 * A custom registry for {@code Style} objects.
 * 
 * <p>This allows custom {@code Style} implementations like {@link SevenElementsStyle} to work, 
 * while keeping parity with how style is decoded via {@link DefaultedKeyDispatchCodec}.
 * 
 * <p>Unfortunately, encoding the standard {@code Style} object will add a 
 * {@code type: "minecraft"} key to it, which is optional anyways.
 */
public class StyleRegistry {
	public static final Map<String, StyleEntry<?>> KEY_TO_ENTRY_REGISTRY = new HashMap<>();
	public static final Map<Class<? extends Style>, String> CLASS_TO_KEY_REGISTRY = new HashMap<>();

	public static <S extends Style> void register(String key, Class<S> styleClass, MapCodec<S> mapCodec) {
		if (StyleRegistry.KEY_TO_ENTRY_REGISTRY.containsKey(key))
			throw new IllegalArgumentException("The key '" + key + "' has already been registered!");

		if (StyleRegistry.CLASS_TO_KEY_REGISTRY.containsKey(styleClass))
			throw new IllegalArgumentException("The style class '" + styleClass.getSimpleName() + "' has already been registered to key '" + StyleRegistry.CLASS_TO_KEY_REGISTRY.get(styleClass) + "'!");

		final StyleEntry<S> entry = new StyleEntry<>(styleClass, mapCodec);

		StyleRegistry.KEY_TO_ENTRY_REGISTRY.put(key, entry);
		StyleRegistry.CLASS_TO_KEY_REGISTRY.put(styleClass, key);
	}

	public static MapCodec<Style> createCodec(MapCodec<Style> original) {
		return DefaultedKeyDispatchCodec.defaultedDispatch(
			"seven-elements:style_registry/type",
			Codec.STRING,
			Functions.compose(Style::getClass, StyleRegistry.CLASS_TO_KEY_REGISTRY::get),
			Functions.compose(StyleRegistry.KEY_TO_ENTRY_REGISTRY::get, StyleEntry::mapCodec),
			original
		);
	}

	private static final record StyleEntry<S extends Style>(Class<S> styleClass, MapCodec<S> mapCodec) {}

	static {
		StyleRegistry.register(SevenElements.MOD_ID, SevenElementsStyle.class, SevenElementsStyle.Codecs.MAP_CODEC);
	}
}
