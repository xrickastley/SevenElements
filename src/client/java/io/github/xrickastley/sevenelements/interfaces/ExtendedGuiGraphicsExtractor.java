package io.github.xrickastley.sevenelements.interfaces;

import net.minecraft.client.gui.GuiPipeline;

public interface ExtendedGuiGraphicsExtractor {
	default void sevenelements$drawCircle(float x, float y, float radius) {
		this.sevenelements$drawCircle(GuiPipeline.TEXTURED, x, y, radius);
	}

	default void sevenelements$drawCircle(GuiPipeline pipeline, float x, float y, float radius) {
		this.sevenelements$drawCircle(pipeline, x, y, radius, -1);
	}

	default void sevenelements$drawCircle(GuiPipeline pipeline, float x, float y, float radius, int color) {

	}
}
