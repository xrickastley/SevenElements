package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.MapCodec;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import io.github.xrickastley.sevenelements.util.text.StyleProperty;

import net.minecraft.network.chat.Style;

@Mixin(Style.Serializer.class)
public class Style$SerializerMixin {
	@ModifyExpressionValue(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;mapCodec(Ljava/util/function/Function;)Lcom/mojang/serialization/MapCodec;",
			remap = false
		)
	)
	private static MapCodec<Style> injectWrappedCodec(MapCodec<Style> original) {
		return StyleProperty.createStyleCodec(original);
	}
}
