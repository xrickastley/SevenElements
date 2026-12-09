package io.github.xrickastley.sevenelements.renderer;

import com.mojang.blaze3d.systems.RenderSystem;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.util.ClientConfig;
import io.github.xrickastley.sevenelements.util.Color;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.Ease;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class WorldTextRenderer {
	private final List<TextEntry> entries = new ArrayList<>();

	public void render(WorldRenderContext context) {
		final Camera camera = context.camera();
		final MatrixStack matrixStack = new MatrixStack();

		// Implement legacy renderWorld transforms.
		matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
		matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));

		entries.forEach(entry -> entry.render(camera, context.tickCounter().getTickDelta(false), matrixStack));
	}

	public void tick(ClientWorld world) {
		if (!world.getTickManager().shouldTick())
			return;

		entries.forEach(TextEntry::tick);
		entries.removeIf(TextEntry::shouldRemove);
	}

	public WorldTextRenderer addEntry(TextEntry entry) {
		this.entries.add(entry);

		return this;
	}

	public static void drawText(final Camera camera, final MatrixStack matrices, final VertexConsumerProvider vertexConsumers, final OrderedText text, final double x, final double y, final double z, final int color, final float size, final boolean center, final float offset, final boolean visibleThroughObjects) {
		final MinecraftClient client = MinecraftClient.getInstance();
		final TextRenderer textRenderer = client.textRenderer;
		final ClientConfig config = ClientConfig.get();

		final double d = camera.getPos().x;
		final double e = camera.getPos().y;
		final double f = camera.getPos().z;

		final float scale = (float) (size * config.rendering.text.globalTextScale);

		matrices.push();
		matrices.translate((float) (x - d), (float) (y - e), (float) (z - f));
		matrices.multiplyPositionMatrix(new Matrix4f().rotation(camera.getRotation()));
		matrices.scale(scale, -scale, scale);

		float g = center ? (-textRenderer.getWidth(text) / 2.0f) : 0.0f;
		g -= offset / size;

		textRenderer.draw(text, g, 0.0f, color, false, matrices.peek().getPositionMatrix(), vertexConsumers, visibleThroughObjects ? TextLayerType.SEE_THROUGH : TextLayerType.NORMAL, 0, 15728880);

		matrices.pop();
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

		protected final Text text;
		protected final Vec3d pos;
		protected final Color color;
		protected final int maxAge;
		protected int age;

		TextEntry(Text text, Vec3d pos, Color color) {
			this(text, pos, color, TextEntry.MAX_AGE);
		}

		TextEntry(Text text, Vec3d pos, Color color, int maxAge) {
			this.text = text;
			this.pos = pos;
			this.color = color;
			this.maxAge = maxAge;
			this.age = 0;
		}

		protected double getAlpha(final float deltaTime) {
			return deltaTime < TextEntry.FADE_IN_TILL_AGE
				? Math.min(1.0f, MathHelper.getLerpProgress(deltaTime, 0, TextEntry.FADE_IN_TILL_AGE))
				: Math.max(0.0f, 1 - MathHelper.getLerpProgress(deltaTime, TextEntry.FADE_START_AGE, TextEntry.MAX_AGE));
		}

		protected double getScale(final float deltaTime) {
			return Ease.OUT_SINE.clampedLerp(deltaTime / TextEntry.SCALE_TILL_AGE, 2.5, 0.75) * TextEntry.SCALE_FACTOR;
		}

		protected double getFloatOffset(final float deltaTime) {
			return Ease.OUT_SINE.clampedLerpProgress(deltaTime, 0, TextEntry.FLOAT_TILL_AGE) * TextEntry.FLOAT_FACTOR;
		}

		protected void render(Camera camera, float tickDelta, MatrixStack matrices) {
			final MinecraftClient client = MinecraftClient.getInstance();
			final VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();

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

			RenderSystem.disableCull();
			RenderSystem.disableDepthTest();

			WorldTextRenderer.drawText(camera, matrices, immediate, this.text.asOrderedText(), x, y, z, color, (float) scale, true, 0f, true);

			immediate.draw();

			RenderSystem.enableCull();
			RenderSystem.enableDepthTest();
		}

		protected void tick() {
			this.age++;
		}

		protected boolean shouldRemove() {
			return this.age > this.maxAge;
		}
	}

	public static final class ReactionTextEntry extends TextEntry {
		public ReactionTextEntry(ElementalReaction reaction, Vec3d pos) {
			super(reaction.getText(), pos, Colors.WHITE);
		}
	}

	public static final class DamageTextEntry extends TextEntry {
		private final double scale;

		public DamageTextEntry(double amount, Vec3d pos, Style style, double scale) {
			super(DamageTextEntry.asText(amount, style), pos, Colors.WHITE);

			this.scale = scale;
		}

		private static Text asText(double amount, Style style) {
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
