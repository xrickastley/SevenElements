package io.github.xrickastley.sevenelements.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderLayer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.render.WorldRenderer;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
	@WrapOperation(
		method = "method_62214",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;draw(Lnet/minecraft/client/render/RenderLayer;)V"
		)
	)
	private void drawCustomGlintLayers(VertexConsumerProvider.Immediate instance, RenderLayer layer, Operation<Void> original) {
		// could technically make this an event, but I don't really need it right now
		if (layer == RenderLayer.getArmorEntityGlint()) {
			SevenElementsRenderLayer.getArmorEntityElementGlint()
				.getResults()
				.forEach(instance::draw);
		} else if (layer == RenderLayer.getGlint()) {
			SevenElementsRenderLayer.getStaticElementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
			SevenElementsRenderLayer.getElementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
		} else if (layer == RenderLayer.getEntityGlint()) {
			SevenElementsRenderLayer.getStaticEntityElementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
			SevenElementsRenderLayer.getEntityElementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
		}
	}
}
