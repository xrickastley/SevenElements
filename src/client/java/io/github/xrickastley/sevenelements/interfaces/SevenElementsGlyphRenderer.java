package io.github.xrickastley.sevenelements.interfaces;

import org.joml.Matrix4f;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.TextColor;

public interface SevenElementsGlyphRenderer {
	default void sevenelements$draw(boolean italic, float x, float y, Matrix4f matrix, VertexConsumer vertexConsumer, float red, float green, float blue, float alpha, TextColor gradient, float brightnessMultiplier, int light) {}
}
