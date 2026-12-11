package io.github.xrickastley.sevenelements.util.text;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.network.chat.TextColor;

public final class StyleProperties {
	public static final StyleProperty<TextColor> GRADIENT_COLOR = StyleProperty.create(SevenElements.identifier("gradient_color"), TextColor.CODEC);
}
