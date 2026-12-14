package io.github.xrickastley.sevenelements.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import io.github.xrickastley.sevenelements.renderer.ElementGlintRenderer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFeatureRenderer.class)
public abstract class ItemFeatureRendererMixin extends RenderTypeFeatureRenderer<ItemFeatureRenderer.Submit> {
	@Shadow
	@Final
	private QuadInstance quadInstance;

	@Unique
	private static boolean mymod$isTranslucentSubmit(final ItemFeatureRenderer.Submit submit) {
		// ItemQuads.split puts only itemRenderType().hasBlending() quads into a translucent Submit,
		// so every quad in a Submit agrees; this is also what decides OIT.
		final List<BakedQuad> quads = submit.quads();
		return !quads.isEmpty() && quads.getFirst().materialInfo().itemRenderType().hasBlending();
	}

	@Inject(
		method = "buildGroup", 
		at = @At("TAIL")
	)
	private void addFoilGroup(FeatureFrameContext context, List<ItemFeatureRenderer.Submit> submits, CallbackInfo ci) {
		for (final ItemFeatureRenderer.Submit submit : submits) {
			this.sevenelements$prepareStaticFoilSubmit(submit);
		}
	}

	@Unique
	private void sevenelements$prepareStaticFoilSubmit(ItemFeatureRenderer.Submit submit) {
		if (!submit.sevenelements$hasElementalGlint() || submit.sevenelements$hasAttunementGlint())
			return;

		this.quadInstance.setLightCoords(submit.lightCoords());
		this.quadInstance.setOverlayCoords(submit.overlayCoords());
		this.quadInstance.setColor(ItemFeatureRenderer.NO_TINT);

		for (final BakedQuad quad : submit.quads()) {
			ElementGlintRenderer.STATIC_GLINT
				.getVertexConsumer(this::getVertexBuilder, submit)
				.putBakedQuad(submit.pose(), quad, this.quadInstance);
		}
	}

	@WrapOperation(
		method = "prepareMainSubmit",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer;getVertexBuilder(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
		)
	)
	private VertexConsumer renderCustomGlint$replace(ItemFeatureRenderer instance, RenderType renderType, Operation<VertexConsumer> original, @Local(argsOnly = true) ItemFeatureRenderer.Submit submit, @Local BakedQuad quad) {
        return submit.sevenelements$hasAttunementGlint()
            ? ElementGlintRenderer
                .getItemGlintLayer(quad.materialInfo(), submit)
                .getVertexConsumer(this::getVertexBuilder, submit)
            : original.call(instance, renderType);
	}
}
