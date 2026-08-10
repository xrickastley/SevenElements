package io.github.xrickastley.sevenelements.renderer.entity;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.entity.SevenElementsEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public abstract class SevenElementsEntityRenderer<T extends SevenElementsEntity, M extends EntityModel<T>> 
	extends EntityRenderer<T> 
	implements FeatureRendererContext<T, M>
{
	protected M model;
	protected final List<FeatureRenderer<T, M>> features = new ArrayList<>();

	public SevenElementsEntityRenderer(EntityRendererFactory.Context ctx, M model) {
		super(ctx);

		this.model = model;
	}

	protected final boolean addFeature(FeatureRenderer<T, M> feature) {
		return this.features.add(feature);
	}

	@Override
	public M getModel() {
		return this.model;
	}

	@Override
	public void render(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();

		float n = this.getAnimationProgress(entity, tickDelta);
		matrices.scale(-1.0F, -1.0F, 1.0F);
		this.scale(entity, matrices, tickDelta);
		matrices.translate(0.0F, -1.501F, 0.0F);
		float o = 0.0F;
		float p = 0.0F;

		this.model.animateModel(entity, p, o, tickDelta);
		this.model.setAngles(entity, p, o, n, 0, 0);
		MinecraftClient minecraftClient = MinecraftClient.getInstance();
		boolean bl = this.isVisible(entity);
		boolean bl2 = !bl && !entity.isInvisibleTo(minecraftClient.player);
		boolean bl3 = minecraftClient.hasOutline(entity);
		RenderLayer renderLayer = this.getRenderLayer(entity, bl, bl2, bl3);
		if (renderLayer != null) {
			VertexConsumer vertexConsumer = vertexConsumers.getBuffer(renderLayer);
			int q = getOverlay(entity, this.getAnimationCounter(entity, tickDelta));
			this.model.render(matrices, vertexConsumer, light, q, bl2 ? 654311423 : -1);
		}

		if (!entity.isSpectator()) {
			for (FeatureRenderer<T, M> featureRenderer : this.features) {
				featureRenderer.render(matrices, vertexConsumers, light, entity, p, o, tickDelta, n, 0, 0);
			}
		}

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	/**
	 * Gets the render layer appropriate for rendering the passed entity. Returns null if the entity should not be rendered.
	 */
	protected @Nullable RenderLayer getRenderLayer(T entity, boolean showBody, boolean translucent, boolean showOutline) {
		Identifier identifier = this.getTexture(entity);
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
	public static int getOverlay(SevenElementsEntity entity, float whiteOverlayProgress) {
		return OverlayTexture.packUv(OverlayTexture.getU(whiteOverlayProgress), 10);
	}

	protected boolean isVisible(T entity) {
		return !entity.isInvisible();
	}

	/**
	 * This value is passed to other methods when calculating angles for animation.
	 * It's typically just the sum of the entity's age (in ticks) and the passed in tickDelta.
	 */
	protected float getAnimationProgress(T entity, float tickDelta) {
		return entity.age + tickDelta;
	}

	protected float getAnimationCounter(T entity, float tickDelta) {
		return 0.0F;
	}

	protected void scale(T entity, MatrixStack matrices, float amount) {}

	@Override
	protected void renderLabelIfPresent(T entity, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float tickDelta) {}
}
