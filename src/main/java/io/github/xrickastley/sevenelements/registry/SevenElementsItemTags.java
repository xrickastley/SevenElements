package io.github.xrickastley.sevenelements.registry;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public final class SevenElementsItemTags {
	public static final TagKey<Item> ALL_SMITHABLE = SevenElementsItemTags.of("smithable/all");
	public static final TagKey<Item> ARMOR_SMITHABLE = SevenElementsItemTags.of("smithable/armor");
	public static final TagKey<Item> WEAPON_SMITHABLE = SevenElementsItemTags.of("smithable/weapon");
	public static final TagKey<Item> HAS_PYRO_INFUSION = SevenElementsItemTags.of("has_pyro_infusion");
	public static final TagKey<Item> HAS_HYDRO_INFUSION = SevenElementsItemTags.of("has_hydro_infusion");
	public static final TagKey<Item> HAS_ELECTRO_INFUSION = SevenElementsItemTags.of("has_electro_infusion");
	public static final TagKey<Item> HAS_ANEMO_INFUSION = SevenElementsItemTags.of("has_anemo_infusion");
	public static final TagKey<Item> HAS_DENDRO_INFUSION = SevenElementsItemTags.of("has_dendro_infusion");
	public static final TagKey<Item> HAS_CRYO_INFUSION = SevenElementsItemTags.of("has_cryo_infusion");
	public static final TagKey<Item> HAS_GEO_INFUSION = SevenElementsItemTags.of("has_geo_infusion");
	public static final TagKey<Item> HEAVY_WEAPON = SevenElementsItemTags.of("heavy_weapon");

	private static TagKey<Item> of(String id) {
		return TagKey.of(RegistryKeys.ITEM, SevenElements.identifier(id));
	}
}
