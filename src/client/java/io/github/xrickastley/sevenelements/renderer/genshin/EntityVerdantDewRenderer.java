package io.github.xrickastley.sevenelements.renderer.genshin;

import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderLayers;
import io.github.xrickastley.sevenelements.util.Ease;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class EntityVerdantDewRenderer {
	public static final EntityVerdantDewRenderer INSTANCE = new EntityVerdantDewRenderer();

	private static final Identifier DEW_TEXTURE = SevenElements.identifier("textures/gui/sprites/hud/verdant_dew.png");
	private static final Identifier EMPTY_TEXTURE = SevenElements.identifier("textures/gui/sprites/hud/verdant_dew_empty.png");

	private static final float SCALE = 0.2f;
	private static final double RADIUS = 4.0;
	private static final double ANGLE = Math.toRadians(180 + 24);
	private static final double ANGLE_PER_DEW = Math.toRadians(24);
	private static final int CIRCLE_RESOLUTION = 40;
	private static final double CIRCLE_SCALE = 0.65;
	private static final double TICKS_PER_DEW = 4; // 0.2s * 20 ticks/sec
	private static final int MIN_CONSUME_TICKS = 7; // 0.35s
	private static final int FADE_TICKS = 20;
	private static final int FADE_START_TICKS = 5;
	private static final Map<LivingEntity, State> STATE_MAP = new WeakHashMap<>();

	private EntityVerdantDewRenderer() {}

	public void render(final LivingEntityRenderState entityState, final OrderedRenderCommandQueue queue, final MatrixStack matrixStack, final CameraRenderState cameraState) {
		final @Nullable State state = entityState.sevenelements$getVerdantDewState();

		if (state == null)
			return;

		final double verdantDew = state.verdantDew;

		if (verdantDew <= 0 && state.prevVerdantDew <= verdantDew && state.animationStart == -1 && state.fadeAnimationStart == -1)
			return;

		if (state.fadeAnimationStart > 0 && verdantDew > 0)
			state.fadeAnimationStart = -1;

		final Vec3d boxLength = entityState.sevenelements$getBoundingBoxLength();

		matrixStack.push();
		matrixStack.translate(0, boxLength.y * 0.5, 0f);
		matrixStack.multiplyPositionMatrix(new Matrix4f().rotation(cameraState.orientation));
		matrixStack.translate(-boxLength.x * 0.6, 0, 0);
		matrixStack.scale(EntityVerdantDewRenderer.SCALE, EntityVerdantDewRenderer.SCALE, EntityVerdantDewRenderer.SCALE);

		if (state.prevVerdantDew > verdantDew) {
			if (state.animationStart == -1) {
				state.animationStart = state.time;
				state.consumedVerdantDew = (int) Math.rint(state.prevVerdantDew - verdantDew);
			} else {
				state.consumedVerdantDew += (int) Math.rint(state.prevVerdantDew - verdantDew);
			}
		}

		if (state.animationTick > 0)
			this.renderConsumed(state, verdantDew, queue, matrixStack);
		else
			this.renderStandard(state, verdantDew, queue, matrixStack);

		matrixStack.pop();

		state.prevVerdantDew = verdantDew;
	}

	private void renderConsumed(final State state, final double verdantDew, final OrderedRenderCommandQueue queue, final MatrixStack matrixStack) {
		final float animationTick = state.animationTick;
		final float progress = (float) MathHelper.getLerpProgress(animationTick, 0, Math.max(EntityVerdantDewRenderer.TICKS_PER_DEW * state.consumedVerdantDew, EntityVerdantDewRenderer.MIN_CONSUME_TICKS));

		final int add = (int) Math.ceil(MathHelper.lerp(progress, 0.0, state.consumedVerdantDew));
		final double angleShift = MathHelper.lerp(progress, 0f, EntityVerdantDewRenderer.ANGLE_PER_DEW * state.consumedVerdantDew);

		final float consumeAlpha = MathHelper2.clampedLerpProgress(animationTick, EntityVerdantDewRenderer.MIN_CONSUME_TICKS, 0);

		int i = 0;
		for (; i < state.consumedVerdantDew; i += 1)
			this.renderVerdantDew(i, 1f, 5f, consumeAlpha, angleShift, queue, matrixStack);

		for (; i < 3 + add; i += 1) {
			final float alpha = i == 2 + add
				? (float) MathHelper2.clampedLerpProgress(animationTick, EntityVerdantDewRenderer.TICKS_PER_DEW * (0.25 + (add - 1)), EntityVerdantDewRenderer.TICKS_PER_DEW * add)
				: 1f;

			this.renderVerdantDew(i, verdantDew - (i - state.consumedVerdantDew), 1f, alpha, angleShift, queue, matrixStack);
		}

		if (progress >= 1) {
			state.animationStart = -1;

			if (verdantDew <= 0)
				state.fadeAnimationStart = state.time;
		}
	}

	private void renderStandard(final State state, final double verdantDew, final OrderedRenderCommandQueue queue, final MatrixStack matrixStack) {
		final float alpha = state.fadeAnimationTick > 0
			? (float) Ease.IN_QUAD.clampedLerpProgress(Math.max(state.fadeAnimationTick, 0), EntityVerdantDewRenderer.FADE_TICKS, EntityVerdantDewRenderer.FADE_START_TICKS)
			: 1f;

		for (int i = 0; i < 3; i += 1)
			this.renderVerdantDew(i, verdantDew - i, 1f, alpha, 0f, queue, matrixStack);

		if (alpha <= 0)
			state.fadeAnimationStart = -1;
	}

	private void renderVerdantDew(final int index, final double dewProgress, final float glowMultiplier, final float alpha, final double angleShift, final OrderedRenderCommandQueue queue, final MatrixStack matrixStack) {
		final double angle = angleShift + (EntityVerdantDewRenderer.ANGLE - (index * EntityVerdantDewRenderer.ANGLE_PER_DEW));

		matrixStack.push();
		matrixStack.translate(EntityVerdantDewRenderer.RADIUS * Math.cos(angle), EntityVerdantDewRenderer.RADIUS * Math.sin(angle), 0);

		matrixStack.push();
		matrixStack.translate(0.5f, 0.5f, -0.001f);

		final int holderColor = MathHelper.clamp((int) (((0x30000000 >>> 24) & 0xFF) * alpha), 0, 255) << 24;

		queue.submitCustom(
			matrixStack,
			SevenElementsRenderLayers.getVerdantDewHolder(),
			(entry, consumer) -> {
				// i love reusing vertex consumers very fun
				for (int j = 1; j <= EntityVerdantDewRenderer.CIRCLE_RESOLUTION; j++) {
					final double theta0 = 2 * Math.PI * ((double) (j - 1) / EntityVerdantDewRenderer.CIRCLE_RESOLUTION);
					final double theta1 = 2 * Math.PI * ((double) j / EntityVerdantDewRenderer.CIRCLE_RESOLUTION);

					final float x0 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.cos(theta0));
					final float y0 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.sin(theta0));

					final float x1 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.cos(theta1));
					final float y1 = (float) (EntityVerdantDewRenderer.CIRCLE_SCALE * Math.sin(theta1));

					consumer.vertex(entry, 0, 0, 0).color(holderColor);
					consumer.vertex(entry, x0, y0, 0).color(holderColor);
					consumer.vertex(entry, x1, y1, 0).color(holderColor);
				}
			}
		);

		matrixStack.pop();



		queue.submitCustom(
			matrixStack,
			SevenElementsRenderLayers.getVerdantDew(EntityVerdantDewRenderer.EMPTY_TEXTURE),
			(entry, consumer) -> {
				consumer.vertex(entry, 0, 0, 0).texture(0f, 1f).color(1f, 1f, 1f, alpha);
				consumer.vertex(entry, 1, 0, 0).texture(1f, 1f).color(1f, 1f, 1f, alpha);
				consumer.vertex(entry, 1, 1, 0).texture(1f, 0f).color(1f, 1f, 1f, alpha);
				consumer.vertex(entry, 0, 1, 0).texture(0f, 0f).color(1f, 1f, 1f, alpha);
			}
		);



		final float progress = (float) MathHelper.clamp(dewProgress, 0, 1);
		final float textureAlpha = progress < 1
			? alpha * 0.6f
			: alpha;
		final float color = progress < 1
			? 1f
			: glowMultiplier * 1f;

		queue.submitCustom(
			matrixStack,
			SevenElementsRenderLayers.getVerdantDew(EntityVerdantDewRenderer.DEW_TEXTURE),
			(entry, consumer) -> {
				consumer.vertex(entry, 0, 0, 0).texture(0f, 1f).color(color, color, color, textureAlpha);
				consumer.vertex(entry, 1, 0, 0).texture(1f, 1f).color(color, color, color, textureAlpha);
				consumer.vertex(entry, 1, progress, 0).texture(1f, 1f - progress).color(color, color, color, textureAlpha);
				consumer.vertex(entry, 0, progress, 0).texture(0f, 1f - progress).color(color, color, color, textureAlpha);
			}
		);

		matrixStack.pop();
	}

	public static class State {
		private long animationStart = -1;
		private float animationTick = 0;
		private int consumedVerdantDew;
		private double verdantDew;
		private double prevVerdantDew;
		private long fadeAnimationStart = -1;
		private float fadeAnimationTick = 0;
		private long time;

		public static State createOrUpdate(final LivingEntity entity, final float tickDelta) {
			final State state = EntityVerdantDewRenderer.STATE_MAP.computeIfAbsent(entity, e -> new State());
			final ElementComponent component = ElementComponent.KEY.get(entity);
			final double verdantDew = component.getVerdantDew().getAmountProgress(tickDelta);

			final long time = entity.getEntityWorld().getTime();

			state.animationTick = state.animationStart > 0
				? (time + tickDelta) - state.animationStart
				: 0;

			state.fadeAnimationTick = state.fadeAnimationStart > 0
				? (time + tickDelta) - state.fadeAnimationStart
				: 0;

			state.prevVerdantDew = state.verdantDew;
			state.verdantDew = verdantDew;
			state.time = time;

			return state;
		}
	}
}
