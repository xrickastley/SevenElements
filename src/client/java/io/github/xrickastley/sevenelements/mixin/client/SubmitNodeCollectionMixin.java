package io.github.xrickastley.sevenelements.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.interfaces.SevenElementsOrderedSubmitNodeCollector;
import io.github.xrickastley.sevenelements.interfaces.SevenElementsSubmitNodeCollection;
import io.github.xrickastley.sevenelements.renderer.feature.CrystallizeShieldFeatureRenderer;
import io.github.xrickastley.sevenelements.renderer.feature.ElementFeatureRenderer.ElementState;
import io.github.xrickastley.sevenelements.renderer.feature.ElementFeatureRenderer;
import io.github.xrickastley.sevenelements.renderer.feature.ElementGaugeFeatureRenderer.ElementGaugeState;
import io.github.xrickastley.sevenelements.renderer.feature.ElementGaugeFeatureRenderer;
import io.github.xrickastley.sevenelements.renderer.feature.VerdantDewFeatureRenderer;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.util.Mth;

@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin implements SevenElementsSubmitNodeCollection, SevenElementsOrderedSubmitNodeCollector {
	@Shadow
	public @Final SimpleFeatureRenderPhase translucentCustomGeometry;

	@Shadow
	public @Final SimpleFeatureRenderPhase translucentGizmos;

	@Unique
	@Override
	public void sevenelements$submitElement(PoseStack stack, ElementState elementState, Camera camera, float xOffset, float yOffset) {
		final float blinkInterval = ElementFeatureRenderer.BLINK_SECONDS / ElementFeatureRenderer.BLINK_COUNT;
		final float intervalSplit = blinkInterval / 2f;

		stack.pushPose();
		stack.translate(0, yOffset * 1.1, 0);
		stack.mulPose(new Matrix4f().rotation(camera.rotation()));
		stack.scale(0.50F, 0.50F, 0.50F);

		final double blinkProgress = elementState.secondsLeft() % blinkInterval;
		final float alpha = (float) (elementState.secondsLeft() <= (ElementFeatureRenderer.BLINK_SECONDS + intervalSplit)
			? blinkProgress <= intervalSplit
				? Mth.lerp(blinkProgress / intervalSplit, 0, 1)
				: Mth.lerp(((blinkProgress) - 0.25) / intervalSplit, 1, 0)
			: 1);

		this.translucentCustomGeometry.submit(
			new ElementFeatureRenderer.Submit(stack.last().copy().pose(), elementState.element(), xOffset, alpha)
		);

		if (elementState.appliedForTicks() <= 5) {
			final float animationProgress = MathHelper2.clampedLerpProgress(elementState.appliedForTicks(), 1, 6);
			final float scale2 = (float) (animationProgress * 2);
			final float alpha2 = (float) (1 - (animationProgress * 0.5));

			stack.scale(scale2, scale2, scale2);

			this.translucentCustomGeometry.submit(
				new ElementFeatureRenderer.Submit(stack.last().copy().pose(), elementState.element(), xOffset, alpha2)
			);
		}

		stack.popPose();
	}

	@Unique
	@Override
	public void sevenelements$submitElementalGauge(PoseStack stack, ElementGaugeState gaugeState, Camera camera, float xOffset, float yOffset, float gaugeYOffset) {
		stack.pushPose();
		stack.translate(0f, yOffset * 1.15, 0f);
		stack.mulPose(new Matrix4f().rotation(camera.rotation()));
		stack.scale(ElementGaugeFeatureRenderer.GAUGE_SCALE, ElementGaugeFeatureRenderer.GAUGE_SCALE * 0.5f, ElementGaugeFeatureRenderer.GAUGE_SCALE);

		this.translucentCustomGeometry.submit(
			new ElementGaugeFeatureRenderer.Submit(stack.last().copy(), gaugeState, xOffset, gaugeYOffset)
		);

		stack.popPose();
	}

	@Unique
	@Override
	public void sevenelements$submitCrystallizeShield(PoseStack stack, Element shieldElement, Camera camera, float yLength) {
		stack.pushPose();
		stack.rotate(Axis.YN.rotationDegrees(camera.yRot()));
		stack.translate(0, yLength * 0.6, 0);

		this.translucentCustomGeometry.submit(
			new CrystallizeShieldFeatureRenderer.Submit(stack.last().copy(), shieldElement, yLength)
		);

		stack.popPose();
	}

	@Unique
	@Override
	public void sevenelements$submitVerdantDew(PoseStack stack, double dewProgress, float glowMultiplier, float alpha) {
		this.translucentGizmos.submit(
			new VerdantDewFeatureRenderer.Submit(stack.last().copy(), dewProgress, glowMultiplier, alpha)
		);
	}
}
