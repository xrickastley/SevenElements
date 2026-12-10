package io.github.xrickastley.sevenelements.renderer.entity;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.entity.SevenElementsEntity;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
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
	public void render(S state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();

		matrices.scale(-1.0F, -1.0F, 1.0F);
		this.scale(state, matrices);
		matrices.translate(0.0F, -1.501F, 0.0F);
		this.model.setAngles(state);
		boolean visible = this.isVisible(state);
		RenderLayer renderLayer = this.getRenderLayer(state, visible, !visible, false);

		if (renderLayer != null) {
			VertexConsumer vertexConsumer = vertexConsumers.getBuffer(renderLayer);
			int j = getOverlay(state, this.getAnimationCounter(state));
			int k = !visible ? 654311423 : Colors.WHITE;
			int l = ColorHelper.mix(k, this.getMixColor(state));
			this.model.render(matrices, vertexConsumer, light, j, l);
		}

		if (this.shouldRenderFeatures(state)) {
			for (FeatureRenderer<S, M> featureRenderer : this.features) {
				featureRenderer.render(matrices, vertexConsumers, light, state, 0, 0);
			}
		}

		matrices.pop();
		super.render(state, matrices, vertexConsumers, light);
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
			return RenderLayer.getItemEntityTranslucentCull(identifier);
		} else if (showBody) {
			return this.model.getLayer(identifier);
		} else {
			return showOutline ? RenderLayer.getOutline(identifier) : null;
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
	protected void renderLabelIfPresent(S state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {}
}
