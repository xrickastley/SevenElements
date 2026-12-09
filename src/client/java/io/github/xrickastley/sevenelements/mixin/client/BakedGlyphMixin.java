package io.github.xrickastley.sevenelements.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import io.github.xrickastley.sevenelements.util.text.StyleProperties;

import net.minecraft.client.font.BakedGlyph;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.math.ColorHelper;

@Mixin(BakedGlyph.class)
public class BakedGlyphMixin {
	@Shadow
	private @Final float minX;

	@Shadow
	private @Final float maxX;

	@Shadow
	private @Final float minY;

	@Shadow
	private @Final float maxY;

	@Shadow
	private @Final float minU;

	@Shadow
	private @Final float maxU;

	@Shadow
	private @Final float maxV;

	@Shadow
	private @Final float minV;

	@WrapOperation(
		method = "draw(Lnet/minecraft/client/font/BakedGlyph$DrawnGlyph;Lorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;I)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/font/BakedGlyph;draw(ZFFLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;IZI)V"
		)
	)
	public void redirectStylesWithGradientColor$1(BakedGlyph instance, boolean italic, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light, Operation<Void> original, @Local Style style) {
		final TextColor gradientColor = style.getProperty(StyleProperties.GRADIENT_COLOR);

		if (gradientColor != null)
			this.sevenelements$draw(italic, x, y, matrix, vertexConsumer, color, ColorHelper.withAlpha(ColorHelper.getAlpha(color), gradientColor.getRgb()), bold, light);
		else
			original.call(instance, italic, x, y, matrix, vertexConsumer, color, bold, light);
	}

	@WrapOperation(
		method = "draw(Lnet/minecraft/client/font/BakedGlyph$DrawnGlyph;Lorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;I)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/font/BakedGlyph;draw(ZFFFLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;IZI)V"
		)
	)
	public void redirectStylesWithGradientColor$2(BakedGlyph instance, boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light, Operation<Void> original, @Local Style style) {
		final TextColor gradientColor = style.getProperty(StyleProperties.GRADIENT_COLOR);

		if (gradientColor != null)
			this.sevenelements$draw(italic, x, y, z, matrix, vertexConsumer, color, ColorHelper.withAlpha(ColorHelper.getAlpha(color), gradientColor.getRgb()), bold, light);
		else
			original.call(instance, italic, x, y, z, matrix, vertexConsumer, color, bold, light);
	}

	@Unique
	private void sevenelements$draw(boolean italic, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, int color, int gradientColor, boolean bold, int light) {
		this.sevenelements$draw(italic, x, y, 0f, matrix, vertexConsumer, color, gradientColor, bold, light);
	}

	@Unique
	private void sevenelements$draw(boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, int gradientColor, boolean bold, int light) {
		float f = x + this.minX;
		float g = x + this.maxX;
		float h = y + this.minY;
		float i = y + this.maxY;
		float j = italic ? 1.0F - 0.25F * this.minY : 0.0F;
		float k = italic ? 1.0F - 0.25F * this.maxY : 0.0F;
		vertexConsumer.vertex(matrix, f + j, h, z).color(color).texture(this.minU, this.minV).light(light);
		vertexConsumer.vertex(matrix, f + k, i, z).color(gradientColor).texture(this.minU, this.maxV).light(light);
		vertexConsumer.vertex(matrix, g + k, i, z).color(gradientColor).texture(this.maxU, this.maxV).light(light);
		vertexConsumer.vertex(matrix, g + j, h, z).color(color).texture(this.maxU, this.minV).light(light);
	}
}
