package io.github.xrickastley.sevenelements.renderer;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.oit.OitStage;

public class SevenElementsRenderPipelines {
	public static final RenderPipeline CIRCLE = RenderPipelines.precompiled(
		RenderPipeline
			.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withLocation(SevenElements.identifier("pipeline/circle"))
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withVertexShader("core/position_tex_color")
			.withFragmentShader("core/position_tex_color")
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
			.build(),
		RenderPassLayouts.COLOR_ONLY
	);

	public static final RenderPipeline elements(@Nullable OitStage oitStage) {
		return RenderPipelines.dynamicPipeline(
			oitStage,
			SevenElements.identifier("pipeline/elements").toString(),
			stage -> RenderPipelines.finishDynamicPipeline(
				RenderPipeline
					.builder(RenderPipelines.GLOBALS_SNIPPET)
					.withBindGroupLayout(BindGroupLayouts.PROJECTION)
					.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
					.withFragmentShader(SevenElements.identifier("core/position_tex_color"))
					.withVertexShader("core/position_tex_color")
					.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
					.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
					.withPrimitiveTopology(PrimitiveTopology.QUADS)
					.withDepthStencilState(DepthStencilState.DEFAULT)
					.withCull(false),
				"elements",
				true,
				oitStage,
				nonOitBuilder -> nonOitBuilder
					.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			)
		);
	}

	public static final RenderPipeline sphere(@Nullable OitStage oitStage) {
		return RenderPipelines.dynamicPipeline(
			oitStage,
			SevenElements.identifier("pipeline/sphere").toString(),
			stage -> RenderPipelines.finishDynamicPipeline(
				RenderPipeline
					.builder(RenderPipelines.GLOBALS_SNIPPET)
					.withBindGroupLayout(BindGroupLayouts.PROJECTION)
					.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
					.withFragmentShader("core/position_color")
					.withVertexShader("core/position_color")
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
					.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
					.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
					.withCull(false),
				"sphere",
				true,
				stage,
				nonOitBuilder -> nonOitBuilder
					.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			)
		);
	}

	public static final RenderPipeline verdantDewHolder(@Nullable OitStage oitStage) {
		return RenderPipelines.dynamicPipeline(
			oitStage,
			SevenElements.identifier("pipeline/verdant_dew/holder").toString(),
			stage -> RenderPipelines.finishDynamicPipeline(
				RenderPipeline
					.builder(RenderPipelines.GLOBALS_SNIPPET)
					.withBindGroupLayout(BindGroupLayouts.PROJECTION)
					.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
					.withFragmentShader("core/position_color")
					.withVertexShader("core/position_color")
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
					.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
					.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
					.withCull(false),
				"verdant_dew/holder",
				true,
				stage,
				nonOitBuilder -> nonOitBuilder
					.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
					.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			)
		);
	}

	public static final RenderPipeline verdantDew(@Nullable OitStage oitStage) {
		return RenderPipelines.dynamicPipeline(
			oitStage,
			SevenElements.identifier("pipeline/verdant_dew").toString(),
			stage -> RenderPipelines.finishDynamicPipeline(
				RenderPipeline
					.builder(RenderPipelines.GLOBALS_SNIPPET)
					.withBindGroupLayout(BindGroupLayouts.PROJECTION)
					.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
					.withFragmentShader(SevenElements.identifier("core/position_tex_color"))
					.withVertexShader("core/position_tex_color")
					.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
					.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
					.withPrimitiveTopology(PrimitiveTopology.QUADS)
					.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
					.withCull(false),
				"verdant_dew",
				true,
				stage,
				nonOitBuilder -> nonOitBuilder
					.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
					.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			)
		);
	}

	public static void register() {};
}
