package io.github.xrickastley.sevenelements.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;

import java.util.SequencedMap;

import org.joml.Matrix4f;

import io.github.xrickastley.sevenelements.util.Util;
import io.github.xrickastley.sevenelements.util.functions.MemoizedFunction;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup.OutlineProperty;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

public class SevenElementsRenderLayers {
	public static final TextureTransform STATIC_GLINT_TEXTURING = new TextureTransform(
		"seven-elements:static_glint_texturing", () -> getStaticGlintTransformation(8.0F)
	);

	public static final TextureTransform STATIC_ENTITY_GLINT_TEXTURING = new TextureTransform(
		"seven-elements:static_glint_texturing", () -> getStaticGlintTransformation(0.16F)
	);

	private static final RenderType TRIANGLES = RenderType.create(
		"seven-elements:triangles",
		RenderSetup
			.builder(SevenElementsRenderPipelines.TRIANGLES)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType GAUGE_DISPLAY = RenderType.create(
		"seven-elements:gauge_display",
		RenderSetup
			.builder(SevenElementsRenderPipelines.QUADS)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType RULER_LINES = RenderType.create(
		"seven-elements:ruler_lines",
		RenderSetup
			.builder(SevenElementsRenderPipelines.LINES)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final MemoizedFunction<Identifier, RenderType> ELEMENTS = Util.memoize(
		texture -> {
			return RenderType.create(
				"seven-elements:elements",
				RenderSetup
					.builder(SevenElementsRenderPipelines.ELEMENTS)
					.setOutline(OutlineProperty.NONE)
					.withTexture("Sampler0", texture)
					.createRenderSetup()
			);
		}
	);

	private static final RenderType WORLD_TEXT = RenderType.create(
		"seven-elements:world/text",
		RenderSetup
			.builder(SevenElementsRenderPipelines.WORLD_TEXT)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType SPHERE = RenderType.create(
		"seven-elements:sphere",
		RenderSetup
			.builder(SevenElementsRenderPipelines.SPHERE)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType CRYSTALLIZE_SHIELD = RenderType.create(
		"seven-elements:crystallize_shield",
		RenderSetup
			.builder(SevenElementsRenderPipelines.SPHERE)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final RenderType VERDANT_DEW_HOLDER = RenderType.create(
		"seven-elements:verdant_dew/holder",
		RenderSetup
			.builder(SevenElementsRenderPipelines.VERDANT_DEW_HOLDER)
			.setOutline(OutlineProperty.NONE)
			.createRenderSetup()
	);

	private static final MemoizedFunction<Identifier, RenderType> VERDANT_DEW = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:verdant_dew",
			RenderSetup
				.builder(SevenElementsRenderPipelines.VERDANT_DEW)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.createRenderSetup()
		)
	);

	private static final MemoizedFunction<Identifier, RenderType> ARMOR_ENTITY_ELEMENT_GLINT = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:armor_entity_element_glint",
			RenderSetup
				.builder(RenderPipelines.GLINT)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
				.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
				.createRenderSetup()
		)
	);

	public static final MemoizedFunction<Identifier, RenderType> ELEMENT_GLINT = Util.memoize(
		texture -> RenderType.create(
			"seven-elements:element_glint",
			RenderSetup
				.builder(RenderPipelines.GLINT)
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
				.builder(RenderPipelines.GLINT)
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
				.builder(RenderPipelines.GLINT)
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
				.builder(RenderPipelines.GLINT)
				.setOutline(OutlineProperty.NONE)
				.withTexture("Sampler0", texture)
				.setTextureTransform(SevenElementsRenderLayers.STATIC_ENTITY_GLINT_TEXTURING)
				.createRenderSetup()
		)
	);

	private static final SequencedMap<RenderType, ByteBufferBuilder> WORLD_TEXT_SEQUENCED_MAP = Util.make(
		new Object2ObjectLinkedOpenHashMap<>(), map -> {
			map.put(SevenElementsRenderLayers.WORLD_TEXT, SevenElementsRenderer.createAllocator(786432));
		}
	);

	private static final MultiBufferSource.BufferSource WORLD_TEXT_IMMEDIATE = MultiBufferSource.immediateWithBuffers(WORLD_TEXT_SEQUENCED_MAP, SevenElementsRenderer.createAllocator(1536));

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

	public static MultiBufferSource.BufferSource getWorldTextImmediate() {
		return WORLD_TEXT_IMMEDIATE;
	}

	public static MemoizedFunction<Identifier, RenderType> armorEntityElementGlint() {
		return SevenElementsRenderLayers.ARMOR_ENTITY_ELEMENT_GLINT;
	}

	public static RenderType getArmorEntityElementGlint(Identifier texture) {
		return SevenElementsRenderLayers.ARMOR_ENTITY_ELEMENT_GLINT.apply(texture);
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
