package io.github.xrickastley.sevenelements.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;

import org.joml.Quaternionf;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.entity.MoondriftFormationEntity;
import io.github.xrickastley.sevenelements.renderer.entity.model.SingleMoondriftFormationEntityModel;
import io.github.xrickastley.sevenelements.renderer.entity.state.MoondriftFormationEntityState;
import io.github.xrickastley.sevenelements.util.MathHelper2;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class MoondriftFormationEntityRenderer extends SevenElementsEntityRenderer<MoondriftFormationEntity, MoondriftFormationEntityState, SingleMoondriftFormationEntityModel> {
	public MoondriftFormationEntityRenderer(EntityRendererProvider.Context context) {
		super(
			context,
			MoondriftFormationEntityRenderer.createModel(context)
		);
	}

	private static SingleMoondriftFormationEntityModel createModel(EntityRendererProvider.Context context) {
		return new SingleMoondriftFormationEntityModel(context.bakeLayer(SingleMoondriftFormationEntityModel.MODEL_LAYER));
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
	public void extractRenderState(MoondriftFormationEntity entity, MoondriftFormationEntityState state, float tickDelta) {
		super.extractRenderState(entity, state, tickDelta);

		state.lightCoords = 0xffffff;
		state.duration = entity.getDuration() + tickDelta;
		state.maxDuration = entity.getMaxDuration();
		state.rotation = entity.getRotationVector();
		state.position = entity.position();
	}

	@Override
	public void submit(MoondriftFormationEntityState renderState, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
		this.shadowStrength = 0f;
		this.shadowRadius = 0f;

		final float delta = Math.max(renderState.duration, Math.min(renderState.ageInTicks, 10));
		final float progress = MathHelper2.clampedLerpProgress(Math.min(delta, renderState.maxDuration - delta), 0, 7);

		matrices.pushPose();
		matrices.scale(1, progress, 1);

		for (int i = 0; i < 3; i++) {
			final Vec2 rotation = new Vec2(0, renderState.rotation.y + (i * 120f));
			final Vec3 position = MathHelper2.absoluteFromLooking(renderState.position, new Vec3(0, 0, 5), rotation).subtract(renderState.position);

			matrices.pushPose();
			matrices.translate(position.x, position.y, position.z);
			matrices.mulPose(new Quaternionf().rotateY((float) Math.atan(position.x / position.z)));

			super.submit(renderState, matrices, queue, cameraState);

			matrices.popPose();
		}

		matrices.popPose();
	}

	@Override
	protected boolean affectedByCulling(MoondriftFormationEntity entity) {
		return false;
	}
}
