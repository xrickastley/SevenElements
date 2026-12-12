package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.datagen.provider.SevenElementsTagProvider;
import io.github.xrickastley.sevenelements.references.ElementalReactionIds;
import io.github.xrickastley.sevenelements.registry.ElementalReactionTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;

public class SevenElementsElementalReactionTagProvider extends SevenElementsTagProvider.ElementalReactionTagProvider {
	public SevenElementsElementalReactionTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void addTags(HolderLookup.Provider wrapperLookup) {
		builder(ElementalReactionTags.LUNAR_REACTION)
			.add(ElementalReactionIds.LUNAR_CHARGED)
			.addTag(ElementalReactionTags.LUNAR_BLOOM_REACTION)
			.add(ElementalReactionIds.LUNAR_CRYSTALLIZE);

		builder(ElementalReactionTags.LUNAR_BLOOM_REACTION)
			.add(ElementalReactionIds.LUNAR_DENDRO_BLOOM)
			.add(ElementalReactionIds.LUNAR_HYDRO_BLOOM)
			.add(ElementalReactionIds.LUNAR_QUICKEN_BLOOM);

		builder(ElementalReactionTags.MELT_REACTION)
			.add(ElementalReactionIds.CRYO_MELT)
			.add(ElementalReactionIds.PYRO_CRYO_MELT)
			.add(ElementalReactionIds.PYRO_FROZEN_MELT);

		builder(ElementalReactionTags.VAPORIZE_REACTION)
			.add(ElementalReactionIds.PYRO_VAPORIZE)
			.add(ElementalReactionIds.HYDRO_VAPORIZE);

		builder(ElementalReactionTags.SUPERCONDUCT_REACTION)
			.add(ElementalReactionIds.SUPERCONDUCT)
			.add(ElementalReactionIds.FROZEN_SUPERCONDUCT);

		builder(ElementalReactionTags.BURNING_REACTION)
			.add(ElementalReactionIds.BURNING)
			.add(ElementalReactionIds.QUICKEN_BURNING);

		builder(ElementalReactionTags.SHATTER_REACTION)
			.add(ElementalReactionIds.SHATTER)
			.add(ElementalReactionIds.GEO_SHATTER);

		builder(ElementalReactionTags.BLOOM_REACTION)
			.add(ElementalReactionIds.HYDRO_BLOOM)
			.add(ElementalReactionIds.DENDRO_BLOOM)
			.add(ElementalReactionIds.QUICKEN_BLOOM);

		builder(ElementalReactionTags.SWIRL_REACTION)
			.add(ElementalReactionIds.PYRO_SWIRL)
			.add(ElementalReactionIds.HYDRO_SWIRL)
			.add(ElementalReactionIds.ELECTRO_SWIRL)
			.add(ElementalReactionIds.CRYO_SWIRL)
			.add(ElementalReactionIds.FROZEN_SWIRL);

		builder(ElementalReactionTags.CRYSTALLIZE_REACTION)
			.add(ElementalReactionIds.PYRO_CRYSTALLIZE)
			.add(ElementalReactionIds.HYDRO_CRYSTALLIZE)
			.add(ElementalReactionIds.ELECTRO_CRYSTALLIZE)
			.add(ElementalReactionIds.CRYO_CRYSTALLIZE)
			.add(ElementalReactionIds.FROZEN_CRYSTALLIZE);
	}
}
