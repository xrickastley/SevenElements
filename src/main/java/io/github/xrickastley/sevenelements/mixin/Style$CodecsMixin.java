package io.github.xrickastley.sevenelements.mixin;

import com.mojang.serialization.MapCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.xrickastley.sevenelements.util.StyleRegistry;

import net.minecraft.text.Style;
import net.minecraft.util.Identifier;

@Mixin(Style.Codecs.class)
public class Style$CodecsMixin {
	@ModifyExpressionValue(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;mapCodec(Ljava/util/function/Function;)Lcom/mojang/serialization/MapCodec;",
			remap = false
		)
	)
	private static MapCodec<Style> injectStyleRegistryCodec(MapCodec<Style> original) {
		StyleRegistry.register(Identifier.DEFAULT_NAMESPACE, Style.class, original);

		return StyleRegistry.createCodec(original);
	}
}
