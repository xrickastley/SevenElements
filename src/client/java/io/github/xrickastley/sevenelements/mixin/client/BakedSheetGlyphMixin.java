package io.github.xrickastley.sevenelements.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import io.github.xrickastley.sevenelements.util.text.StyleProperties;

import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;

@Mixin(BakedSheetGlyph.class)
public class BakedSheetGlyphMixin {
	@Shadow
	private @Final float left;

	@Shadow
	private @Final float right;

	@Shadow
	private @Final float up;

	@Shadow
	private @Final float down;

	@Shadow
	private @Final float u0;

	@Shadow
	private @Final float u1;

	@Shadow
	private @Final float v1;

	@Shadow
	private @Final float v0;

	@Shadow
	private float shearTop() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private float shearBottom() {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Shadow
	private static float extraThickness(boolean bold) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@WrapOperation(
		method = "renderChar",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/font/glyphs/BakedSheetGlyph;render(ZFFFLorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexConsumer;IZI)V"
		)
	)
	public void redirectStylesWithGradientColor(BakedSheetGlyph instance, boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light, Operation<Void> original, @Local Style style) {
		final TextColor gradientColor = style.getProperty(StyleProperties.GRADIENT_COLOR);

		if (gradientColor != null)
			this.sevenelements$draw(italic, x, y, z, matrix, vertexConsumer, color, ARGB.color(ARGB.alpha(color), gradientColor.getValue()), bold, light);
		else
			original.call(instance, italic, x, y, z, matrix, vertexConsumer, color, bold, light);
	}

	@Unique
	private void sevenelements$draw(boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, int gradientColor, boolean bold, int light) {
		final float f = x + this.left;
		final float g = x + this.right;
		final float h = y + this.up;
		final float i = y + this.down;
		final float j = italic ? this.shearTop() : 0.0F;
		final float k = italic ? this.shearBottom() : 0.0F;
		final float l = extraThickness(bold);
		vertexConsumer.addVertex(matrix, f + j - l, h - l, z).setColor(color).setUv(this.u0, this.v0).setLight(light);
		vertexConsumer.addVertex(matrix, f + k - l, i + l, z).setColor(gradientColor).setUv(this.u0, this.v1).setLight(light);
		vertexConsumer.addVertex(matrix, g + k + l, i + l, z).setColor(gradientColor).setUv(this.u1, this.v1).setLight(light);
		vertexConsumer.addVertex(matrix, g + j + l, h - l, z).setColor(color).setUv(this.u1, this.v0).setLight(light);
	}
}
