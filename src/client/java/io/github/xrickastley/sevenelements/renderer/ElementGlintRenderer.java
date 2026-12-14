package io.github.xrickastley.sevenelements.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.function.BiFunction;
import java.util.function.Function;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.interfaces.ElementGlintState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

public final class ElementGlintRenderer {
	public static final TexturedGlintRenderLayer ARMOR_CUTOUT_NO_CULL_GLINT = new TexturedGlintRenderLayer(SevenElementsRenderLayers.armorCutoutNoCullElementGlint(), GlintRenderType.ARMOR);
	public static final GlintRenderLayer GLINT = new GlintRenderLayer(SevenElementsRenderLayers.elementGlint(), GlintRenderType.ITEM);
	public static final GlintRenderLayer STATIC_GLINT = new GlintRenderLayer(SevenElementsRenderLayers.staticElementGlint(), GlintRenderType.ITEM);

	public static final GlintRenderLayer STATIC_ENTITY_GLINT = new GlintRenderLayer(SevenElementsRenderLayers.staticEntityElementGlint(), GlintRenderType.ARMOR);
	public static final TexturedGlintRenderLayer ENTITY_SOLID_GLINT = new TexturedGlintRenderLayer(SevenElementsRenderLayers.entitySolidElementGlint(), GlintRenderType.ARMOR);

	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer CUTOUT_BLOCK_ITEM_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemCutoutElementGlint(), TextureAtlas.LOCATION_BLOCKS, GlintRenderType.ITEM);
	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer CUTOUT_BLOCK_ITEM_STATIC_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemCutoutStaticElementGlint(), TextureAtlas.LOCATION_BLOCKS, GlintRenderType.ITEM);
	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer CUTOUT_ITEM_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemCutoutElementGlint(), TextureAtlas.LOCATION_ITEMS, GlintRenderType.ITEM);
	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer CUTOUT_ITEM_STATIC_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemCutoutStaticElementGlint(), TextureAtlas.LOCATION_ITEMS, GlintRenderType.ITEM);
	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer TRANSLUCENT_BLOCK_ITEM_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemTranslucentElementGlint(), TextureAtlas.LOCATION_BLOCKS, GlintRenderType.ITEM);
	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer TRANSLUCENT_BLOCK_ITEM_STATIC_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemTranslucentStaticElementGlint(), TextureAtlas.LOCATION_BLOCKS, GlintRenderType.ITEM);
	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer TRANSLUCENT_ITEM_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemTranslucentElementGlint(), TextureAtlas.LOCATION_ITEMS, GlintRenderType.ITEM);
	@SuppressWarnings("deprecation")
	public static final GlintRenderLayer TRANSLUCENT_ITEM_STATIC_GLINT_SHEET = new GlintRenderLayer(SevenElementsRenderLayers.itemTranslucentStaticElementGlint(), TextureAtlas.LOCATION_ITEMS, GlintRenderType.ITEM);	
	public static final GlintRenderLayer TRIMMED_ARMOR_GLINT = new GlintRenderLayer(SevenElementsRenderLayers::trimmedArmorElementGlint, GlintRenderType.ARMOR);

	public static RenderType getArmorCutoutNoCullGlintLayer(Identifier texture, ItemStack stack) {
		return ElementGlintRenderer.getArmorCutoutNoCullGlintLayer(RenderTypes.armorCutoutNoCullGlint(texture), texture, stack);
	}

	public static RenderType getArmorCutoutNoCullGlintLayer(RenderType original, Identifier texture, ItemStack stack) {
		return stack.sevenelements$hasAttunementGlint()
			? ElementGlintRenderer.ARMOR_CUTOUT_NO_CULL_GLINT.getLayer(texture, stack.get(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT).element())
			: original;
	}

	public static GlintRenderLayer getItemGlintLayer(final BakedQuad.MaterialInfo info, final ElementGlintState state) {
		return ElementGlintRenderer.getItemGlintLayer(info, state, false);
	}

	@SuppressWarnings("deprecation")
	public static GlintRenderLayer getItemGlintLayer(final BakedQuad.MaterialInfo info, final ElementGlintState state, final boolean forceTranslucency) {
		final Identifier texture = info.sprite().atlasLocation();
		final ChunkSectionLayer layer = info.layer();
		final boolean translucent = forceTranslucency || layer.translucent();

		if (state.sevenelements$hasAttunementGlint()) {
			if (texture.equals(TextureAtlas.LOCATION_BLOCKS))
				return translucent ? ElementGlintRenderer.TRANSLUCENT_BLOCK_ITEM_GLINT_SHEET : ElementGlintRenderer.CUTOUT_BLOCK_ITEM_GLINT_SHEET;
			else
				return translucent ? ElementGlintRenderer.TRANSLUCENT_ITEM_GLINT_SHEET : ElementGlintRenderer.CUTOUT_ITEM_GLINT_SHEET;
		} else {
			if (texture.equals(TextureAtlas.LOCATION_BLOCKS))
				return translucent ? ElementGlintRenderer.TRANSLUCENT_BLOCK_ITEM_STATIC_GLINT_SHEET : ElementGlintRenderer.CUTOUT_BLOCK_ITEM_STATIC_GLINT_SHEET;
			else
				return translucent ? ElementGlintRenderer.TRANSLUCENT_ITEM_STATIC_GLINT_SHEET : ElementGlintRenderer.CUTOUT_ITEM_STATIC_GLINT_SHEET;
		}
	} 



	public static class GlintRenderLayer {
		private final Function<Identifier, RenderType> renderLayerFunction;
		private final GlintRenderType glintType;

		private GlintRenderLayer(Function<Identifier, RenderType> renderLayerFunction, GlintRenderType glintType) {
			this.renderLayerFunction = renderLayerFunction;
			this.glintType = glintType;
		}

		private GlintRenderLayer(BiFunction<Identifier, Identifier, RenderType> renderLayerFunction, Identifier texture, GlintRenderType glintType) {
			this.renderLayerFunction = Util.memoize(glintTexture -> renderLayerFunction.apply(texture, glintTexture));
			this.glintType = glintType;
		}

		public RenderType getLayer(ElementGlintState glintState) {
			return this.getLayer(glintState.sevenelements$getElement());
		}

		public RenderType getLayer(Element element) {
			return renderLayerFunction.apply(glintType.getElementGlintPath(element));
		}

		public VertexConsumer getVertexConsumer(Function<RenderType, VertexConsumer> provider, ElementGlintState glintState) {
			return this.getVertexConsumer(provider, glintState.sevenelements$getElement());
		}

		public VertexConsumer getVertexConsumer(Function<RenderType, VertexConsumer> provider, Element element) {
			return provider.apply(this.getLayer(element));
		}
	}

	public static class TexturedGlintRenderLayer {
		private final BiFunction<Identifier, Identifier, RenderType> renderLayerFunction;
		private final GlintRenderType glintType;

		private TexturedGlintRenderLayer(BiFunction<Identifier, Identifier, RenderType> renderLayerFunction, GlintRenderType glintType) {
			this.renderLayerFunction = renderLayerFunction;
			this.glintType = glintType;
		}

		public RenderType getLayer(Identifier texture, ElementGlintState glintState) {
			return this.getLayer(texture, glintState.sevenelements$getElement());
		}

		public RenderType getLayer(Identifier texture, Element element) {
			return renderLayerFunction.apply(texture, glintType.getElementGlintPath(element));
		}

		public VertexConsumer getVertexConsumer(Function<RenderType, VertexConsumer> provider, Identifier texture, ElementGlintState glintState) {
			return this.getVertexConsumer(provider, texture, glintState.sevenelements$getElement());
		}

		public VertexConsumer getVertexConsumer(Function<RenderType, VertexConsumer> provider, Identifier texture, Element element) {
			return provider.apply(this.getLayer(texture, element));
		}
	}

	private static enum GlintRenderType {
		ITEM("_enchanted_glint_item.png"),
		ARMOR("_enchanted_glint_armor.png");

		private final String suffix;

		private GlintRenderType(String suffix) {
			this.suffix = suffix;
		}

		private Identifier getElementGlintPath(Element element) {
			return SevenElements.identifier("textures/misc/" + element.getId().getPath() + suffix);
		}
	}

	public static enum GlintType {
		INFUSION, ATTUNEMENT;
	}
}
