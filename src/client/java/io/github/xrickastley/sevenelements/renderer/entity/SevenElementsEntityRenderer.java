package io.github.xrickastley.sevenelements.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.entity.SevenElementsEntity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;

public abstract class SevenElementsEntityRenderer<T extends SevenElementsEntity, S extends EntityRenderState, M extends EntityModel<S>>
	extends EntityRenderer<T, S>
	implements RenderLayerParent<S, M>
{
	protected M model;
	protected final List<RenderLayer<S, M>> features = new ArrayList<>();

	public SevenElementsEntityRenderer(EntityRendererProvider.Context ctx, M model) {
		super(ctx);

		this.model = model;
	}

	protected final boolean addFeature(RenderLayer<S, M> feature) {
		return this.features.add(feature);
	}

	@Override
	public M getModel() {
		return this.model;
	}

	@Override
	public void submit(S renderState, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
		matrices.pushPose();

		matrices.scale(-1.0F, -1.0F, 1.0F);
		this.scale(renderState, matrices);
		matrices.translate(0.0F, -1.501F, 0.0F);
		this.model.setupAnim(renderState);
		boolean visible = this.isVisible(renderState);
		RenderType renderLayer = this.getRenderLayer(renderState, visible, !visible, false);

		if (renderLayer != null) {
			int i = getOverlay(renderState, this.getAnimationCounter(renderState));
			int j = !visible ? 654311423 : CommonColors.WHITE;
			int k = ARGB.multiply(j, this.getMixColor(renderState));

			queue.submitModel(this.model, renderState, matrices, renderLayer, renderState.lightCoords, i, k, null, renderState.outlineColor, null);
		}

		if (this.shouldRenderFeatures(renderState)) {
			this.model.setupAnim(renderState);
			for (RenderLayer<S, M> featureRenderer : this.features) {
				featureRenderer.submit(matrices, queue, renderState.lightCoords, renderState, 0, 0);
			}
		}

		matrices.popPose();
		super.submit(renderState, matrices, queue, cameraState);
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
	protected @Nullable RenderType getRenderLayer(S state, boolean showBody, boolean translucent, boolean showOutline) {
		Identifier identifier = this.getTexture(state);
		if (translucent) {
			return RenderTypes.entityTranslucentCullItemTarget(identifier);
		} else if (showBody) {
			return this.model.renderType(identifier);
		} else {
			return showOutline ? RenderTypes.outline(identifier) : null;
		}
	}

	/**
	 * {@return the packed overlay color for an entity} It is determined by the entity's death progress and whether the entity is flashing.
	 */
	public static int getOverlay(EntityRenderState state, float whiteOverlayProgress) {
		return OverlayTexture.pack(OverlayTexture.u(whiteOverlayProgress), 10);
	}

	protected boolean isVisible(S state) {
		return !state.isInvisible;
	}

	protected float getAnimationCounter(S state) {
		return 0.0F;
	}

	protected void scale(S state, PoseStack matrices) {}

	@Override
	protected void submitNameDisplay(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {}
}
