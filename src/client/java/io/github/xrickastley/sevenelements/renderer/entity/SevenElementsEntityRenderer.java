package io.github.xrickastley.sevenelements.renderer.entity;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.entity.SevenElementsEntity;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

public abstract class SevenElementsEntityRenderer<T extends SevenElementsEntity, S extends EntityRenderState, M extends EntityModel<S>>
	extends EntityRenderer<T, S>
	implements FeatureRendererContext<S, M>
{
	protected M model;
	protected final List<FeatureRenderer<S, M>> features = new ArrayList<>();

	public SevenElementsEntityRenderer(EntityRendererFactory.Context ctx, M model) {
		super(ctx);

		this.model = model;
	}

	protected final boolean addFeature(FeatureRenderer<S, M> feature) {
		return this.features.add(feature);
	}

	@Override
	public M getModel() {
		return this.model;
	}

	@Override
	public void render(S renderState, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
		matrices.push();

		matrices.scale(-1.0F, -1.0F, 1.0F);
		this.scale(renderState, matrices);
		matrices.translate(0.0F, -1.501F, 0.0F);
		this.model.setAngles(renderState);
		boolean visible = this.isVisible(renderState);
		RenderLayer renderLayer = this.getRenderLayer(renderState, visible, !visible, false);

		if (renderLayer != null) {
			int i = getOverlay(renderState, this.getAnimationCounter(renderState));
			int j = !visible ? 654311423 : Colors.WHITE;
			int k = ColorHelper.mix(j, this.getMixColor(renderState));

			queue.submitModel(this.model, renderState, matrices, renderLayer, renderState.light, i, k, null, renderState.outlineColor, null);
		}

		if (this.shouldRenderFeatures(renderState)) {
			this.model.setAngles(renderState);
			for (FeatureRenderer<S, M> featureRenderer : this.features) {
				featureRenderer.render(matrices, queue, renderState.light, renderState, 0, 0);
			}
		}

		matrices.pop();
		super.render(renderState, matrices, queue, cameraState);
	}

	protected boolean shouldRenderFeatures(S state) {
		return true;
	}

	protected int getMixColor(S state) {
		return -1;
	}

	public abstract Identifier getTexture(S state);

	/**
	 * Gets the render layer appropriate for rendering the passed entity. Returns null if the entity should not be rendered.
	 */
	protected @Nullable RenderLayer getRenderLayer(S state, boolean showBody, boolean translucent, boolean showOutline) {
		Identifier identifier = this.getTexture(state);
		if (translucent) {
			return RenderLayers.itemEntityTranslucentCull(identifier);
		} else if (showBody) {
			return this.model.getLayer(identifier);
		} else {
			return showOutline ? RenderLayers.outlineNoCull(identifier) : null;
		}
	}

	/**
	 * {@return the packed overlay color for an entity} It is determined by the entity's death progress and whether the entity is flashing.
	 */
	public static int getOverlay(EntityRenderState state, float whiteOverlayProgress) {
		return OverlayTexture.packUv(OverlayTexture.getU(whiteOverlayProgress), 10);
	}

	protected boolean isVisible(S state) {
		return !state.invisible;
	}

	protected float getAnimationCounter(S state) {
		return 0.0F;
	}

	protected void scale(S state, MatrixStack matrices) {}

	@Override
	protected void renderLabelIfPresent(S state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraRenderState) {}
}
