package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.xrickastley.sevenelements.interfaces.ISevenElementsStyle;
import io.github.xrickastley.sevenelements.interfaces.SevenElementsStyle;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.text.StyleProperty;

import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.Identifier;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

@Mixin(Style.class)
public class StyleMixin implements SevenElementsStyle, ISevenElementsStyle {
	@Shadow
	public static @Final Style EMPTY;

	@Shadow
	public @Final @Nullable TextColor color;
	@Shadow
	private @Final @Nullable Integer shadowColor;
	@Shadow
	public @Final @Nullable Boolean bold;
	@Shadow
	public @Final @Nullable Boolean italic;
	@Shadow
	public @Final @Nullable Boolean underlined;
	@Shadow
	public @Final @Nullable Boolean strikethrough;
	@Shadow
	public @Final @Nullable Boolean obfuscated;
	@Shadow
	public @Final @Nullable ClickEvent clickEvent;
	@Shadow
	public @Final @Nullable HoverEvent hoverEvent;
	@Shadow
	public @Final @Nullable String insertion;
	@Shadow
	public @Final @Nullable Identifier font;

	@Unique
	private Map<StyleProperty<?>, Object> sevenelements$properties;

	public StyleMixin(
		@Nullable TextColor color,
		@Nullable Integer shadowColor,
		@Nullable Boolean bold,
		@Nullable Boolean italic,
		@Nullable Boolean underlined,
		@Nullable Boolean strikethrough,
		@Nullable Boolean obfuscated,
		@Nullable ClickEvent clickEvent,
		@Nullable HoverEvent hoverEvent,
		@Nullable String insertion,
		@Nullable Identifier font
	) {
		throw new AssertionError();
	}

	@Shadow
	private static <T> Style with(Style newStyle, @Nullable T oldAttribute, @Nullable T newAttribute) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Inject(
		method = "toString",
		at = @At(
			value = "INVOKE",
			target = "Ljava/lang/StringBuilder;append(Ljava/lang/String;)Ljava/lang/StringBuilder;"
		)
	)
	private void includePropertiesInToString(CallbackInfoReturnable<String> cir, @Local StringBuilder stringBuilder) {
		ClassInstanceUtil
			.computeIfAbsent(this.sevenelements$properties, Reference2ObjectOpenHashMap::new)
			.forEach((property, value) -> {
				if (value == null) return;

				stringBuilder.append(",");
				if (value instanceof final Boolean bool) {
					if (!bool)
						stringBuilder.append("!");

					stringBuilder.append(property.toString());
				} else {
					stringBuilder.append(property.toString());
					stringBuilder.append('=');
					stringBuilder.append(value);
				}
			});
	}

	@ModifyReturnValue(
		method = "equals",
		at = @At(
			value = "RETURN",
			ordinal = 1
		)
	)
	private boolean includePropertiesInEquals(boolean original, @Local(argsOnly = true) Object o) {
		return o instanceof final StyleMixin style
			? Objects.equals(this.sevenelements$properties, style.sevenelements$properties) && original
			: original;
	}

	@WrapOperation(
		method = "hashCode",
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/Objects;hash([Ljava/lang/Object;)I"
		)
	)
	private int includePropertiesInHashCode(Object[] values, Operation<Integer> original) {
		this.sevenelements$createProperties();

		return original.call(new Object[] { ArrayUtils.add(values, this.sevenelements$properties) });
	}

	@ModifyExpressionValue(
		method = {
			"withColor(Lnet/minecraft/text/TextColor;)Lnet/minecraft/text/Style;",
			"withBold",
			"withItalic",
			"withUnderline",
			"withStrikethrough",
			"withObfuscated",
			"withClickEvent",
			"withHoverEvent",
			"withInsertion",
			"withFont",
			"withFormatting(Lnet/minecraft/util/Formatting;)Lnet/minecraft/text/Style;",
			"withExclusiveFormatting",
			"withFormatting([Lnet/minecraft/util/Formatting;)Lnet/minecraft/text/Style;",
			"withParent"
		},
		at = @At(
			value = "NEW",
			target = "(Lnet/minecraft/text/TextColor;Ljava/lang/Integer;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;Lnet/minecraft/text/ClickEvent;Lnet/minecraft/text/HoverEvent;Ljava/lang/String;Lnet/minecraft/util/Identifier;)Lnet/minecraft/text/Style;"
		)
	)
	private Style applyProperties(Style style) {
		((StyleMixin)(Object) style).sevenelements$fillProperties(this.sevenelements$properties);

		return style;
	}

	@Unique
	@Override
	public boolean is(StyleProperty<Boolean> property) {
		return SevenElementsStyle.super.is(property);
	}

	@Unique
	@Override
	@SuppressWarnings("unchecked")
	public final <T> @Nullable T getProperty(StyleProperty<T> property) {
		return this.sevenelements$properties == null
			? null
			: Optional
				.ofNullable((T) this.sevenelements$properties.get(property))
				.orElse(property.getDefaultValue());
	}

	@Unique
	@Override
	public final <T> Style withProperty(StyleProperty<T> property, @Nullable T value) {
		return Objects.equals(this.getProperty(property), value)
			? (Style)(Object) this
			: with(
				new StyleMixin(this.color, this.shadowColor, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font)
					.sevenelements$fillProperties(this.sevenelements$properties)
					.sevenelements$setProperty(property, value),
				this.color,
				color
			);
	}

	@Unique
	@Override
	public final <T> Style sevenelements$setProperty(StyleProperty<T> property, @Nullable T value) {
		this.sevenelements$createProperties();
		this.sevenelements$properties.put(ClassInstanceUtil.cast(property), value);

		return (Style)(Object) this;
	}

	@Unique
	private final ISevenElementsStyle sevenelements$fillProperties(Map<StyleProperty<?>, Object> properties) {
		if (properties == null)
			return this;

		this.sevenelements$createProperties();
		this.sevenelements$properties.putAll(properties);

		return this;
	}

	private final void sevenelements$createProperties() {
		this.sevenelements$properties = ClassInstanceUtil.computeIfAbsent(this.sevenelements$properties, Reference2ObjectOpenHashMap::new);
	}
}
