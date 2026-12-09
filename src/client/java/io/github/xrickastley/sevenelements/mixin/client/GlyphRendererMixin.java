package io.github.xrickastley.sevenelements.mixin.client;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsGlyphRenderer;

import net.minecraft.client.font.GlyphRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.TextColor;

@Mixin(GlyphRenderer.class)
public class GlyphRendererMixin implements SevenElementsGlyphRenderer {
	@Shadow
	private @Final float minU;
	@Shadow
	private @Final float maxU;
	@Shadow
	private @Final float minV;
	@Shadow
	private @Final float maxV;
	@Shadow
	private @Final float minX;
	@Shadow
	private @Final float maxX;
	@Shadow
	private @Final float minY;
	@Shadow
	private @Final float maxY;

	@Unique
	@Override
	public void sevenelements$draw(boolean italic, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, float red, float green, float blue, float alpha, TextColor gradient, float brightnessMultiplier, int light) {
		float f = x + this.minX;
		float g = x + this.maxX;
		float h = this.minY - 3.0F;
		float j = this.maxY - 3.0F;
		float k = y + h;
		float l = y + j;
		float m = italic ? 1.0F - 0.25F * h : 0.0F;
		float n = italic ? 1.0F - 0.25F * j : 0.0F;

		int gradientColor = gradient.getRgb();
		float gradientRed = (gradientColor >> 16 & 0xFF) / 255.0F * brightnessMultiplier;
		float gradientGreen = (gradientColor >> 8 & 0xFF) / 255.0F * brightnessMultiplier;
		float gradientBlue = (gradientColor & 0xFF) / 255.0F * brightnessMultiplier;

		vertexConsumer.vertex(matrix, f + m, k, 0.0F).color(red, green, blue, alpha).texture(this.minU, this.minV).light(light).next();
		vertexConsumer.vertex(matrix, f + n, l, 0.0F).color(gradientRed, gradientGreen, gradientBlue, alpha).texture(this.minU, this.maxV).light(light).next();
		vertexConsumer.vertex(matrix, g + n, l, 0.0F).color(gradientRed, gradientGreen, gradientBlue, alpha).texture(this.maxU, this.maxV).light(light).next();
		vertexConsumer.vertex(matrix, g + m, k, 0.0F).color(red, green, blue, alpha).texture(this.maxU, this.minV).light(light).next();
	}
}
