package io.github.xrickastley.sevenelements.gui.hud;

import com.mojang.blaze3d.systems.RenderSystem;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementalAttributeComponent;
import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent.VerdantDew;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.util.Ease;
import io.github.xrickastley.sevenelements.util.ScreenRescaler;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartWorldTick;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;

public class VerdantDewHudElement implements HudRenderCallback, StartWorldTick {
	private static final Identifier DEW_TEXTURE = SevenElements.identifier("textures/gui/sprites/hud/verdant_dew.png");
	private static final Identifier EMPTY_TEXTURE = SevenElements.identifier("textures/gui/sprites/hud/verdant_dew_empty.png");
	private static final ScreenRescaler RESCALER = new ScreenRescaler(1920, 1080);
	private static final int ELEMENT_X_SHIFT = 7;
	private static final int ELEMENT_Y_SHIFT = 3;
	private static final int SIZE = 12;
	private static final int SHIFT = 14;
	private static final float DEW_ALPHA_FILLED = 0.8f;
	private static final float DEW_ALPHA_UNFILLED = VerdantDewHudElement.DEW_ALPHA_FILLED / 2f;
	private static final float MAX_ALPHA = 1f;
	private static final float FILLED_MAX_ALPHA_DIFF = VerdantDewHudElement.MAX_ALPHA - VerdantDewHudElement.DEW_ALPHA_FILLED;
	private static final int GLOW_ANIMATION_STARTUP = 2;
	private static final int GLOW_ANIMATION_DURATION = 5;
	private static final int CONSUME_ANIMATION_DURATION = 10;

	private int animationDuration;
	private int consumedVerdantDew;
	private double prevVerdantDew;

	@Override
	public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
		final MinecraftClient client = MinecraftClient.getInstance();

		final double verdantDew = ElementComponent.KEY.get(client.player)
			.getVerdantDew()
			.getAmountProgress(tickCounter.getTickDelta(false));

		if (consumedVerdantDew <= 0 && !this.shouldRender(verdantDew, client))
			return;

		final MatrixStack matrices = drawContext.getMatrices();

		matrices.push();
		RESCALER.applyTranslate(matrices, 1685, 602);
		RESCALER.applyScale(matrices, 1f);

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		drawContext.drawTexture(RenderLayer::getGuiTextured, SevenElements.identifier("textures/gui/sprites/hud/background.png"), 0, 0, 0, 0, 54, 18, 108, 36, 108, 36);

		matrices.push();
		matrices.translate(VerdantDewHudElement.ELEMENT_X_SHIFT, VerdantDewHudElement.ELEMENT_Y_SHIFT, 0);

		if (this.animationDuration > 0 || this.prevVerdantDew > verdantDew)
			this.renderConsumed(drawContext, tickCounter);
		else
			this.renderStandard(drawContext, tickCounter);

		matrices.pop();
		matrices.pop();

		this.prevVerdantDew = verdantDew;
	}

	@Override
	public void onStartTick(ClientWorld world) {
		if (this.animationDuration > 0) {
			this.animationDuration--;

			if (this.animationDuration <= 0)
				this.consumedVerdantDew = 0;
		}
	}

	private boolean shouldRender(double verdantDew, MinecraftClient client) {
		boolean hasMoonsignAttribute = false;
		boolean hasDendroInfusedElement = false;

		for (int i = 0; i < PlayerInventory.getHotbarSize(); i += 1) {
			final ItemStack stack = client.player.getInventory().getStack(i);

			if (ElementalAttributeComponent.hasAttribute(stack, ElementalAttributes.MOONSIGN))
				hasMoonsignAttribute = true;

			if (ElementalInfusionComponent.hasInfusion(stack, Element.DENDRO))
				hasDendroInfusedElement = true;

			if (hasMoonsignAttribute && hasDendroInfusedElement)
				break;
		}

		return hasMoonsignAttribute && (hasDendroInfusedElement || verdantDew > 0);
	}

	private void renderStandard(DrawContext drawContext, RenderTickCounter tickCounter) {
		final MinecraftClient client = MinecraftClient.getInstance();

		final ElementComponent component = ElementComponent.KEY.get(client.player);
		final double verdantDew = component
			.getVerdantDew()
			.getAmountProgress(tickCounter.getTickDelta(false));

		for (int i = 0; i < VerdantDew.MAX_VERDANT_DEW; i++)
			this.renderVerdantDew(drawContext, VerdantDewHudElement.SHIFT * i, (float) MathHelper.clamp(verdantDew - i, 0, 1));
	}

	private void renderConsumed(DrawContext drawContext, RenderTickCounter tickCounter) {
		final MinecraftClient client = MinecraftClient.getInstance();
		final MatrixStack matrices = drawContext.getMatrices();

		final ElementComponent component = ElementComponent.KEY.get(client.player);
		final double verdantDew = component
			.getVerdantDew()
			.getAmountProgress(tickCounter.getTickDelta(false));

		if (this.prevVerdantDew > verdantDew && this.animationDuration > 0)
			this.consumedVerdantDew += (int) Math.rint(this.prevVerdantDew - verdantDew);

		if (this.animationDuration <= 0) {
			this.animationDuration = VerdantDewHudElement.CONSUME_ANIMATION_DURATION;
			this.consumedVerdantDew = (int) Math.rint(this.prevVerdantDew - verdantDew);
		}

		this.enableTransformedScissor(drawContext, 0, 0, VerdantDewHudElement.SHIFT * 3, VerdantDewHudElement.SIZE);

		final float progress = VerdantDewHudElement.CONSUME_ANIMATION_DURATION - this.animationDuration + tickCounter.getTickDelta(false);

		int x = 0;

		if (progress > VerdantDewHudElement.GLOW_ANIMATION_DURATION) {
			final float xShift = VerdantDewHudElement.SHIFT * this.consumedVerdantDew * -MathHelper.getLerpProgress(progress, VerdantDewHudElement.GLOW_ANIMATION_DURATION, VerdantDewHudElement.CONSUME_ANIMATION_DURATION);

			matrices.push();
			matrices.translate(xShift, 0, 0);
		}

		if (progress < VerdantDewHudElement.GLOW_ANIMATION_DURATION) {
			for (int i = 0; i < this.consumedVerdantDew; i++, x += VerdantDewHudElement.SHIFT) {
				final float alpha = progress < 2
					? VerdantDewHudElement.DEW_ALPHA_FILLED + (VerdantDewHudElement.FILLED_MAX_ALPHA_DIFF * Ease.IN_QUART.clampedLerpProgress(progress, 0f, VerdantDewHudElement.GLOW_ANIMATION_STARTUP))
					: 1.0f - Ease.OUT_QUAD.clampedLerpProgress(progress, VerdantDewHudElement.GLOW_ANIMATION_STARTUP, VerdantDewHudElement.GLOW_ANIMATION_DURATION);

				RenderSystem.setShaderColor(1f, 1f, 1f, alpha);

				drawContext.drawTexture(RenderLayer::getGuiTextured, VerdantDewHudElement.DEW_TEXTURE, VerdantDewHudElement.SIZE, VerdantDewHudElement.SIZE, x, 0, 0, 0, 32, 32, 32, 32);

				RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
			}
		} else {
			x += VerdantDewHudElement.SHIFT * this.consumedVerdantDew;
		}

		for (int i = 0; i < VerdantDew.MAX_VERDANT_DEW; i++, x += VerdantDewHudElement.SHIFT)
			this.renderVerdantDew(drawContext, x, (float) MathHelper.clamp(verdantDew - i, 0, 1));

		if (progress > VerdantDewHudElement.GLOW_ANIMATION_DURATION)
			matrices.pop();

		drawContext.disableScissor();
	}

	private void renderVerdantDew(DrawContext drawContext, int x, float progress) {
		drawContext.drawTexture(RenderLayer::getGuiTextured, VerdantDewHudElement.EMPTY_TEXTURE, x, 0, 0, 0, VerdantDewHudElement.SIZE, VerdantDewHudElement.SIZE, 32, 32, 32, 32);

		final int dy2 = (int) (VerdantDewHudElement.SIZE * progress);
		final int color = progress < 1
			? ColorHelper.channelFromFloat(VerdantDewHudElement.DEW_ALPHA_UNFILLED) << 24 | 0xffffff
			: ColorHelper.channelFromFloat(VerdantDewHudElement.DEW_ALPHA_FILLED) << 24 | 0xffffff;

		drawContext.drawTexture(RenderLayer::getGuiTextured, VerdantDewHudElement.DEW_TEXTURE, x, VerdantDewHudElement.SIZE - dy2, 0, 32 * (1 - progress), VerdantDewHudElement.SIZE, dy2, 32, (int) (32 * progress), 32, 32, color);
	}

	private void enableTransformedScissor(DrawContext drawContext, float x, float y, float dx, float dy) {
		final Matrix4f matrix = drawContext.getMatrices().peek().getPositionMatrix();

		final Vector3f origin = matrix.transformPosition(x, y, 0, new Vector3f());
		final Vector3f target = matrix.transformPosition(x + dx, y + dy, 0, new Vector3f());

		drawContext.enableScissor(
			(int) Math.floor(origin.x),
			(int) Math.floor(origin.y),
			(int) Math.ceil(target.x),
			(int) Math.ceil(target.y)
		);
	}
}
