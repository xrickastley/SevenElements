package io.github.xrickastley.sevenelements.registry;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;

import net.minecraft.registry.tag.TagKey;

public class ElementalReactionTags {
	public static final TagKey<ElementalReaction> LUNAR_REACTION = ElementalReactionTags.of("lunar_reaction");

	private static TagKey<ElementalReaction> of(String path) {
		return TagKey.of(SevenElementsRegistryKeys.ELEMENTAL_REACTION, SevenElements.identifier(path));
	}
}
