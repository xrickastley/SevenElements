package io.github.xrickastley.sevenelements.registry;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class SevenElementsEntityTypeTags {
	public static final TagKey<EntityType<?>> CAN_BE_WILDERNESS = SevenElementsEntityTypeTags.of("can_be_wilderness");
	public static final TagKey<EntityType<?>> IGNORED_TARGETS = SevenElementsEntityTypeTags.of("ignored_targets");

	public static final TagKey<EntityType<?>> DEALS_PYRO_DAMAGE = Element.PYRO.getEntityTag();
	public static final TagKey<EntityType<?>> DEALS_HYDRO_DAMAGE = Element.HYDRO.getEntityTag();
	public static final TagKey<EntityType<?>> DEALS_ELECTRO_DAMAGE = Element.ELECTRO.getEntityTag();
	public static final TagKey<EntityType<?>> DEALS_ANEMO_DAMAGE = Element.ANEMO.getEntityTag();
	public static final TagKey<EntityType<?>> DEALS_DENDRO_DAMAGE = Element.DENDRO.getEntityTag();
	public static final TagKey<EntityType<?>> DEALS_CRYO_DAMAGE = Element.CRYO.getEntityTag();
	public static final TagKey<EntityType<?>> DEALS_GEO_DAMAGE = Element.GEO.getEntityTag();

	private static TagKey<EntityType<?>> of(String path) {
		return TagKey.create(Registries.ENTITY_TYPE, SevenElements.identifier(path));
	}
}
