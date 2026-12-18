package io.github.xrickastley.sevenelements.renderer;


import java.util.function.BiFunction;
import java.util.function.Function;

import org.joml.Matrix4f;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.Util;
import io.github.xrickastley.sevenelements.util.functions.MemoizedFunction;

import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.DebugPrimitiveRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.ItemRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.TextRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup.OutlineProperty;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;

public class SevenElementsRenderLayers {
	public static final TextureTransform STATIC_GLINT_TEXTURING = new TextureTransform(
		"seven-elements:static_glint_texturing", () -> getStaticGlintTransformation(8.0F)
	);

	public static final TextureTransform STATIC_ENTITY_GLINT_TEXTURING = new TextureTransform(
		"seven-elements:static_glint_texturing", () -> getStaticGlintTransformation(0.5F)
	);

	private static final RenderType TRIANGLES = RenderType.create(
		"seven-elements:triangles",
		RenderSetup
			.nonOitBuilder(
				RenderPipelines.debugPrimitive(new RenderPipelines.DebugPrimitiveParameters(new DebugPrimitiveRenderPipelineVariant("triangles", PrimitiveTopology.TRIANGLES), null))
			)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType GAUGE_DISPLAY = RenderType.create(
		"seven-elements:gauge_display",
		RenderSetup
			.nonOitBuilder(
				RenderPipelines.debugPrimitive(new RenderPipelines.DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.QUADS, null))
			)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType RULER_LINES = RenderType.create(
		"seven-elements:ruler_lines",
		RenderSetup
			.nonOitBuilder(
				RenderPipelines.lines(new RenderPipelines.LinesParameters(LineRenderPipelineVariant.SOLID, null))
			)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final MemoizedFunction<Identifier, RenderType> ELEMENTS = Util.memoize(
		texture -> {
			return RenderType.create(
				"seven-elements:elements",
				RenderSetup
					.builder(SevenElementsRenderPipelines::elements)
					.setOutline(OutlineProperty.NONE)
					.withTexture("Sampler0", texture)
					.createRenderSetup()
			);
		}
	);

	private static final RenderType WORLD_TEXT = RenderType.create(
		"seven-elements:world/text",
		RenderSetup
			.builder(
				stage -> RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.GUI_GRAYSCALE, null))
			)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType SPHERE = RenderType.create(
		"seven-elements:sphere",
		RenderSetup
			.builder(SevenElementsRenderPipelines::sphere)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType CRYSTALLIZE_SHIELD = RenderType.create(
		"seven-elements:crystallize_shield",
		RenderSetup
			.builder(SevenElementsRenderPipelines::sphere)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType VERDANT_DEW_HOLDER = RenderType.create(
		"seven-elements:verdant_dew/holder",
		RenderSetup
			.builder(SevenElementsRenderPipelines::verdantDewHolder)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final MemoizedFunction<Identifier, RenderType> VERDANT_DEW = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:verdant_dew",
			RenderSetup
				.builder(SevenElementsRenderPipelines::verdantDew)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.createRenderSetup()
		)
	);

	private static final BiFunction<Identifier, Identifier, RenderType> ARMOR_CUTOUT_NO_CULL_ELEMENT_GLINT = Util.memoize(
		(texture, glintTexture) -> RenderType.create(
			"seven-elements:armor_cutout_no_cull_entity_glint",
			RenderSetup
				.nonOitBuilder(
					RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.ARMOR_CUTOUT_NO_CULL_GLINT, null))
				)
				.withTexture("Sampler0", texture)
				.withTexture("GlintSampler", glintTexture)
				.setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
				.useLightmap()
				.useOverlay()
				.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
				.affectsCrumbling()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)
	);

	private static final BiFunction<Identifier, Identifier, RenderType> ENTITY_SOLID_ELEMENT_GLINT = Util.memoize(
		(texture, glintTexture) -> RenderType.create(
			"seven-elements:entity_solid_element_glint", 
			RenderSetup
				.nonOitBuilder(
					RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.SOLID_GLINT, null))
				)
				.withTexture("Sampler0", texture)
				.withTexture("GlintSampler", glintTexture)
				.setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
				.useLightmap()
				.useOverlay()
				.affectsCrumbling()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)
	);

	private static final BiFunction<Identifier, Identifier, RenderType> ENTITY_SOLID_STATIC_ELEMENT_GLINT = Util.memoize(
		(texture, glintTexture) -> RenderType.create(
			"seven-elements:entity_solid_element_glint", 
			RenderSetup
				.nonOitBuilder(
					RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.SOLID_GLINT, null))
				)
				.withTexture("Sampler0", texture)
				.withTexture("GlintSampler", glintTexture)
				.setTextureTransform(SevenElementsRenderLayers.STATIC_ENTITY_GLINT_TEXTURING)
				.useLightmap()
				.useOverlay()
				.affectsCrumbling()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)
	);

	private static final BiFunction<Identifier, Identifier, RenderType> ITEM_CUTOUT_ELEMENT_GLINT = Util.memoize(
		(texture, glintTexture) -> RenderType.create(
			"seven-elements:item_cutout_element_glint",
			RenderSetup
				.nonOitBuilder(
					RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.CUTOUT_GLINT, null))
				)
				.withTexture("Sampler0", texture)
				.withTexture("GlintSampler", glintTexture)
				.setTextureTransform(TextureTransform.GLINT_TEXTURING)
				.useLightmap()
				.useOverlay()
				.affectsCrumbling()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)
	);

	private static final BiFunction<Identifier, Identifier, RenderType> ITEM_CUTOUT_STATIC_ELEMENT_GLINT = Util.memoize(
		(texture, glintTexture) -> RenderType.create(
			"seven-elements:item_cutout_static_element_glint", 
			RenderSetup
				.nonOitBuilder(
					RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.CUTOUT_GLINT, null))
				)
				.withTexture("Sampler0", texture)
				.withTexture("GlintSampler", glintTexture)
				.setTextureTransform(SevenElementsRenderLayers.STATIC_GLINT_TEXTURING)
				.useLightmap()
				.useOverlay()
				.affectsCrumbling()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)
	);

	private static final BiFunction<Identifier, Identifier, RenderType> ITEM_TRANSLUCENT_ELEMENT_GLINT = Util.memoize(
		(texture, glintTexture) -> RenderType.create(
			"seven-elements:item_translucent_element_glint",
			RenderSetup
				.builder(
					stage -> RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.TRANSLUCENT_GLINT, stage))
				)
				.withTexture("Sampler0", texture)
				.withTexture("GlintSampler", glintTexture)
				.setTextureTransform(TextureTransform.GLINT_TEXTURING)
				.useLightmap()
				.useOverlay()
				.affectsCrumbling()
				.sortOnUpload()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)
	);

	private static final BiFunction<Identifier, Identifier, RenderType> ITEM_TRANSLUCENT_STATIC_ELEMENT_GLINT = Util.memoize(
		(texture, glintTexture) -> RenderType.create(
			"seven-elements:item_translucent_static_element_glint",
			RenderSetup
				.builder(
					stage -> RenderPipelines.item(new RenderPipelines.ItemParameters(ItemRenderPipelineVariant.TRANSLUCENT_GLINT, stage))
				)
				.withTexture("Sampler0", texture)
				.withTexture("GlintSampler", glintTexture)
				.setTextureTransform(SevenElementsRenderLayers.STATIC_GLINT_TEXTURING)
				.useLightmap()
				.useOverlay()
				.affectsCrumbling()
				.sortOnUpload()
				.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
				.createRenderSetup()
		)
	);

	private static final Function<Identifier, RenderType> TRIMMED_ARMOR_ELEMENT_GLINT = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:trimmed_armor_element_glint",
			RenderSetup
				.nonOitBuilder(RenderPipelines.GLINT)
				.withTexture("Sampler0", texture)
				.setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
				.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
				.withForcedSolidModelPhase()
				.createRenderSetup()
		)
	);

	public static final MemoizedFunction<Identifier, RenderType> ELEMENT_GLINT = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:element_glint",
			RenderSetup
				.nonOitBuilder(RenderPipelines.GLINT)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.setTextureTransform(TextureTransform.GLINT_TEXTURING)
				.createRenderSetup()
		)
	);

	public static final MemoizedFunction<Identifier, RenderType> STATIC_ELEMENT_GLINT = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:static_element_glint",
			RenderSetup
				.nonOitBuilder(RenderPipelines.GLINT)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.setTextureTransform(SevenElementsRenderLayers.STATIC_GLINT_TEXTURING)
				.createRenderSetup()
		)
	);

	private static final MemoizedFunction<Identifier, RenderType> ENTITY_ELEMENT_GLINT = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:entity_element_glint_direct",
			RenderSetup
				.nonOitBuilder(RenderPipelines.GLINT)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
				.createRenderSetup()
		)
	);

	private static final MemoizedFunction<Identifier, RenderType> STATIC_ENTITY_ELEMENT_GLINT = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:entity_element_glint_direct",
			RenderSetup
				.nonOitBuilder(RenderPipelines.GLINT)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.setTextureTransform(SevenElementsRenderLayers.STATIC_ENTITY_GLINT_TEXTURING)
				.withForcedSolidModelPhase()
				.createRenderSetup()
		)
	);

	public static RenderType getTriangles() {
		return SevenElementsRenderLayers.TRIANGLES;
	}

	public static RenderType getGaugeDisplay() {
		return SevenElementsRenderLayers.GAUGE_DISPLAY;
	}

	public static RenderType getLines() {
		return SevenElementsRenderLayers.RULER_LINES;
	}

	public static MemoizedFunction<Identifier, RenderType> getElements() {
		return SevenElementsRenderLayers.ELEMENTS;
	}

	public static RenderType getElements(Identifier texture) {
		return SevenElementsRenderLayers.ELEMENTS.apply(texture);
	}

	public static RenderType getWorldText() {
		return SevenElementsRenderLayers.WORLD_TEXT;
	}

	public static RenderType getSphere() {
		return SevenElementsRenderLayers.SPHERE;
	}

	public static RenderType getCrystallizeShield() {
		return SevenElementsRenderLayers.CRYSTALLIZE_SHIELD;
	}

	public static RenderType getVerdantDewHolder() {
		return SevenElementsRenderLayers.VERDANT_DEW_HOLDER;
	}

	public static MemoizedFunction<Identifier, RenderType> getVerdantDew() {
		return SevenElementsRenderLayers.VERDANT_DEW;
	}

	public static RenderType getVerdantDew(Identifier texture) {
		return SevenElementsRenderLayers.VERDANT_DEW.apply(texture);
	}

	public static BiFunction<Identifier, Identifier, RenderType> armorCutoutNoCullElementGlint() {
		return SevenElementsRenderLayers.ARMOR_CUTOUT_NO_CULL_ELEMENT_GLINT;
	}

	public static Function<Identifier, RenderType> armorCutoutNoCullElementGlint(Identifier glintTexture) {
		return Functions.with(SevenElementsRenderLayers.ARMOR_CUTOUT_NO_CULL_ELEMENT_GLINT, glintTexture);
	}

	public static BiFunction<Identifier, Identifier, RenderType> entitySolidElementGlint() {
		return SevenElementsRenderLayers.ENTITY_SOLID_ELEMENT_GLINT;
	}

	public static Function<Identifier, RenderType> entitySolidElementGlint(Identifier glintTexture) {
		return Functions.with(SevenElementsRenderLayers.ENTITY_SOLID_ELEMENT_GLINT, glintTexture);
	}

	public static BiFunction<Identifier, Identifier, RenderType> entitySolidStaticElementGlint() {
		return SevenElementsRenderLayers.ENTITY_SOLID_STATIC_ELEMENT_GLINT;
	}

	public static Function<Identifier, RenderType> entitySolidStaticElementGlint(Identifier glintTexture) {
		return Functions.with(SevenElementsRenderLayers.ENTITY_SOLID_STATIC_ELEMENT_GLINT, glintTexture);
	}

	public static BiFunction<Identifier, Identifier, RenderType> itemCutoutElementGlint() {
		return SevenElementsRenderLayers.ITEM_CUTOUT_ELEMENT_GLINT;
	}

	public static Function<Identifier, RenderType> itemCutoutElementGlint(Identifier glintTexture) {
		return Functions.with(SevenElementsRenderLayers.ITEM_CUTOUT_ELEMENT_GLINT, glintTexture);
	}

	public static BiFunction<Identifier, Identifier, RenderType> itemCutoutStaticElementGlint() {
		return SevenElementsRenderLayers.ITEM_CUTOUT_STATIC_ELEMENT_GLINT;
	}

	public static Function<Identifier, RenderType> itemCutoutStaticElementGlint(Identifier glintTexture) {
		return Functions.with(SevenElementsRenderLayers.ITEM_CUTOUT_STATIC_ELEMENT_GLINT, glintTexture);
	}

	public static BiFunction<Identifier, Identifier, RenderType> itemTranslucentElementGlint() {
		return SevenElementsRenderLayers.ITEM_TRANSLUCENT_ELEMENT_GLINT;
	}

	public static Function<Identifier, RenderType> itemTranslucentElementGlint(Identifier glintTexture) {
		return Functions.with(SevenElementsRenderLayers.ITEM_TRANSLUCENT_ELEMENT_GLINT, glintTexture);
	}

	public static BiFunction<Identifier, Identifier, RenderType> itemTranslucentStaticElementGlint() {
		return SevenElementsRenderLayers.ITEM_TRANSLUCENT_STATIC_ELEMENT_GLINT;
	}

	public static Function<Identifier, RenderType> itemTranslucentStaticElementGlint(Identifier glintTexture) {
		return Functions.with(SevenElementsRenderLayers.ITEM_TRANSLUCENT_STATIC_ELEMENT_GLINT, glintTexture);
	}

	public static RenderType trimmedArmorElementGlint(Identifier glintTexture) {
		return SevenElementsRenderLayers.TRIMMED_ARMOR_ELEMENT_GLINT.apply(glintTexture);
	}

	public static MemoizedFunction<Identifier, RenderType> elementGlint() {
		return SevenElementsRenderLayers.ELEMENT_GLINT;
	}

	public static RenderType getElementGlint(Identifier texture) {
		return SevenElementsRenderLayers.ELEMENT_GLINT.apply(texture);
	}

	public static MemoizedFunction<Identifier, RenderType> staticElementGlint() {
		return SevenElementsRenderLayers.STATIC_ELEMENT_GLINT;
	}

	public static RenderType getStaticElementGlint(Identifier texture) {
		return SevenElementsRenderLayers.STATIC_ELEMENT_GLINT.apply(texture);
	}

	public static MemoizedFunction<Identifier, RenderType> entityElementGlint() {
		return SevenElementsRenderLayers.ENTITY_ELEMENT_GLINT;
	}

	public static RenderType getEntityElementGlint(Identifier texture) {
		return SevenElementsRenderLayers.ENTITY_ELEMENT_GLINT.apply(texture);
	}

	public static MemoizedFunction<Identifier, RenderType> staticEntityElementGlint() {
		return SevenElementsRenderLayers.STATIC_ENTITY_ELEMENT_GLINT;
	}

	public static RenderType getStaticEntityElementGlint(Identifier texture) {
		return SevenElementsRenderLayers.STATIC_ENTITY_ELEMENT_GLINT.apply(texture);
	}



	private static Matrix4f getStaticGlintTransformation(float scale) {
		Matrix4f matrix4f = new Matrix4f().translation(0.0F, 0.0F, 0.0F);
		matrix4f.rotateZ((float) (Math.PI / 18)).scale(scale);
		return matrix4f;
	}
}
