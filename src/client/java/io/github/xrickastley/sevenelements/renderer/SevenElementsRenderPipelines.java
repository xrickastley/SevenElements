package io.github.xrickastley.sevenelements.renderer;

import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

import java.util.Optional;

import io.github.xrickastley.sevenelements.SevenElements;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;

public class SevenElementsRenderPipelines {
	private static final RenderPipeline.Snippet OIT_TRIANGLES_SNIPPET = RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
		.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
		.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
		.buildSnippet();

	private static final RenderPipeline.Snippet TRIANGLES_SNIPPET = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
		.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
		.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
		.buildSnippet();

	private static final RenderPipeline.Snippet GUI_TEXTURED_NO_BLEND_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
		.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
		.withVertexShader("core/position_tex_color")
		.withFragmentShader(SevenElements.identifier("core/position_tex_color"))
		.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
		.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
		.withPrimitiveTopology(PrimitiveTopology.QUADS)
		.buildSnippet();

	public static final RenderPipeline TRIANGLES = RenderPipelines.register(
		RenderPipeline.builder(SevenElementsRenderPipelines.TRIANGLES_SNIPPET)
			.withLocation(SevenElements.identifier("pipeline/triangles"))
			.build()
	);

	public static final RenderPipeline QUADS = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(SevenElements.identifier("pipeline/quads"))
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withDepthStencilState(DepthStencilState.DEFAULT)
			.build()
	);

	public static final RenderPipeline LINES = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
			.withLocation(SevenElements.identifier("pipeline/lines"))
			.withColorTargetState(ColorTargetState.DEFAULT)
			.withCull(false)
			.build()
	);

	public static final RenderPipeline CIRCLE = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
			.withLocation(SevenElements.identifier("pipeline/circle"))
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLE_FAN)
			.build()
	);

	public static final RenderPipeline.Snippet OIT_ELEMENTS_SNIPPET = RenderPipeline.builder(SevenElementsRenderPipelines.GUI_TEXTURED_NO_BLEND_SNIPPET)
		.withDepthStencilState(DepthStencilState.DEFAULT)
		.withCull(false)
		.buildSnippet();

	public static final RenderPipeline ELEMENTS = RenderPipelines.register(
		RenderPipeline.builder(SevenElementsRenderPipelines.OIT_ELEMENTS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withLocation(SevenElements.identifier("pipeline/elements"))
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.build()
	);

	public static final OitPipelineSet OIT_ELEMENTS = RenderPipelines.register(
		OitPipelineSet.builder(
				"elements",
				RenderPipeline.builder(SevenElementsRenderPipelines.OIT_ELEMENTS_SNIPPET)
			)
			.build()
	);

	public static final RenderPipeline WORLD_TEXT = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET)
			.withLocation("pipeline/world_text")
			.withVertexShader("core/text")
			.withFragmentShader("core/text")
			.withShaderDefine("IS_GRAYSCALE")
			.withShaderDefine("IS_SEE_THROUGH")
			.withDepthStencilState(Optional.empty())
			.withCull(false)
			.build()
	);

	public static final RenderPipeline CHARGE_LINE = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
			.withLocation(SevenElements.identifier("pipeline/charge_line"))
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withCull(false)
			.build()
	);

	private static final RenderPipeline.Snippet OIT_SPHERE_SNIPPET = RenderPipeline.builder(SevenElementsRenderPipelines.OIT_TRIANGLES_SNIPPET)
		.withDepthStencilState(Optional.empty())
		.withCull(false)
		.buildSnippet();

	public static final RenderPipeline SPHERE = RenderPipelines.register(
		RenderPipeline.builder(SevenElementsRenderPipelines.OIT_SPHERE_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withLocation(SevenElements.identifier("pipeline/sphere"))
			.withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO)))
			.build()
	);

	public static final OitPipelineSet OIT_SPHERE = RenderPipelines.register(
		OitPipelineSet.builder(
				"sphere",
				RenderPipeline.builder(SevenElementsRenderPipelines.OIT_SPHERE_SNIPPET)
			)
			.build()
	);

	public static final RenderPipeline VERDANT_DEW_HOLDER = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
			.withLocation(SevenElements.identifier("pipeline/verdant_dew/holder"))
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.build()
	);

	public static final OitPipelineSet OIT_VERDANT_DEW_HOLDER = RenderPipelines.register(
		OitPipelineSet.builder(
				"verdant_dew",
				RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
					.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			)
			.withoutDepthTest()
			.build()
	);

	public static final RenderPipeline.Snippet OIT_VERDANT_DEW_SNIPPET = RenderPipeline.builder(SevenElementsRenderPipelines.GUI_TEXTURED_NO_BLEND_SNIPPET)
		.withCull(false)
		.buildSnippet();

	public static final RenderPipeline VERDANT_DEW = RenderPipelines.register(
		RenderPipeline.builder(SevenElementsRenderPipelines.OIT_VERDANT_DEW_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withLocation(SevenElements.identifier("pipeline/verdant_dew"))
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.build()
	);

	public static final OitPipelineSet OIT_VERDANT_DEW = RenderPipelines.register(
		OitPipelineSet.builder(
				"verdant_dew",
				RenderPipeline.builder(SevenElementsRenderPipelines.OIT_VERDANT_DEW_SNIPPET)
			)
			.withoutDepthTest()
			.build()
	);
}
