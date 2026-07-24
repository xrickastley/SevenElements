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
	@Final
	private float minU;
	@Shadow
	@Final
	private float maxU;
	@Shadow
	@Final
	private float minV;
	@Shadow
	@Final
	private float maxV;
	@Shadow
	@Final
	private float minX;
	@Shadow
	@Final
	private float maxX;
	@Shadow
	@Final
	private float minY;
	@Shadow
	@Final
	private float maxY;

	@Unique
	@Override
	public void sevenelements$draw(boolean italic, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, float red, float green, float blue, float alpha, TextColor gradient, float brightnessMultiplier, int light) {
		float f = x + this.minX;
		float g = x + this.maxX;
		float h = y + this.minY;
		float i = y + this.maxY;
		float j = italic ? 1.0F - 0.25F * this.minY : 0.0F;
		float k = italic ? 1.0F - 0.25F * this.maxY : 0.0F;

		int gradientColor = gradient.getRgb();
		float gradientRed = (gradientColor >> 16 & 0xFF) / 255.0F * brightnessMultiplier;
		float gradientGreen = (gradientColor >> 8 & 0xFF) / 255.0F * brightnessMultiplier;
		float gradientBlue = (gradientColor & 0xFF) / 255.0F * brightnessMultiplier;

		vertexConsumer.vertex(matrix, f + j, h, 0.0F).color(red, green, blue, alpha).texture(this.minU, this.minV).light(light);
		vertexConsumer.vertex(matrix, f + k, i, 0.0F).color(gradientRed, gradientGreen, gradientBlue, alpha).texture(this.minU, this.maxV).light(light);
		vertexConsumer.vertex(matrix, g + k, i, 0.0F).color(gradientRed, gradientGreen, gradientBlue, alpha).texture(this.maxU, this.maxV).light(light);
		vertexConsumer.vertex(matrix, g + j, h, 0.0F).color(red, green, blue, alpha).texture(this.maxU, this.minV).light(light);
	}
}
