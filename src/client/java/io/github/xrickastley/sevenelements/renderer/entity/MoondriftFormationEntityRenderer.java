package io.github.xrickastley.sevenelements.renderer.entity;

import org.joml.Quaternionf;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.entity.MoondriftFormationEntity;
import io.github.xrickastley.sevenelements.renderer.entity.model.SingleMoondriftFormationEntityModel;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class MoondriftFormationEntityRenderer extends SevenElementsEntityRenderer<MoondriftFormationEntity, EntityModel<MoondriftFormationEntity>> {
	public MoondriftFormationEntityRenderer(EntityRendererFactory.Context context) {
		super(
			context,
			MoondriftFormationEntityRenderer.createModel(context)
		);
	}

	private static EntityModel<MoondriftFormationEntity> createModel(EntityRendererFactory.Context context) {
		return new SingleMoondriftFormationEntityModel(context.getPart(SingleMoondriftFormationEntityModel.MODEL_LAYER));
	}

	public Identifier getTexture(MoondriftFormationEntity entity) {
		return SevenElements.identifier("textures/entity/moondrift_formation/moondrift.png");
	}

	@Override
	public void render(MoondriftFormationEntity moondrift, float yaw, float tickDelta, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int light) {
		this.shadowOpacity = 0f;
		this.shadowRadius = 0f;

		final float delta = Math.max(moondrift.getDuration(), Math.min(moondrift.age, 10)) + tickDelta;
		final float progress = MathHelper2.clampedLerpProgress(Math.min(delta, moondrift.getMaxDuration() - delta), 0, 7);

		matrixStack.push();
		matrixStack.scale(1, progress, 1);

		for (int i = 0; i < 3; i++) {
			final Vec2f rotation = new Vec2f(0, moondrift.getRotationClient().y + (i * 120f));
			final Vec3d position = MathHelper2.absoluteFromLooking(moondrift, new Vec3d(0, 0, 5), rotation).subtract(moondrift.getPos());

			matrixStack.push();
			matrixStack.translate(position.x, position.y, position.z);
			matrixStack.multiply(new Quaternionf().rotateY((float) Math.atan(position.x / position.z)));

			super.render(moondrift, yaw, tickDelta, matrixStack, vertexConsumerProvider, 0xffffff);

			matrixStack.pop();
		}

		matrixStack.pop();
	}
}
