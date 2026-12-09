package io.github.xrickastley.sevenelements.interfaces;

import java.util.Set;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.text.StyleProperty;

import net.minecraft.text.Style;

/**
 * An interface giving access to {@code Style#sevenelements$setProperty()}.
 *
 * <p>This interface is not injected and is annotated with {@code @ApiStatus.Internal} as it breaks
 * the immutability of custom style properties, and is only here for serialization and
 * deserialization.
 */
@ApiStatus.Internal
public interface ISevenElementsStyle {
	default <T> Style sevenelements$setProperty(StyleProperty<T> property, @Nullable T value) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	default Set<StyleProperty<?>> sevenelements$getProperties() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}
}
