package io.github.xrickastley.sevenelements.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.interfaces.ElementGlintAccess;
import io.github.xrickastley.sevenelements.interfaces.ElementGlintState;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public class ItemStackRenderState$LayerRenderStateMixin<T> implements ElementGlintState {
	@Shadow
	private ItemStackRenderState.FoilType foilType;

	@Inject(
		method = "clear",
		at = @At("TAIL")
	)
	private void clearGlint(CallbackInfo ci) {
		this.sevenelements$resetElementGlintState();
	}

	@WrapOperation(
		method = "submit",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/special/SpecialModelRenderer;submit(Ljava/lang/Object;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V"
		)
	)
	private void applyGlint$1(SpecialModelRenderer<?> instance, @Nullable T data, ItemDisplayContext displayContext, PoseStack matrices, SubmitNodeCollector queue, int light, int overlay, boolean glint, int i, Operation<Void> original) {
		((ElementGlintAccess) instance).sevenelements$setElementGlintState(this);
		original.call(instance, data, displayContext, matrices, queue, light, overlay, glint, i);
		((ElementGlintAccess) instance).sevenelements$setElementGlintState(null);
	}

	@WrapOperation(
		method = "submit",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitItem(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;III[ILjava/util/List;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V"
		)
	)
	private void applyGlint$2(SubmitNodeCollector instance, PoseStack matrices, ItemDisplayContext displayContext, int light, int overlay, int outlineColors, int[] tintLayers, List<BakedQuad> quads, RenderType renderLayer, ItemStackRenderState.FoilType glintType, Operation<Void> original) {
		this.sevenelements$applyElementGlintState(this.foilType);
		original.call(instance, matrices, displayContext, light, overlay, outlineColors, tintLayers, quads, renderLayer, glintType);
		this.foilType.sevenelements$resetElementGlintState();
	}
}
