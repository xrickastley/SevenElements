package io.github.xrickastley.sevenelements.renderer.entity.model;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.renderer.entity.state.MoondriftFormationEntityState;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class SingleMoondriftFormationEntityModel extends EntityModel<MoondriftFormationEntityState> {
	public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(SevenElements.identifier("moondrift_formation"), "all");

	public SingleMoondriftFormationEntityModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucent);
	}

	public static LayerDefinition getTexturedModelData() {
		final MeshDefinition modelData = new MeshDefinition();
		final PartDefinition modelPartData = modelData.getRoot();
		final PartDefinition base = modelPartData.addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0.0F, 25.0F, 0.0F));

		base.addOrReplaceChild("base_cube1", CubeListBuilder.create().texOffs(14, 29).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6109F));
		base.addOrReplaceChild("base_cube2", CubeListBuilder.create().texOffs(14, 29).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -2.3078F, -0.8134F, 2.1538F));
		base.addOrReplaceChild("base_cube3", CubeListBuilder.create().texOffs(14, 29).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 2.3595F, 0.7887F, 2.1909F));

		modelPartData.addOrReplaceChild(
			"holder",
			CubeListBuilder.create()
				.texOffs(14, 25).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 3.0F, 1.0F)
				.texOffs(12, 23).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 1.0F, 1.0F)
				.texOffs(7, 22).addBox(1.5F, -7.0F, -0.5F, 2.0F, 1.0F, 1.0F)
				.texOffs(19, 22).addBox(-3.5F, -7.0F, -0.5F, 2.0F, 1.0F, 1.0F)
				.texOffs(24, 21).addBox(-4.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F)
				.texOffs(4, 21).addBox(3.5F, -8.0F, -0.5F, 1.0F, 1.0F, 1.0F),
			PartPose.offset(0.0F, 24.0F, 0.0F)
		);

		modelPartData.addOrReplaceChild(
			"moon",
			CubeListBuilder.create()
				.texOffs(12, 16).addBox(-0.5F, 0.0F, -0.5F, 3.0F, 2.0F, 1.0F)
				.texOffs(7, 2).addBox(3.5F, -9.0F, -0.5F, 1.0F, 1.0F, 1.0F)
				.texOffs(4, 3).addBox(4.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F)
				.texOffs(0, 4).addBox(5.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.texOffs(0, 11).addBox(5.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.texOffs(4, 11).addBox(4.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F)
				.texOffs(8, 12).addBox(3.5F, -2.0F, -0.5F, 1.0F, 1.0F, 1.0F)
				.texOffs(24, 12).addBox(-3.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.texOffs(27, 10).addBox(-4.5F, -3.0F, -0.5F, 1.0F, 2.0F, 1.0F)
				.texOffs(10, 1).addBox(2.5F, -10.0F, -0.5F, 2.0F, 1.0F, 1.0F)
				.texOffs(0, 7).addBox(5.5F, -6.0F, -0.5F, 2.0F, 3.0F, 1.0F)
				.texOffs(7, 14).addBox(2.5F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F)
				.texOffs(19, 14).addBox(-2.5F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F),
			PartPose.offset(-1.0F, 14.0F, 0.0F)
		);

		return LayerDefinition.create(modelData, 32, 32);
	}

	@Override
	public void setupAnim(MoondriftFormationEntityState state) {}
}
