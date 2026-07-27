package io.github.xrickastley.sevenelements.interfaces;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.text.StyleProperty;

import net.minecraft.text.Style;

/**
 * A general purpose extension of {@link Style}, allowing for the addition of extra Style
 * properties.
 */
public interface SevenElementsStyle {
	/**
	 * A specialized method for {@code StyleProperty} instances that hold a boolean value. 
	 * {@return if the provided {@code property} is {@code true}}
	 * 
	 * <p>This is the custom version of the {@code Style#is<>()} methods for {@code StyleProperty}
	 * instances.
	 * 
	 * @param property The property to check for.
	 */
	default boolean is(StyleProperty<Boolean> property) {
		return this.getProperty(property) == Boolean.TRUE;
	}

	/**
	 * {@return the value of the provided {@code property}}
	 * 
	 * <p>This is the custom version of the {@code Style#get<>()} methods for {@code StyleProperty}
	 * instances.
	 * 
	 * @param <T> The type of the property.
	 * @param property The property to get.
	 */
	default <T> @Nullable T getProperty(StyleProperty<T> property) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	/**
	 * {@return a new style with the provided {@code property} set to the provided {@code value}
	 * and all other attributes of this style}
	 * 
	 * <p>This is the custom version of the {@code Style#with<>()} methods for 
	 * {@code StyleProperty} instances.
	 * 
	 * @param <T> The type of the property.
	 * @param property The property to set.
	 * @param value The value to set to the property.
	 */
	default <T> Style withProperty(StyleProperty<T> property, @Nullable T value) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}
}
