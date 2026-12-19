package io.github.xrickastley.sevenelements.renderer.genshin;

import java.util.Map;
import java.util.WeakHashMap;

import org.joml.Matrix4f;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderLayer;
import io.github.xrickastley.sevenelements.util.Ease;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

public final class EntityVerdantDewRenderer {
	public static final EntityVerdantDewRenderer INSTANCE = new EntityVerdantDewRenderer();

	public static final Identifier DEW_TEXTURE = SevenElements.identifier("textures/gui/sprites/hud/verdant_dew.png");
	public static final Identifier EMPTY_TEXTURE = SevenElements.identifier("textures/gui/sprites/hud/verdant_dew_empty.png");

	private static final float SCALE = 0.2f;
	private static final double RADIUS = 4.0;
	private static final double ANGLE = Math.toRadians(180 + 24);
	private static final double ANGLE_PER_DEW = Math.toRadians(24);
	private static final int CIRCLE_RESOLUTION = 40;
	private static final double CIRCLE_SCALE = 0.65;
	private static final double TICKS_PER_DEW = 4; // 0.2s * 20 ticks/sec
	private static final int MIN_CONSUME_TICKS = 7; // 0.35s
	private static final int FADE_TICKS = 10;
	private static final int FADE_START_TICKS = 5;
	private static final Map<LivingEntity, State> STATE_MAP = new WeakHashMap<>();

	private EntityVerdantDewRenderer() {}

	public void render(final LivingEntity entity, final MatrixStack matrixStack, final VertexConsumerProvider provider, final Camera camera, final float tickDelta) {
		final ElementComponent component = ElementComponent.KEY.get(entity);
		final State state = EntityVerdantDewRenderer.STATE_MAP.computeIfAbsent(entity, a -> new State());
		final double verdantDew = component.getVerdantDew().getAmountProgress(tickDelta);

		if (!MinecraftClient.getInstance().player.canSee(entity))
			return;

		if (verdantDew <= 0 && state.prevVerdantDew <= verdantDew && state.animationStart == -1 && state.fadeAnimationStart == -1)
			return;

		if (state.fadeAnimationStart > 0 && verdantDew > 0)
			state.fadeAnimationStart = -1;

		final Box box = entity.getBoundingBox();

		matrixStack.push();
		matrixStack.translate(0, box.getLengthY() * 0.5, 0f);
		matrixStack.multiplyPositionMatrix(new Matrix4f().rotation(camera.getRotation()));
		matrixStack.translate(-box.getLengthX() * 0.6, 0, 0);
		matrixStack.scale(EntityVerdantDewRenderer.SCALE, EntityVerdantDewRenderer.SCALE, EntityVerdantDewRenderer.SCALE);

		if (state.prevVerdantDew > verdantDew) {
			if (state.animationStart == -1) {
				state.animationStart = entity.getWorld().getTime();
				state.consumedVerdantDew = (int) Math.rint(state.prevVerdantDew - verdantDew);
			} else {
				state.consumedVerdantDew += (int) Math.rint(state.prevVerdantDew - verdantDew);
			}
		}

		if (state.getAnimationTick(entity, tickDelta) > 0)
			this.renderConsumed(state, entity, verdantDew, matrixStack, provider, tickDelta);
		else
			this.renderStandard(state, entity, verdantDew, matrixStack, provider, tickDelta);

		matrixStack.pop();

		state.prevVerdantDew = verdantDew;
	}

	private void renderConsumed(final State state, final LivingEntity entity, final double verdantDew, final MatrixStack matrixStack, final VertexConsumerProvider provider, final float tickDelta) {
		final float animationTick = state.getAnimationTick(entity, tickDelta);
		final float progress = (float) MathHelper.getLerpProgress(animationTick, 0, Math.max(EntityVerdantDewRenderer.TICKS_PER_DEW * state.consumedVerdantDew, EntityVerdantDewRenderer.MIN_CONSUME_TICKS));

		final int add = (int) Math.ceil(MathHelper.lerp(progress, 0.0, state.consumedVerdantDew));
		final double angleShift = MathHelper.lerp(progress, 0f, EntityVerdantDewRenderer.ANGLE_PER_DEW * state.consumedVerdantDew);

		final float consumeAlpha = MathHelper2.clampedLerpProgress(animationTick, EntityVerdantDewRenderer.MIN_CONSUME_TICKS, 0);

		int i = 0;
		for (; i < state.consumedVerdantDew; i += 1)
			this.renderVerdantDew(i, 1f, 5f, consumeAlpha, angleShift, matrixStack, provider, tickDelta);

		for (; i < 3 + add; i += 1) {
			final float alpha = i == 2 + add
				? (float) MathHelper2.clampedLerpProgress(animationTick, EntityVerdantDewRenderer.TICKS_PER_DEW * (0.25 + (add - 1)), EntityVerdantDewRenderer.TICKS_PER_DEW * add)
				: 1f;

			this.renderVerdantDew(i, verdantDew - (i - state.consumedVerdantDew), 1f, alpha, angleShift, matrixStack, provider, tickDelta);
		}

		if (progress >= 1) {
			state.animationStart = -1;

			if (verdantDew <= 0)
				state.fadeAnimationStart = entity.getWorld().getTime();
		}
	}

	private void renderStandard(final State state, final LivingEntity entity, final double verdantDew, final MatrixStack matrixStack, final VertexConsumerProvider provider, final float tickDelta) {
		final float alpha = state.fadeAnimationStart != -1
			? (float) Ease.IN_QUAD.clampedLerpProgress(Math.max((entity.getWorld().getTime() + tickDelta) - state.fadeAnimationStart, 0), EntityVerdantDewRenderer.FADE_TICKS, EntityVerdantDewRenderer.FADE_START_TICKS)
			: 1f;

		for (int i = 0; i < 3; i += 1)
			this.renderVerdantDew(i, verdantDew - i, 1f, alpha, 0f, matrixStack, provider, tickDelta);

		if (alpha <= 0)
			state.fadeAnimationStart = -1;
	}

	private void renderVerdantDew(final int index, final double dewProgress, final float glowMultiplier, final float alpha, final double angleShift, final MatrixStack matrixStack, final VertexConsumerProvider provider, final float tickDelta) {
		final double angle = angleShift + (EntityVerdantDewRenderer.ANGLE - (index * EntityVerdantDewRenderer.ANGLE_PER_DEW));

		matrixStack.push();
		matrixStack.translate(EntityVerdantDewRenderer.RADIUS * Math.cos(angle), EntityVerdantDewRenderer.RADIUS * Math.sin(angle), 0);

		matrixStack.push();
		matrixStack.translate(0.5f, 0.5f, -0.001f);
		Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();

		VertexConsumer consumer = provider.getBuffer(SevenElementsRenderLayer.getVerdantDewHolder());

		for (int j = 1; j <= EntityVerdantDewRenderer.CIRCLE_RESOLUTION; j++) {
			final double theta0 = 2 * Math.PI * ((double) (j - 1) / EntityVerdantDewRenderer.CIRCLE_RESOLUTION);
			final double theta1 = 2 * Math.PI * ((double) j / EntityVerdantDewRenderer.CIRCLE_RESOLUTION);

			final float x0 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.cos(theta0));
			final float y0 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.sin(theta0));

			final float x1 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.cos(theta1));
			final float y1 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.sin(theta1));

			consumer.vertex(positionMatrix, 0, 0, 0).color(0x30000000);
			consumer.vertex(positionMatrix, x0, y0, 0).color(0x30000000);
			consumer.vertex(positionMatrix, x1, y1, 0).color(0x30000000);
		}

		matrixStack.pop();

		positionMatrix = matrixStack.peek().getPositionMatrix();



		consumer = provider.getBuffer(SevenElementsRenderLayer.getVerdantDew(EntityVerdantDewRenderer.EMPTY_TEXTURE));
		consumer.vertex(positionMatrix, 0, 0, 0).texture(0f, 1f).color(1f, 1f, 1f, 1f);
		consumer.vertex(positionMatrix, 1, 0, 0).texture(1f, 1f).color(1f, 1f, 1f, 1f);
		consumer.vertex(positionMatrix, 1, 1, 0).texture(1f, 0f).color(1f, 1f, 1f, 1f);
		consumer.vertex(positionMatrix, 0, 1, 0).texture(0f, 0f).color(1f, 1f, 1f, 1f);



		final float progress = (float) MathHelper.clamp(dewProgress, 0, 1);
		final float r = progress < 1 ? 1f : glowMultiplier * 1f;
		final float g = progress < 1 ? 1f : glowMultiplier * 1f;
		final float b = progress < 1 ? 1f : glowMultiplier * 1f;
		final float a = progress < 1 ? alpha * 0.6f : alpha;

		consumer = provider.getBuffer(SevenElementsRenderLayer.getVerdantDew(EntityVerdantDewRenderer.DEW_TEXTURE));
		consumer.vertex(positionMatrix, 0, 0, 0).texture(0f, 1f).color(r, g, b, a);
		consumer.vertex(positionMatrix, 1, 0, 0).texture(1f, 1f).color(r, g, b, a);
		consumer.vertex(positionMatrix, 1, progress, 0).texture(1f, 1f - progress).color(r, g, b, a);
		consumer.vertex(positionMatrix, 0, progress, 0).texture(0f, 1f - progress).color(r, g, b, a);

		matrixStack.pop();
	}

	private static class State {
		private long animationStart = -1;
		private int consumedVerdantDew;
		private double prevVerdantDew;
		private long fadeAnimationStart = -1;

		private float getAnimationTick(final LivingEntity entity, final float tickDelta) {
			return this.animationStart != -1
				? Math.max((entity.getWorld().getTime() + tickDelta) - this.animationStart, 0)
				: 0;
		}
	}
}
