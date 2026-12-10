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

import net.minecraft.client.font.BakedGlyphImpl;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.math.ColorHelper;

@Mixin(BakedGlyphImpl.class)
public class BakedGlyphImplMixin {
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

	@Shadow
	private float getItalicOffsetAtMinY() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private float getItalicOffsetAtMaxY() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private static float getXExpansion(boolean bold) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@WrapOperation(
		method = "draw(Lnet/minecraft/client/font/BakedGlyphImpl$DrawnGlyph;Lorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;IZ)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/font/BakedGlyphImpl;draw(ZFFFLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumer;IZI)V"
		)
	)
	public void redirectStylesWithGradientColor(BakedGlyphImpl instance, boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light, Operation<Void> original, @Local Style style) {
		final TextColor gradientColor = style.getProperty(StyleProperties.GRADIENT_COLOR);

		if (gradientColor != null)
			this.sevenelements$draw(italic, x, y, z, matrix, vertexConsumer, color, ColorHelper.withAlpha(ColorHelper.getAlpha(color), gradientColor.getRgb()), bold, light);
		else
			original.call(instance, italic, x, y, z, matrix, vertexConsumer, color, bold, light);
	}

	@Unique
	private void sevenelements$draw(boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, int gradientColor, boolean bold, int light) {
		final float f = x + this.minX;
		final float g = x + this.maxX;
		final float h = y + this.minY;
		final float i = y + this.maxY;
		final float j = italic ? this.getItalicOffsetAtMinY() : 0.0F;
		final float k = italic ? this.getItalicOffsetAtMaxY() : 0.0F;
		final float l = getXExpansion(bold);
		vertexConsumer.vertex(matrix, f + j - l, h - l, z).color(color).texture(this.minU, this.minV).light(light);
		vertexConsumer.vertex(matrix, f + k - l, i + l, z).color(gradientColor).texture(this.minU, this.maxV).light(light);
		vertexConsumer.vertex(matrix, g + k + l, i + l, z).color(gradientColor).texture(this.maxU, this.maxV).light(light);
		vertexConsumer.vertex(matrix, g + j + l, h - l, z).color(color).texture(this.maxU, this.minV).light(light);
	}
}
