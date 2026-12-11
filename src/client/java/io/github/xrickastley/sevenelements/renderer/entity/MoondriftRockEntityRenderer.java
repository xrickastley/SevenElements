package io.github.xrickastley.sevenelements.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.entity.MoondriftRockEntity;
import io.github.xrickastley.sevenelements.renderer.entity.state.MoondriftRockEntityState;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.phys.Vec3;

public final class MoondriftRockEntityRenderer extends EntityRenderer<MoondriftRockEntity, MoondriftRockEntityState> {
	public MoondriftRockEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	public Identifier getTexture() {
		return SevenElements.identifier("textures/entity/projectiles/moondrift_rock.png");
	}

	@Override
	public MoondriftRockEntityState createRenderState() {
		return new MoondriftRockEntityState();
	}

	@Override
	public void extractRenderState(MoondriftRockEntity entity, MoondriftRockEntityState state, float tickDelta) {
		super.extractRenderState(entity, state, tickDelta);

		state.yaw = entity.getViewYRot(tickDelta);
		state.pitch = entity.getViewXRot(tickDelta);
	}

	@Override
	public void submit(MoondriftRockEntityState renderState, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
		matrices.pushPose();

		matrices.mulPose(Axis.YP.rotationDegrees(renderState.yaw - 90.0f));
		matrices.mulPose(Axis.ZP.rotationDegrees(renderState.pitch));

	    matrices.scale(0.05625F, 0.05625F, 0.05625F);
	    matrices.translate(-4.0F, 0.0F, 0.0F);


	    final Vec3 a = new Vec3(-8, -8, 4);
		final Vec3 b = new Vec3(8, -8, 0);
		final Vec3 c = new Vec3(8, 8, 0);
		final Vec3 d = new Vec3(-8, 8, 4);

		queue.submitCustomGeometry(
			matrices,
			RenderTypes.entityCutout(this.getTexture()),
			(entry, consumer) -> {
				for (int u = 0; u < 4; u++) {
					entry.rotate(Axis.XP.rotationDegrees(180.0F));

					this.renderQuad(entry, consumer, a, b, c, d, 0xffffff);
					this.renderQuad(entry, consumer, d, c, b, a, 0xffffff);
				}
			}
		);

	    matrices.popPose();

		super.submit(renderState, matrices, queue, cameraState);
	}

	private void renderQuad(PoseStack.Pose entry, VertexConsumer vertexConsumer, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int light) {
		final Vec3 normal = b.subtract(a)
			.cross(d.subtract(a))
			.normalize();

		this.vertex(entry, vertexConsumer, a, 0f, 0f, normal, light);
		this.vertex(entry, vertexConsumer, b, 1f, 0f, normal, light);
		this.vertex(entry, vertexConsumer, c, 1f, 1f, normal, light);
		this.vertex(entry, vertexConsumer, d, 0f, 1f, normal, light);
	}

	private void vertex(
		PoseStack.Pose entry, VertexConsumer vertexConsumer, Vec3 position, float u, float v, Vec3 normal, int light
	) {
		vertexConsumer
			.addVertex(entry, position.toVector3f())
			.setColor(CommonColors.WHITE)
			.setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(light)
			.setNormal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
	}

	@Override
	public Vec3 getRenderOffset(MoondriftRockEntityState state) {
		return Vec3.ZERO;
	}
}
