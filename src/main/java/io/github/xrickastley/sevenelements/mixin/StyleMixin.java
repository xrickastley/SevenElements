package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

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

@Mixin(value = Style.class, priority = Integer.MIN_VALUE)
public class StyleMixin implements SevenElementsStyle, ISevenElementsStyle {
	@Shadow
	public static @Final Style EMPTY;

	@Shadow
	@Final @Nullable TextColor color;
	@Shadow
	@Final @Nullable Boolean bold;
	@Shadow
	@Final @Nullable Boolean italic;
	@Shadow
	@Final @Nullable Boolean underlined;
	@Shadow
	@Final @Nullable Boolean strikethrough;
	@Shadow
	@Final @Nullable Boolean obfuscated;
	@Shadow
	@Final @Nullable ClickEvent clickEvent;
	@Shadow
	@Final @Nullable HoverEvent hoverEvent;
	@Shadow
	@Final @Nullable String insertion;
	@Shadow
	@Final @Nullable Identifier font;

	@Unique
	private Map<StyleProperty<?>, Object> sevenelements$properties;

	public StyleMixin(
		@Nullable TextColor color,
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


	@WrapOperation(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;create(Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;",
			remap = false
		)
	)
	// technically a redirect but given its applied first by Integer.MIN_VALUE AND it returns the Codec, might as well
	private static Codec<Style> injectWrappedCodec(Function<RecordCodecBuilder.Instance<Style>, ? extends App<RecordCodecBuilder.Mu<Style>, Style>> builder, Operation<Codec<Style>> original) {
		return StyleProperty.createStyleCodec(RecordCodecBuilder.mapCodec(builder)).codec();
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
			target = "(Lnet/minecraft/text/TextColor;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;Lnet/minecraft/text/ClickEvent;Lnet/minecraft/text/HoverEvent;Ljava/lang/String;Lnet/minecraft/util/Identifier;)Lnet/minecraft/text/Style;"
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
			: new StyleMixin(this.color, this.bold, this.italic, this.underlined, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font)
				.sevenelements$fillProperties(this.sevenelements$properties)
				.sevenelements$setProperty(property, value);
	}

	@Unique
	@Override
	public final <T> Style sevenelements$setProperty(StyleProperty<T> property, @Nullable T value) {
		this.sevenelements$createProperties();
		this.sevenelements$properties.put(ClassInstanceUtil.cast(property), value);

		return (Style)(Object) this;
	}

	@Override
	public Set<StyleProperty<?>> sevenelements$getProperties() {
		return this.sevenelements$properties == null
			? Set.of()
			: Set.copyOf(this.sevenelements$properties.keySet());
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
