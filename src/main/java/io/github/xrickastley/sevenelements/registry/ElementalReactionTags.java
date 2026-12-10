package io.github.xrickastley.sevenelements.registry;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;

import net.minecraft.registry.tag.TagKey;

public class ElementalReactionTags {
	public static final TagKey<ElementalReaction> MELT_REACTION = ElementalReactionTags.of("reaction/melt");
	public static final TagKey<ElementalReaction> VAPORIZE_REACTION = ElementalReactionTags.of("reaction/vaporize");
	public static final TagKey<ElementalReaction> SUPERCONDUCT_REACTION = ElementalReactionTags.of("reaction/superconduct");
	public static final TagKey<ElementalReaction> BURNING_REACTION = ElementalReactionTags.of("reaction/burning");
	public static final TagKey<ElementalReaction> SHATTER_REACTION = ElementalReactionTags.of("reaction/shatter");
	public static final TagKey<ElementalReaction> BLOOM_REACTION = ElementalReactionTags.of("reaction/bloom");
	public static final TagKey<ElementalReaction> SWIRL_REACTION = ElementalReactionTags.of("reaction/swirl");
	public static final TagKey<ElementalReaction> CRYSTALLIZE_REACTION = ElementalReactionTags.of("reaction/crystallize");
	public static final TagKey<ElementalReaction> LUNAR_BLOOM_REACTION = ElementalReactionTags.of("reaction/lunar_bloom");

	public static final TagKey<ElementalReaction> LUNAR_REACTION = ElementalReactionTags.of("lunar_reaction");

	private static TagKey<ElementalReaction> of(String path) {
		return TagKey.of(SevenElementsRegistryKeys.ELEMENTAL_REACTION, SevenElements.identifier(path));
	}
}
