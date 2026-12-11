package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.datagen.provider.SevenElementsTagProvider;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.registry.ElementalReactionTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.registry.RegistryWrapper;

public class SevenElementsElementalReactionTagProvider extends SevenElementsTagProvider.ElementalReactionTagProvider {
	public SevenElementsElementalReactionTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		valueLookupBuilder(ElementalReactionTags.LUNAR_REACTION)
			.add(ElementalReactions.LUNAR_CHARGED)
			.addTag(ElementalReactionTags.LUNAR_BLOOM_REACTION)
			.add(ElementalReactions.LUNAR_CRYSTALLIZE);

		valueLookupBuilder(ElementalReactionTags.LUNAR_BLOOM_REACTION)
			.add(ElementalReactions.LUNAR_DENDRO_BLOOM)
			.add(ElementalReactions.LUNAR_HYDRO_BLOOM)
			.add(ElementalReactions.LUNAR_QUICKEN_BLOOM);

		valueLookupBuilder(ElementalReactionTags.MELT_REACTION)
			.add(ElementalReactions.CRYO_MELT)
			.add(ElementalReactions.PYRO_CRYO_MELT)
			.add(ElementalReactions.PYRO_FROZEN_MELT);

		valueLookupBuilder(ElementalReactionTags.VAPORIZE_REACTION)
			.add(ElementalReactions.PYRO_VAPORIZE)
			.add(ElementalReactions.HYDRO_VAPORIZE);

		valueLookupBuilder(ElementalReactionTags.SUPERCONDUCT_REACTION)
			.add(ElementalReactions.SUPERCONDUCT)
			.add(ElementalReactions.FROZEN_SUPERCONDUCT);

		valueLookupBuilder(ElementalReactionTags.BURNING_REACTION)
			.add(ElementalReactions.BURNING)
			.add(ElementalReactions.QUICKEN_BURNING);

		valueLookupBuilder(ElementalReactionTags.SHATTER_REACTION)
			.add(ElementalReactions.SHATTER)
			.add(ElementalReactions.GEO_SHATTER);

		valueLookupBuilder(ElementalReactionTags.BLOOM_REACTION)
			.add(ElementalReactions.HYDRO_BLOOM)
			.add(ElementalReactions.DENDRO_BLOOM)
			.add(ElementalReactions.QUICKEN_BLOOM);

		valueLookupBuilder(ElementalReactionTags.SWIRL_REACTION)
			.add(ElementalReactions.PYRO_SWIRL)
			.add(ElementalReactions.HYDRO_SWIRL)
			.add(ElementalReactions.ELECTRO_SWIRL)
			.add(ElementalReactions.CRYO_SWIRL)
			.add(ElementalReactions.FROZEN_SWIRL);

		valueLookupBuilder(ElementalReactionTags.CRYSTALLIZE_REACTION)
			.add(ElementalReactions.PYRO_CRYSTALLIZE)
			.add(ElementalReactions.HYDRO_CRYSTALLIZE)
			.add(ElementalReactions.ELECTRO_CRYSTALLIZE)
			.add(ElementalReactions.CRYO_CRYSTALLIZE)
			.add(ElementalReactions.FROZEN_CRYSTALLIZE);
	}
}
