package io.github.xrickastley.sevenelements.renderer.feature;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderLayers;
import io.github.xrickastley.sevenelements.renderer.genshin.EntityVerdantDewRenderer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.util.Mth;

public class VerdantDewFeatureRenderer extends RenderTypeFeatureRenderer<VerdantDewFeatureRenderer.Submit> {
	public static final FeatureRendererType<VerdantDewFeatureRenderer.Submit> TYPE = FeatureRendererType.create("Seven Elements - Verdant Dew");
	
	private static final int CIRCLE_RESOLUTION = 40;
	private static final double CIRCLE_SCALE = 0.65;
	
	@Override
	protected void buildGroup(FeatureFrameContext context, List<VerdantDewFeatureRenderer.Submit> submits) {
		for (final VerdantDewFeatureRenderer.Submit submit : submits)
			this.buildVerdantDew(submit);
	}

	private void buildVerdantDew(VerdantDewFeatureRenderer.Submit submit) {
		final PoseStack.Pose holderPose = submit.pose().copy();

		holderPose.translate(0.5f, 0.5f, -0.001f);
		
		this.drawVerdantDewHolder(holderPose, submit.alpha());
		this.drawVerdantDew(submit.pose(), submit.dewProgress(), submit.glowMultiplier(), submit.alpha());
	}

	private void drawVerdantDewHolder(PoseStack.Pose pose, float alpha) {
		final VertexConsumer consumer = this.getVertexBuilder(SevenElementsRenderLayers.getVerdantDewHolder());
		final int holderColor = Mth.clamp((int) (((0x30000000 >>> 24) & 0xFF) * alpha), 0, 255) << 24;

		// i love reusing vertex consumers very fun
		for (int j = 1; j <= VerdantDewFeatureRenderer.CIRCLE_RESOLUTION; j++) {
			final double theta0 = 2 * Math.PI * ((double) (j - 1) / VerdantDewFeatureRenderer.CIRCLE_RESOLUTION);
			final double theta1 = 2 * Math.PI * ((double) j / VerdantDewFeatureRenderer.CIRCLE_RESOLUTION);
		
			final float x0 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.cos(theta0));
			final float y0 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.sin(theta0));
		
			final float x1 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.cos(theta1));
			final float y1 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.sin(theta1));
		
			consumer.addVertex(pose, 0, 0, 0).setColor(holderColor);
			consumer.addVertex(pose, x0, y0, 0).setColor(holderColor);
			consumer.addVertex(pose, x1, y1, 0).setColor(holderColor);
		}
	}

	private void drawVerdantDew(PoseStack.Pose pose, double dewProgress, float glowMultiplier, float alpha) {
		VertexConsumer consumer = this.getVertexBuilder(SevenElementsRenderLayers.getVerdantDew(EntityVerdantDewRenderer.EMPTY_TEXTURE));

		consumer.addVertex(pose, 0, 0, 0).setUv(0f, 1f).setColor(1f, 1f, 1f, alpha);
		consumer.addVertex(pose, 1, 0, 0).setUv(1f, 1f).setColor(1f, 1f, 1f, alpha);
		consumer.addVertex(pose, 1, 1, 0).setUv(1f, 0f).setColor(1f, 1f, 1f, alpha);
		consumer.addVertex(pose, 0, 1, 0).setUv(0f, 0f).setColor(1f, 1f, 1f, alpha);

		final float progress = (float) Mth.clamp(dewProgress, 0, 1);
		final float textureAlpha = progress < 1
			? alpha * 0.6f
			: alpha;
		final float color = progress < 1
			? 1f
			: glowMultiplier * 1f;

		consumer = this.getVertexBuilder(SevenElementsRenderLayers.getVerdantDew(EntityVerdantDewRenderer.DEW_TEXTURE));

		consumer.addVertex(pose, 0, 0, 0).setUv(0f, 1f).setColor(color, color, color, textureAlpha);
		consumer.addVertex(pose, 1, 0, 0).setUv(1f, 1f).setColor(color, color, color, textureAlpha);
		consumer.addVertex(pose, 1, progress, 0).setUv(1f, 1f - progress).setColor(color, color, color, textureAlpha);
		consumer.addVertex(pose, 0, progress, 0).setUv(0f, 1f - progress).setColor(color, color, color, textureAlpha);
	}

	public record Submit(PoseStack.Pose pose, double dewProgress, float glowMultiplier, float alpha) implements SubmitNode {
		@Override
		public FeatureRendererType<VerdantDewFeatureRenderer.Submit> featureType() {
			return VerdantDewFeatureRenderer.TYPE;
		}
	}
}
