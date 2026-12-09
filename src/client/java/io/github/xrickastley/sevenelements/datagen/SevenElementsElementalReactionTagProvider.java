package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.registry.ElementalReactionTags;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistryKeys;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.registry.RegistryWrapper;

public class SevenElementsElementalReactionTagProvider extends FabricTagProvider<ElementalReaction> {
	public SevenElementsElementalReactionTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, SevenElementsRegistryKeys.ELEMENTAL_REACTION, registryLookup);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		getOrCreateTagBuilder(ElementalReactionTags.LUNAR_REACTION)
			.add(ElementalReactions.LUNAR_CHARGED)
			.addTag(ElementalReactionTags.LUNAR_BLOOM_REACTION)
			.add(ElementalReactions.LUNAR_CRYSTALLIZE);

		getOrCreateTagBuilder(ElementalReactionTags.LUNAR_BLOOM_REACTION)
			.add(ElementalReactions.LUNAR_DENDRO_BLOOM)
			.add(ElementalReactions.LUNAR_HYDRO_BLOOM)
			.add(ElementalReactions.LUNAR_QUICKEN_BLOOM);

		getOrCreateTagBuilder(ElementalReactionTags.MELT_REACTION)
			.add(ElementalReactions.CRYO_MELT)
			.add(ElementalReactions.PYRO_CRYO_MELT)
			.add(ElementalReactions.PYRO_FROZEN_MELT);

		getOrCreateTagBuilder(ElementalReactionTags.VAPORIZE_REACTION)
			.add(ElementalReactions.PYRO_VAPORIZE)
			.add(ElementalReactions.HYDRO_VAPORIZE);

		getOrCreateTagBuilder(ElementalReactionTags.SUPERCONDUCT_REACTION)
			.add(ElementalReactions.SUPERCONDUCT)
			.add(ElementalReactions.FROZEN_SUPERCONDUCT);

		getOrCreateTagBuilder(ElementalReactionTags.BURNING_REACTION)
			.add(ElementalReactions.BURNING)
			.add(ElementalReactions.QUICKEN_BURNING);

		getOrCreateTagBuilder(ElementalReactionTags.SHATTER_REACTION)
			.add(ElementalReactions.SHATTER)
			.add(ElementalReactions.GEO_SHATTER);

		getOrCreateTagBuilder(ElementalReactionTags.BLOOM_REACTION)
			.add(ElementalReactions.HYDRO_BLOOM)
			.add(ElementalReactions.DENDRO_BLOOM)
			.add(ElementalReactions.QUICKEN_BLOOM);

		getOrCreateTagBuilder(ElementalReactionTags.SWIRL_REACTION)
			.add(ElementalReactions.PYRO_SWIRL)
			.add(ElementalReactions.HYDRO_SWIRL)
			.add(ElementalReactions.ELECTRO_SWIRL)
			.add(ElementalReactions.CRYO_SWIRL)
			.add(ElementalReactions.FROZEN_SWIRL);

		getOrCreateTagBuilder(ElementalReactionTags.CRYSTALLIZE_REACTION)
			.add(ElementalReactions.PYRO_CRYSTALLIZE)
			.add(ElementalReactions.HYDRO_CRYSTALLIZE)
			.add(ElementalReactions.ELECTRO_CRYSTALLIZE)
			.add(ElementalReactions.CRYO_CRYSTALLIZE)
			.add(ElementalReactions.FROZEN_CRYSTALLIZE);
	}
}
