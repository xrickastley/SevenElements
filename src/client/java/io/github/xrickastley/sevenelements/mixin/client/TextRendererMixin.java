package io.github.xrickastley.sevenelements.mixin.client;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsTextRenderer;

import net.minecraft.client.font.GlyphRenderer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.TextColor;

@Mixin(TextRenderer.class)
public class TextRendererMixin implements SevenElementsTextRenderer {
	@Unique
	@Override
	public void sevenelements$drawGlyph(GlyphRenderer glyphRenderer, boolean bold, boolean italic, float weight, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, float red, float green, float blue, float alpha, TextColor gradient, float brightnessMultiplier, int light) {
		glyphRenderer.sevenelements$draw(italic, x, y, matrix, vertexConsumer, red, green, blue, alpha, gradient, brightnessMultiplier, light);

		if (bold)
			glyphRenderer.sevenelements$draw(italic, x + weight, y, matrix, vertexConsumer, red, green, blue, alpha, gradient, brightnessMultiplier, light);
	}
}
