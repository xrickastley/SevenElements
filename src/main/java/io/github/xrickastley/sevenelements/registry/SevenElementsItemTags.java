package io.github.xrickastley.sevenelements.registry;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class SevenElementsItemTags {
	public static final TagKey<Item> ALL_SMITHABLE = SevenElementsItemTags.of("smithable/all");
	public static final TagKey<Item> ARMOR_SMITHABLE = SevenElementsItemTags.of("smithable/armor");
	public static final TagKey<Item> WEAPON_SMITHABLE = SevenElementsItemTags.of("smithable/weapon");
	public static final TagKey<Item> HEAVY_WEAPON = SevenElementsItemTags.of("heavy_weapon");

	public static final TagKey<Item> PYRO_INNATE_INFUSION = Element.PYRO.getItemTag();
	public static final TagKey<Item> HYDRO_INNATE_INFUSION = Element.HYDRO.getItemTag();
	public static final TagKey<Item> ELECTRO_INNATE_INFUSION = Element.ELECTRO.getItemTag();
	public static final TagKey<Item> ANEMO_INNATE_INFUSION = Element.ANEMO.getItemTag();
	public static final TagKey<Item> DENDRO_INNATE_INFUSION = Element.DENDRO.getItemTag();
	public static final TagKey<Item> CRYO_INNATE_INFUSION = Element.CRYO.getItemTag();
	public static final TagKey<Item> GEO_INNATE_INFUSION = Element.GEO.getItemTag();

	private static TagKey<Item> of(String id) {
		return TagKey.create(Registries.ITEM, SevenElements.identifier(id));
	}
}
