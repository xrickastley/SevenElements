package io.github.xrickastley.sevenelements.renderer.entity.model;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.entity.MoondriftFormationEntity;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;

public class SingleMoondriftFormationEntityModel extends EntityModel<MoondriftFormationEntity> {
	public static final EntityModelLayer MODEL_LAYER = new EntityModelLayer(SevenElements.identifier("moondrift_formation"), "all");

	private final ModelPart base;
	private final ModelPart holder;
	private final ModelPart moon;

	public SingleMoondriftFormationEntityModel(ModelPart root) {
		super(RenderLayer::getEntityTranslucent);

		this.base = root.getChild("base");
		this.holder = root.getChild("holder");
		this.moon = root.getChild("moon");
	}

	public static TexturedModelData getTexturedModelData() {
		final ModelData modelData = new ModelData();
		final ModelPartData modelPartData = modelData.getRoot();
		final ModelPartData base = modelPartData.addChild("base", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 25.0F, 0.0F));

		base.addChild("base_cube1", ModelPartBuilder.create().uv(14, 29).cuboid(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6109F));
		base.addChild("base_cube2", ModelPartBuilder.create().uv(14, 29).cuboid(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, -2.3078F, -0.8134F, 2.1538F));
		base.addChild("base_cube3", ModelPartBuilder.create().uv(14, 29).cuboid(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 2.3595F, 0.7887F, 2.1909F));

		modelPartData.addChild(
			"holder",
			ModelPartBuilder.create()
				.uv(14, 25).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 3.0F, 1.0F)
				.uv(12, 23).cuboid(-1.5F, -6.0F, -0.5F, 3.0F, 1.0F, 1.0F)
				.uv(7, 22).cuboid(1.5F, -7.0F, -0.5F, 2.0F, 1.0F, 1.0F)
				.uv(19, 22).cuboid(-3.5F, -7.0F, -0.5F, 2.0F, 1.0F, 1.0F)
				.uv(24, 21).cuboid(-4.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F)
				.uv(4, 21).cuboid(3.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F),
			ModelTransform.pivot(0.0F, 24.0F, 0.0F)
		);

		modelPartData.addChild(
			"moon",
			ModelPartBuilder.create()
				.uv(12, 16).cuboid(-0.5F, 0.0F, -0.5F, 3.0F, 2.0F, 1.0F)
				.uv(7, 2).cuboid(3.5F, -9.0F, -0.5F, 1.0F, 1.0F, 1.0F)
				.uv(4, 3).cuboid(4.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F)
				.uv(0, 4).cuboid(5.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.uv(0, 11).cuboid(5.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.uv(4, 11).cuboid(4.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F)
				.uv(8, 12).cuboid(3.5F, -2.0F, -0.5F, 1.0F, 1.0F, 1.0F)
				.uv(24, 12).cuboid(-3.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.uv(27, 10).cuboid(-4.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.uv(10, 1).cuboid(2.5F, -10.0F, -0.5F, 2.0F, 1.0F, 1.0F)
				.uv(0, 7).cuboid(5.5F, -6.0F, -0.5F, 2.0F, 3.0F, 1.0F)
				.uv(7, 14).cuboid(2.5F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F)
				.uv(19, 14).cuboid(-2.5F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F),
			ModelTransform.pivot(-1.0F, 14.0F, 0.0F)
		);

		return TexturedModelData.of(modelData, 32, 32);
	}

	@Override
	public void setAngles(MoondriftFormationEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
		this.base.render(matrices, vertices, light, overlay, red, green, blue, alpha);
		this.holder.render(matrices, vertices, light, overlay, red, green, blue, alpha);
		this.moon.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}
