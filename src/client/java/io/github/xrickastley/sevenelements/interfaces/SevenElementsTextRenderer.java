package io.github.xrickastley.sevenelements.interfaces;

import org.joml.Matrix4f;

import net.minecraft.client.font.GlyphRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.TextColor;

public interface SevenElementsTextRenderer {
	default void sevenelements$drawGlyph(GlyphRenderer glyphRenderer, boolean bold, boolean italic, float weight, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, float red, float green, float blue, float alpha, TextColor gradient, float brightnessMultiplier, int light) {}
}
