package io.github.xrickastley.sevenelements.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.JsonOps;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import io.github.xrickastley.sevenelements.interfaces.ISevenElementsStyle;
import io.github.xrickastley.sevenelements.util.text.StyleProperty;

import net.minecraft.text.Style;

@Mixin(Style.Serializer.class)
public class Style$SerializerMixin {
	@ModifyReturnValue(
		method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/text/Style;",
		at = @At(
			value = "RETURN",
			ordinal = 1
		)
	)
	private Style deserializeProperties(Style original, @Local JsonObject jsonObject) {
		StyleProperty.getRegisteredProperties()
			.stream()
			.filter(id -> jsonObject.has(id.toString()))
			.forEach(id -> this.sevenelements$addProperty(jsonObject, original, StyleProperty.getProperty(id)));

		return original;
	}

	@ModifyReturnValue(
		method = "serialize(Lnet/minecraft/text/Style;Ljava/lang/reflect/Type;Lcom/google/gson/JsonSerializationContext;)Lcom/google/gson/JsonElement;",
		at = @At("RETURN")
	)
	private JsonElement serializeProperties(JsonElement original, @Local(argsOnly = true) Style style) {
		if (!(original instanceof final JsonObject object))
			return original;

		((ISevenElementsStyle) style).sevenelements$getProperties()
			.stream()
			.forEach(property -> this.sevenelements$serializeProperty(object, style, property));

		return original;
	}

	@Unique
	private <T> void sevenelements$addProperty(JsonObject object, Style style, StyleProperty<T> property) {
		((ISevenElementsStyle) style).sevenelements$setProperty(
			property,
			property.getCodec()
				.parse(JsonOps.COMPRESSED, object.get(property.getId().toString()))
				.result()
				.orElseThrow()
		);
	}

	@Unique
	private <T> void sevenelements$serializeProperty(JsonObject object, Style style, StyleProperty<T> property) {
		object.add(
			property.getId().toString(),
			property.getCodec()
				.encodeStart(JsonOps.COMPRESSED, style.getProperty(property))
				.result()
				.orElseThrow()
		);
	}
}
