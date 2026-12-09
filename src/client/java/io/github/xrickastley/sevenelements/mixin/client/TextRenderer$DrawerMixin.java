package io.github.xrickastley.sevenelements.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.xrickastley.sevenelements.util.text.StyleProperties;

import net.minecraft.client.font.GlyphRenderer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.Style;

@Mixin(targets = "net.minecraft.client.font.TextRenderer$Drawer")
public class TextRenderer$DrawerMixin {
	@Shadow
	@Final
	private float brightnessMultiplier;
	@Unique
	private @Nullable Style style;

	@Inject(
		method = "accept",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/font/TextRenderer;drawGlyph(Lnet/minecraft/client/font/GlyphRenderer;ZZFFFLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;FFFFI)V"
		)
	)
	private void writeDataToFields(int i, Style style, int j, CallbackInfoReturnable<Boolean> cir) {
		this.style = style;
	}

	@WrapOperation(
		method = "accept",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/font/TextRenderer;drawGlyph(Lnet/minecraft/client/font/GlyphRenderer;ZZFFFLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;FFFFI)V"
		)
	)
	private void redirectToSevenElementsDraw(TextRenderer instance, GlyphRenderer glyphRenderer, boolean bold, boolean italic, float weight, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, float red, float green, float blue, float alpha, int light, Operation<Void> original) {
		if (style != null && style.getProperty(StyleProperties.GRADIENT_COLOR) != null)
			instance.sevenelements$drawGlyph(glyphRenderer, bold, italic, weight, x, y, matrix, vertexConsumer, red, green, blue, alpha, style.getProperty(StyleProperties.GRADIENT_COLOR), this.brightnessMultiplier, light);
		else
			original.call(instance, glyphRenderer, bold, italic, weight, x, y, matrix, vertexConsumer, red, green, blue, alpha, light);

		this.style = null;
	}
}
