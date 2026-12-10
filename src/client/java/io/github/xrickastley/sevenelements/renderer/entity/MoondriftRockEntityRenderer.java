package io.github.xrickastley.sevenelements.renderer.entity;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.entity.MoondriftRockEntity;
import io.github.xrickastley.sevenelements.renderer.entity.state.MoondriftRockEntityState;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class MoondriftRockEntityRenderer extends EntityRenderer<MoondriftRockEntity, MoondriftRockEntityState> {
	public MoondriftRockEntityRenderer(EntityRendererFactory.Context context) {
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
	public void updateRenderState(MoondriftRockEntity entity, MoondriftRockEntityState state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);

		state.yaw = entity.getYaw(tickDelta);
		state.pitch = entity.getPitch(tickDelta);
	}

	@Override
	public void render(MoondriftRockEntityState renderState, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
		matrices.push();

		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(renderState.yaw - 90.0f));
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(renderState.pitch));

	    matrices.scale(0.05625F, 0.05625F, 0.05625F);
	    matrices.translate(-4.0F, 0.0F, 0.0F);


	    final Vec3d a = new Vec3d(-8, -8, 4);
		final Vec3d b = new Vec3d(8, -8, 0);
		final Vec3d c = new Vec3d(8, 8, 0);
		final Vec3d d = new Vec3d(-8, 8, 4);

		queue.submitCustom(
			matrices,
			RenderLayer.getEntityCutout(this.getTexture()),
			(entry, consumer) -> {
				for (int u = 0; u < 4; u++) {
					entry.rotate(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));

					this.renderQuad(entry, consumer, a, b, c, d, 0xffffff);
					this.renderQuad(entry, consumer, d, c, b, a, 0xffffff);
				}
			}
		);

	    matrices.pop();

		super.render(renderState, matrices, queue, cameraState);
	}

	private void renderQuad(MatrixStack.Entry entry, VertexConsumer vertexConsumer, Vec3d a, Vec3d b, Vec3d c, Vec3d d, int light) {
		final Vec3d normal = b.subtract(a)
			.crossProduct(d.subtract(a))
			.normalize();

		this.vertex(entry, vertexConsumer, a, 0f, 0f, normal, light);
		this.vertex(entry, vertexConsumer, b, 1f, 0f, normal, light);
		this.vertex(entry, vertexConsumer, c, 1f, 1f, normal, light);
		this.vertex(entry, vertexConsumer, d, 0f, 1f, normal, light);
	}

	private void vertex(
		MatrixStack.Entry entry, VertexConsumer vertexConsumer, Vec3d position, float u, float v, Vec3d normal, int light
	) {
		vertexConsumer
			.vertex(entry, position.toVector3f())
			.color(Colors.WHITE)
			.texture(u, v)
			.overlay(OverlayTexture.DEFAULT_UV)
			.light(light)
			.normal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
	}

	@Override
	public Vec3d getPositionOffset(MoondriftRockEntityState state) {
		return Vec3d.ZERO;
	}
}
