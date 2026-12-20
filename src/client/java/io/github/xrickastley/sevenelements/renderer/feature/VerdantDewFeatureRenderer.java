package io.github.xrickastley.sevenelements.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.List;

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

		this.drawVerdantDewHolder(holderPose, submit.alphaMultiplier());
		this.drawVerdantDew(submit.pose(), submit.dewProgress(), submit.dewAlpha(), submit.alphaMultiplier());
	}

	private void drawVerdantDewHolder(PoseStack.Pose pose, float alphaMultiplier) {
		final VertexConsumer consumer = this.getVertexBuilder(SevenElementsRenderLayers.getVerdantDewHolder());

		// i love reusing vertex consumers very fun
		for (int j = 1; j <= VerdantDewFeatureRenderer.CIRCLE_RESOLUTION; j++) {
			final double theta0 = 2 * Math.PI * ((double) (j - 1) / VerdantDewFeatureRenderer.CIRCLE_RESOLUTION);
			final double theta1 = 2 * Math.PI * ((double) j / VerdantDewFeatureRenderer.CIRCLE_RESOLUTION);

			final float x0 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.cos(theta0));
			final float y0 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.sin(theta0));

			final float x1 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.cos(theta1));
			final float y1 = (float) (VerdantDewFeatureRenderer.CIRCLE_SCALE * Math.sin(theta1));

			final float alpha = 0.1875f * alphaMultiplier;

			consumer.addVertex(pose, 0, 0, 0).setColor(0f, 0f, 0f, alpha);
			consumer.addVertex(pose, x0, y0, 0).setColor(0f, 0f, 0f, alpha);
			consumer.addVertex(pose, x1, y1, 0).setColor(0f, 0f, 0f, alpha);
		}
	}

	private void drawVerdantDew(PoseStack.Pose pose, double dewProgress, float dewAlpha, float alphaMultiplier) {
		VertexConsumer consumer = this.getVertexBuilder(SevenElementsRenderLayers.getVerdantDew(EntityVerdantDewRenderer.EMPTY_TEXTURE));

		consumer.addVertex(pose, 0, 0, 0).setUv(0f, 1f).setColor(1f, 1f, 1f, alphaMultiplier);
		consumer.addVertex(pose, 1, 0, 0).setUv(1f, 1f).setColor(1f, 1f, 1f, alphaMultiplier);
		consumer.addVertex(pose, 1, 1, 0).setUv(1f, 0f).setColor(1f, 1f, 1f, alphaMultiplier);
		consumer.addVertex(pose, 0, 1, 0).setUv(0f, 0f).setColor(1f, 1f, 1f, alphaMultiplier);

		final float progress = (float) Mth.clamp(dewProgress, 0, 1);
		final float alpha = progress < 1 ? alphaMultiplier * (dewAlpha / 2) : alphaMultiplier * dewAlpha;

		consumer = this.getVertexBuilder(SevenElementsRenderLayers.getVerdantDew(EntityVerdantDewRenderer.DEW_TEXTURE));

		consumer.addVertex(pose, 0, 0, 0).setUv(0f, 1f).setColor(1f, 1f, 1f, alpha);
		consumer.addVertex(pose, 1, 0, 0).setUv(1f, 1f).setColor(1f, 1f, 1f, alpha);
		consumer.addVertex(pose, 1, progress, 0).setUv(1f, 1f - progress).setColor(1f, 1f, 1f, alpha);
		consumer.addVertex(pose, 0, progress, 0).setUv(0f, 1f - progress).setColor(1f, 1f, 1f, alpha);
	}

	public record Submit(PoseStack.Pose pose, double dewProgress, float dewAlpha, float alphaMultiplier) implements SubmitNode {
		@Override
		public FeatureRendererType<VerdantDewFeatureRenderer.Submit> featureType() {
			return VerdantDewFeatureRenderer.TYPE;
		}
	}
}
