package io.github.xrickastley.sevenelements.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.util.ClientConfig;
import io.github.xrickastley.sevenelements.util.Color;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.Ease;
import io.github.xrickastley.sevenelements.util.TextHelper;
import io.github.xrickastley.sevenelements.util.polyfill.rendering.WorldRenderContext;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class WorldTextRenderer {
	private final List<TextEntry> entries = new ArrayList<>();

	public void render(WorldRenderContext context) {
		final Camera camera = context.camera();
		final PoseStack matrixStack = new PoseStack();

		matrixStack.pushPose();

		// Implement legacy WorldRenderer#renderWorld transforms.
		matrixStack.mulPose(Axis.XP.rotationDegrees(camera.xRot()));
		matrixStack.mulPose(Axis.YP.rotationDegrees(camera.yRot() + 180.0F));

		entries.forEach(entry -> entry.render(camera, context.tickCounter().getGameTimeDeltaPartialTick(false), matrixStack));

		matrixStack.popPose();
	}

	public void tick(ClientLevel world) {
		if (!world.tickRateManager().runsNormally())
			return;

		entries.forEach(TextEntry::tick);
		entries.removeIf(TextEntry::shouldRemove);
	}

	public WorldTextRenderer addEntry(TextEntry entry) {
		this.entries.add(entry);

		return this;
	}

	public static void drawText(final Camera camera, final PoseStack matrices, final MultiBufferSource vertexConsumers, final FormattedCharSequence text, final double x, final double y, final double z, final int color, final float size, final boolean center, final float offset, final boolean visibleThroughObjects) {
		final Minecraft client = Minecraft.getInstance();
		final Font textRenderer = client.font;
		final ClientConfig config = ClientConfig.get();

		final double d = camera.position().x;
		final double e = camera.position().y;
		final double f = camera.position().z;

		final float scale = (float) (size * config.rendering.text.globalTextScale);

		matrices.pushPose();
		matrices.translate((float) (x - d), (float) (y - e), (float) (z - f));
		matrices.mulPose(new Matrix4f().rotation(camera.rotation()));
		matrices.scale(scale, -scale, scale);

		float g = center ? (-textRenderer.width(text) / 2.0f) : 0.0f;
		g -= offset / size;

		textRenderer.drawInBatch(text, g, 0.0f, color, false, matrices.last().pose(), vertexConsumers, visibleThroughObjects ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL, 0, 15728880);

		matrices.popPose();
	}

	public static abstract class TextEntry {
		protected static final int MAX_AGE = 20;
		protected static final int FADE_IN_TILL_AGE = 1;
		protected static final int FADE_START_AGE = 14;
		protected static final int FLOAT_TILL_AGE = 20;
		protected static final float FLOAT_FACTOR = 0.1f;
		protected static final int SCALE_TILL_AGE = 7;
		protected static final double SCALE_START = 2.50;
		protected static final double SCALE_END = 0.75;
		protected static final float SCALE_FACTOR = 0.04f;

		protected final Component text;
		protected final Vec3 pos;
		protected final Color color;
		protected final int maxAge;
		protected int age;

		TextEntry(Component text, Vec3 pos, Color color) {
			this(text, pos, color, TextEntry.MAX_AGE);
		}

		TextEntry(Component text, Vec3 pos, Color color, int maxAge) {
			this.text = text;
			this.pos = pos;
			this.color = color;
			this.maxAge = maxAge;
			this.age = 0;
		}

		protected double getAlpha(final float deltaTime) {
			return deltaTime < TextEntry.FADE_IN_TILL_AGE
				? Math.min(1.0f, Mth.inverseLerp(deltaTime, 0, TextEntry.FADE_IN_TILL_AGE))
				: Math.max(0.0f, 1 - Mth.inverseLerp(deltaTime, TextEntry.FADE_START_AGE, TextEntry.MAX_AGE));
		}

		protected double getScale(final float deltaTime) {
			return Ease.OUT_SINE.clampedLerp(deltaTime / TextEntry.SCALE_TILL_AGE, 2.5, 0.75) * TextEntry.SCALE_FACTOR;
		}

		protected double getFloatOffset(final float deltaTime) {
			return Ease.OUT_SINE.clampedLerpProgress(deltaTime, 0, TextEntry.FLOAT_TILL_AGE) * TextEntry.FLOAT_FACTOR;
		}

		protected void render(Camera camera, float tickDelta, PoseStack matrices) {
			final Minecraft client = Minecraft.getInstance();
			final MultiBufferSource.BufferSource immediate = client.renderBuffers().bufferSource();

			final float deltaTime = age + tickDelta;

			final double alpha = this.getAlpha(deltaTime);
			final double scale = this.getScale(deltaTime);
			final double floatOffset = this.getFloatOffset(deltaTime);

			if (alpha <= 0 || scale <= 0) return;

			final double x = this.pos.x;
			final double y = this.pos.y + floatOffset - (scale - 1) / 2;
			final double z = this.pos.z;

			final int color = this.color
				.multiply(1, 1, 1, alpha)
				.asARGB();

			WorldTextRenderer.drawText(camera, matrices, immediate, this.text.getVisualOrderText(), x, y, z, color, (float) scale, true, 0f, true);

			immediate.endBatch();
		}

		protected void tick() {
			this.age++;
		}

		protected boolean shouldRemove() {
			return this.age > this.maxAge;
		}
	}

	public static final class ReactionTextEntry extends TextEntry {
		public ReactionTextEntry(ElementalReaction reaction, Vec3 pos) {
			super(reaction.getText(), pos, Colors.WHITE);
		}
	}

	public static final class DamageTextEntry extends TextEntry {
		private final double scale;

		public DamageTextEntry(double amount, Vec3 pos, Style style, double scale) {
			super(DamageTextEntry.asText(amount, style), pos, Colors.WHITE);

			this.scale = scale;
		}

		private static Component asText(double amount, Style style) {
			final ClientConfig config = ClientConfig.get();
			final String damageFormat = config.developer.commafyDamage
				? "%,.0f"
				: "%.0f";

			return TextHelper.font(String.format(damageFormat, Math.max(amount, 1)), TextHelper.GENSHIN_FONT)
				.setStyle(style);
		}

		@Override
		protected double getScale(float deltaTime) {
			return super.getScale(deltaTime) * this.scale;
		}
	}
}
