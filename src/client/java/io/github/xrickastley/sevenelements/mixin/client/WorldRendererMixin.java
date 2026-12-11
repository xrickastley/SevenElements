
package io.github.xrickastley.sevenelements.mixin.client;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.events.WorldRenderEnd;
import io.github.xrickastley.sevenelements.renderer.SevenElementsRenderLayers;
import io.github.xrickastley.sevenelements.util.polyfill.rendering.WorldRenderContext;
import io.github.xrickastley.sevenelements.util.polyfill.rendering.WorldRenderContextImpl;
import io.github.xrickastley.sevenelements.util.polyfill.rendering.WorldRendererHooks;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.world.ClientWorld;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin implements WorldRendererHooks {
	@Shadow
	@Nullable
	private ClientWorld world;

	@Unique
	private final WorldRenderContextImpl sevenelements$worldRenderContext = new WorldRenderContextImpl();

	@Override
	@Unique
	public WorldRenderContext sevenelements$getWorldRenderContext() {
		return this.sevenelements$worldRenderContext;
	}

	@WrapOperation(
		method = "method_62214",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;draw(Lnet/minecraft/client/render/RenderLayer;)V"
		)
	)
	private void drawCustomGlintLayers(VertexConsumerProvider.Immediate instance, RenderLayer layer, Operation<Void> original) {
		// could technically make this an event, but I don't really need it right now
		if (layer == RenderLayers.armorEntityGlint()) {
			SevenElementsRenderLayers.armorEntityElementGlint()
				.getResults()
				.forEach(instance::draw);
		} else if (layer == RenderLayers.glint()) {
			SevenElementsRenderLayers.staticElementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
			SevenElementsRenderLayers.elementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
		} else if (layer == RenderLayers.entityGlint()) {
			SevenElementsRenderLayers.staticEntityElementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
			SevenElementsRenderLayers.entityElementGlint()
				.getResults()
				.stream()
				.forEach(instance::draw);
		}
	}

	@Inject(
		method = "render",
		at = @At("HEAD")
	)
	private void beforeRender(ObjectAllocator allocator, RenderTickCounter tickCounter, boolean renderBlockOutline, Camera camera, Matrix4f positionMatrix, Matrix4f matrix4f, Matrix4f projectionMatrix, GpuBufferSlice fogBuffer, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
		this.sevenelements$worldRenderContext
			.prepare(((WorldRenderer)(Object) this), tickCounter, camera, world);
	}

	@Inject(
		method = "render",
		at = @At("RETURN")
	)
	private void afterRender(CallbackInfo ci) {
		WorldRenderEnd.EVENT.invoker().onWorldRenderEnd(this.sevenelements$worldRenderContext);
	}
}
