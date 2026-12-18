package io.github.xrickastley.sevenelements.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderPipelines;

import net.minecraft.client.renderer.pipeline.RenderPipelines;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin {
	@Inject(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/Set;copyOf(Ljava/util/Collection;)Ljava/util/Set;"
		)
	)
	private static void registerPipelines(CallbackInfo ci) {
		SevenElementsRenderPipelines.register();
	}
}
