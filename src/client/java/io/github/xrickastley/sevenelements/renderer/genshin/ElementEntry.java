package io.github.xrickastley.sevenelements.renderer.genshin;

import com.mojang.blaze3d.systems.RenderSystem;

import org.joml.Matrix4f;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderLayer;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public final class ElementEntry {
	private static final float BLINK_SECONDS = 1.5f;
	private static final float BLINK_COUNT = 3;

	private final Element element;
	private final double secondsLeft;
	private final long appliedAt;
	private final float tickDelta;

	public ElementEntry(Element element, double secondsLeft, long appliedAt, float tickDelta) {
		this.element = element;
		this.secondsLeft = secondsLeft;
		this.appliedAt = appliedAt;
		this.tickDelta = tickDelta;
	}

	public static ElementEntry of(ElementalApplication application, float tickDelta) {
		return new ElementEntry(application.getElement(), (application.getRemainingTicks() - tickDelta) / 20.0, application.getAppliedAt(), tickDelta);
	}

	public Element getElement() {
		return element;
	}

	private long getAppliedTicks(final Entity entity) {
		return entity.getWorld().getTime() - this.appliedAt;
	}

	public void render(final LivingEntity entity, final MatrixStack matrixStack, final VertexConsumerProvider provider, final Camera camera, final float offset) {
		final float blinkInterval = ElementEntry.BLINK_SECONDS / ElementEntry.BLINK_COUNT;
		final float intervalSplit = blinkInterval / 2f;

		matrixStack.push();
		matrixStack.translate(0, entity.getBoundingBox().getLengthY() * 1.1, 0);
		matrixStack.multiplyPositionMatrix(new Matrix4f().rotation(camera.getRotation()));
		matrixStack.scale(-0.50F, 0.50F, 0.50F);

		final float alpha = (float) (this.secondsLeft <= (BLINK_SECONDS + intervalSplit)
			? this.secondsLeft % blinkInterval <= intervalSplit
				? MathHelper.lerp((this.secondsLeft % blinkInterval) / intervalSplit, 0, 1)
				: MathHelper.lerp(((this.secondsLeft % blinkInterval) - 0.25) / intervalSplit, 1, 0)
			: 1);

		this.draw(alpha, matrixStack, provider, camera, offset);

		if (this.getAppliedTicks(entity) <= 5) {
			final float animationProgress = MathHelper2.clampedLerpProgress(this.getAppliedTicks(entity) + tickDelta, 1, 6);
			final float scale2 = animationProgress * 2f;
			final float alpha2 = 1f - (animationProgress * 0.5f);

			matrixStack.scale(scale2, scale2, scale2);

			RenderSystem.setShaderColor(1f, 1f, 1f, alpha2);

			this.draw(alpha2, matrixStack, provider, camera, offset);
		}

		matrixStack.pop();
	}

	private void draw(final float alpha, final MatrixStack matrixStack, final VertexConsumerProvider provider, final Camera camera, final float offset) {
		final VertexConsumer consumer = provider.getBuffer(SevenElementsRenderLayer.getElements(this.element.getTexture()));
		final float finalXOffset = -0.5f + offset;

		final Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();

		consumer.vertex(positionMatrix, 0 + finalXOffset, 0, 0).texture(0f, 1f).color(1f, 1f, 1f, alpha).next();
		consumer.vertex(positionMatrix, 1 + finalXOffset, 0, 0).texture(1f, 1f).color(1f, 1f, 1f, alpha).next();
		consumer.vertex(positionMatrix, 1 + finalXOffset, 1, 0).texture(1f, 0f).color(1f, 1f, 1f, alpha).next();
		consumer.vertex(positionMatrix, 0 + finalXOffset, 1, 0).texture(0f, 0f).color(1f, 1f, 1f, alpha).next();
	}
}
