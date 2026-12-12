package io.github.xrickastley.sevenelements.references;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistryKeys;

import net.minecraft.resources.ResourceKey;

public class ElementalReactionIds {
	public static final ResourceKey<ElementalReaction> CRYO_MELT = of(ElementalReactions.CRYO_MELT);
	public static final ResourceKey<ElementalReaction> PYRO_CRYO_MELT = of(ElementalReactions.PYRO_CRYO_MELT);
	public static final ResourceKey<ElementalReaction> PYRO_FROZEN_MELT = of(ElementalReactions.PYRO_FROZEN_MELT);
	public static final ResourceKey<ElementalReaction> PYRO_VAPORIZE = of(ElementalReactions.PYRO_VAPORIZE);
	public static final ResourceKey<ElementalReaction> HYDRO_VAPORIZE = of(ElementalReactions.HYDRO_VAPORIZE);
	public static final ResourceKey<ElementalReaction> FROZEN = of(ElementalReactions.FROZEN);
	public static final ResourceKey<ElementalReaction> ELECTRO_CHARGED = of(ElementalReactions.ELECTRO_CHARGED);
	public static final ResourceKey<ElementalReaction> OVERLOADED = of(ElementalReactions.OVERLOADED);
	public static final ResourceKey<ElementalReaction> SUPERCONDUCT = of(ElementalReactions.SUPERCONDUCT);
	public static final ResourceKey<ElementalReaction> FROZEN_SUPERCONDUCT = of(ElementalReactions.FROZEN_SUPERCONDUCT);
	public static final ResourceKey<ElementalReaction> GEO_SHATTER = of(ElementalReactions.GEO_SHATTER);
	public static final ResourceKey<ElementalReaction> SHATTER = of(ElementalReactions.SHATTER);
	public static final ResourceKey<ElementalReaction> QUICKEN = of(ElementalReactions.QUICKEN);
	public static final ResourceKey<ElementalReaction> SPREAD = of(ElementalReactions.SPREAD);
	public static final ResourceKey<ElementalReaction> AGGRAVATE = of(ElementalReactions.AGGRAVATE);
	public static final ResourceKey<ElementalReaction> BURNING = of(ElementalReactions.BURNING);
	public static final ResourceKey<ElementalReaction> QUICKEN_BURNING = of(ElementalReactions.QUICKEN_BURNING);
	public static final ResourceKey<ElementalReaction> DENDRO_BLOOM = of(ElementalReactions.DENDRO_BLOOM);
	public static final ResourceKey<ElementalReaction> HYDRO_BLOOM = of(ElementalReactions.HYDRO_BLOOM);
	public static final ResourceKey<ElementalReaction> QUICKEN_BLOOM = of(ElementalReactions.QUICKEN_BLOOM);
	public static final ResourceKey<ElementalReaction> PYRO_SWIRL = of(ElementalReactions.PYRO_SWIRL);
	public static final ResourceKey<ElementalReaction> HYDRO_SWIRL = of(ElementalReactions.HYDRO_SWIRL);
	public static final ResourceKey<ElementalReaction> ELECTRO_SWIRL = of(ElementalReactions.ELECTRO_SWIRL);
	public static final ResourceKey<ElementalReaction> CRYO_SWIRL = of(ElementalReactions.CRYO_SWIRL);
	public static final ResourceKey<ElementalReaction> FROZEN_SWIRL = of(ElementalReactions.FROZEN_SWIRL);
	public static final ResourceKey<ElementalReaction> PYRO_CRYSTALLIZE = of(ElementalReactions.PYRO_CRYSTALLIZE);
	public static final ResourceKey<ElementalReaction> HYDRO_CRYSTALLIZE = of(ElementalReactions.HYDRO_CRYSTALLIZE);
	public static final ResourceKey<ElementalReaction> ELECTRO_CRYSTALLIZE = of(ElementalReactions.ELECTRO_CRYSTALLIZE);
	public static final ResourceKey<ElementalReaction> CRYO_CRYSTALLIZE = of(ElementalReactions.CRYO_CRYSTALLIZE);
	public static final ResourceKey<ElementalReaction> FROZEN_CRYSTALLIZE = of(ElementalReactions.FROZEN_CRYSTALLIZE);
	public static final ResourceKey<ElementalReaction> HYPERBLOOM = of(ElementalReactions.HYPERBLOOM);
	public static final ResourceKey<ElementalReaction> BURGEON = of(ElementalReactions.BURGEON);
	public static final ResourceKey<ElementalReaction> LUNAR_CHARGED = of(ElementalReactions.LUNAR_CHARGED);
	public static final ResourceKey<ElementalReaction> LUNAR_DENDRO_BLOOM = of(ElementalReactions.LUNAR_DENDRO_BLOOM);
	public static final ResourceKey<ElementalReaction> LUNAR_HYDRO_BLOOM = of(ElementalReactions.LUNAR_HYDRO_BLOOM);
	public static final ResourceKey<ElementalReaction> LUNAR_QUICKEN_BLOOM = of(ElementalReactions.LUNAR_QUICKEN_BLOOM);
	public static final ResourceKey<ElementalReaction> LUNAR_CRYSTALLIZE = of(ElementalReactions.LUNAR_CRYSTALLIZE);

	private static final ResourceKey<ElementalReaction> of(ElementalReaction reaction) {
		return ResourceKey.create(SevenElementsRegistryKeys.ELEMENTAL_REACTION, reaction.getId());
	}
}
