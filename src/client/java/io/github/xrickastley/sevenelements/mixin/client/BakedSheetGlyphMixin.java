package io.github.xrickastley.sevenelements.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;

import org.joml.Matrix4fc;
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
			target = "Lnet/minecraft/client/gui/font/glyphs/BakedSheetGlyph;render(ZFFFLorg/joml/Matrix4fc;Lcom/mojang/blaze3d/vertex/VertexConsumer;IZI)V"
		)
	)
	public void redirectStylesWithGradientColor(BakedSheetGlyph instance, boolean italic, float x, float y, float z, Matrix4fc pose, VertexConsumer builder, int color, boolean bold, int packedLightCoords, Operation<Void> original, @Local Style style) {
		final TextColor gradientColor = style.getProperty(StyleProperties.GRADIENT_COLOR);

		if (gradientColor != null)
			this.sevenelements$draw(italic, x, y, z, pose, builder, color, ARGB.color(ARGB.alpha(color), gradientColor.getValue()), bold, packedLightCoords);
		else
			original.call(instance, italic, x, y, z, pose, builder, color, bold, packedLightCoords);
	}

	@Unique
	private void sevenelements$draw(boolean italic, float x, float y, float z, Matrix4fc pose, VertexConsumer builder, int color, int gradientColor, boolean bold, int packedLightCoords) {
		final float f = x + this.left;
		final float g = x + this.right;
		final float h = y + this.up;
		final float i = y + this.down;
		final float j = italic ? this.shearTop() : 0.0F;
		final float k = italic ? this.shearBottom() : 0.0F;
		final float l = extraThickness(bold);
		builder.addVertex(pose, f + j - l, h - l, z).setColor(color).setUv(this.u0, this.v0).setLight(packedLightCoords);
		builder.addVertex(pose, f + k - l, i + l, z).setColor(gradientColor).setUv(this.u0, this.v1).setLight(packedLightCoords);
		builder.addVertex(pose, g + k + l, i + l, z).setColor(gradientColor).setUv(this.u1, this.v1).setLight(packedLightCoords);
		builder.addVertex(pose, g + j + l, h - l, z).setColor(color).setUv(this.u1, this.v0).setLight(packedLightCoords);
	}
}
