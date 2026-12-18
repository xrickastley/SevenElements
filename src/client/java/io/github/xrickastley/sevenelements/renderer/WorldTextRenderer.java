package io.github.xrickastley.sevenelements.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.joml.Matrix4f;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.renderer.state.WorldTextState;
import io.github.xrickastley.sevenelements.util.ClientConfig;
import io.github.xrickastley.sevenelements.util.Color;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.Ease;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.TextRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class WorldTextRenderer extends SevenElementsRenderer<WorldTextState> {
	private final List<TextEntry> entries = new ArrayList<>();

	public WorldTextRenderer() {
		super(SevenElementsRenderer.CLEAR_RENDER_STATES);

		this.registerRenderStage(RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.GUI_GRAYSCALE, null)), 0, RenderType.BIG_BUFFER_SIZE, this::render);
	}

	@Override
	protected void extract(LevelExtractionContext context) {
		super.extract(context);

		this.entries
			.stream()
			.map(Functions.with(TextEntry::extract, context))
			.forEachOrdered(this::addRenderState);
	}

	private void render(LevelRenderContext context, StagedVertexBuffer stagedBuffer, WorldTextState state) {
		final Minecraft client = Minecraft.getInstance();
		final Font textRenderer = client.font;
		final ClientConfig config = ClientConfig.get();

		final Camera camera = context.gameRenderer().mainCamera();
		final PoseStack matrices = context.poseStack();

		final double d = camera.position().x;
		final double e = camera.position().y;
		final double f = camera.position().z;

		final float scale = (float) (state.size() * config.rendering.text.globalTextScale);

		matrices.pushPose();
		matrices.translate((float) (state.x() - d), (float) (state.y() - e), (float) (state.z() - f));
		matrices.mulPose(new Matrix4f().rotation(camera.rotation()));
		matrices.scale(scale, -scale, scale);

		final Font.PreparedText text = textRenderer.prepareText(state.text(), state.offset(), 0.0f, state.color(), false, true, 0);

		final Matrix4f pose = matrices.last().pose();

		text.visit(new GlyphRenderer(stagedBuffer, state.visibleThroughObjects() ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, pose));

		matrices.popPose();
	}

	@Override
	protected void tick(ClientLevel world) {
		super.tick(world);

		final Iterator<TextEntry> entryIterator = this.entries.iterator();

		while (entryIterator.hasNext()) {
			final TextEntry entry = entryIterator.next();

			entry.tick();

			if (entry.shouldRemove())
				entryIterator.remove();
		}
	}

	public WorldTextRenderer addEntry(TextEntry entry) {
		this.entries.add(entry);

		return this;
	}

	private final class GlyphRenderer implements Font.GlyphVisitor {
		private StagedVertexBuffer stagedBuffer;
		private Font.DisplayMode displayMode;
		private Matrix4f pose;
		private boolean force;

		GlyphRenderer(StagedVertexBuffer stagedBuffer, Font.DisplayMode displayMode, Matrix4f pose) {
			this.stagedBuffer = stagedBuffer;
			this.displayMode = displayMode;
			this.pose = pose;
			this.force = true;
		}

		@Override
		public void acceptRenderable(TextRenderable renderable) {
			final VertexConsumer consumer = WorldTextRenderer.this.getVertexBuilder(this.stagedBuffer, renderable.renderType(this.displayMode), force);

			this.force = false;

			renderable.render(this.pose, consumer, 0xffffff, false);
		}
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

		protected WorldTextState extract(LevelExtractionContext context) {
			final Minecraft client = Minecraft.getInstance();
			final Font textRenderer = client.font;

			final float deltaTime = age + context.deltaTracker().getGameTimeDeltaPartialTick(false);

			final double alpha = this.getAlpha(deltaTime);
			final double scale = this.getScale(deltaTime);
			final double floatOffset = this.getFloatOffset(deltaTime);

			final double x = this.pos.x;
			final double y = this.pos.y + floatOffset - (scale - 1) / 2;
			final double z = this.pos.z;

			final int color = this.color
				.multiply(1, 1, 1, alpha)
				.asARGB();

			final FormattedCharSequence text = this.text.getVisualOrderText();

			final float offset = -textRenderer.width(text) * (float) scale;

			return new WorldTextState(text, x, y, z, color, (float) scale, offset, true);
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
