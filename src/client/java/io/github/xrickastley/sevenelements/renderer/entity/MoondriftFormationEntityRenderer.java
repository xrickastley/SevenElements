package io.github.xrickastley.sevenelements.renderer.entity;

import org.joml.Quaternionf;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.entity.MoondriftFormationEntity;
import io.github.xrickastley.sevenelements.renderer.entity.model.SingleMoondriftFormationEntityModel;
import io.github.xrickastley.sevenelements.renderer.entity.state.MoondriftFormationEntityState;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class MoondriftFormationEntityRenderer extends SevenElementsEntityRenderer<MoondriftFormationEntity, MoondriftFormationEntityState, SingleMoondriftFormationEntityModel> {
	public MoondriftFormationEntityRenderer(EntityRendererFactory.Context context) {
		super(
			context,
			MoondriftFormationEntityRenderer.createModel(context)
		);
	}

	private static SingleMoondriftFormationEntityModel createModel(EntityRendererFactory.Context context) {
		return new SingleMoondriftFormationEntityModel(context.getPart(SingleMoondriftFormationEntityModel.MODEL_LAYER));
	}

	@Override
	public Identifier getTexture(MoondriftFormationEntityState state) {
		return SevenElements.identifier("textures/entity/moondrift_formation/moondrift.png");
	}

	@Override
	public MoondriftFormationEntityState createRenderState() {
		return new MoondriftFormationEntityState();
	}

	@Override
	public void updateRenderState(MoondriftFormationEntity entity, MoondriftFormationEntityState state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);

		state.duration = entity.getDuration() + tickDelta;
		state.maxDuration = entity.getMaxDuration();
		state.rotation = entity.getRotationClient();
		state.position = entity.getPos();
	}

	@Override
	public void render(MoondriftFormationEntityState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		this.shadowOpacity = 0f;
		this.shadowRadius = 0f;

		final float delta = Math.max(state.duration, Math.min(state.age, 10));
		final float progress = MathHelper2.clampedLerpProgress(Math.min(delta, state.maxDuration - delta), 0, 7);

		matrices.push();
		matrices.scale(1, progress, 1);

		for (int i = 0; i < 3; i++) {
			final Vec2f rotation = new Vec2f(0, state.rotation.y + (i * 120f));
			final Vec3d position = MathHelper2.absoluteFromLooking(state.position, new Vec3d(0, 0, 5), rotation).subtract(state.position);

			matrices.push();
			matrices.translate(position.x, position.y, position.z);
			matrices.multiply(new Quaternionf().rotateY((float) Math.atan(position.x / position.z)));

			super.render(state, matrices, vertexConsumers, 0xffffff);

			matrices.pop();
		}

		matrices.pop();
	}

	@Override
	protected boolean canBeCulled(MoondriftFormationEntity entity) {
		return false;
	}
}
