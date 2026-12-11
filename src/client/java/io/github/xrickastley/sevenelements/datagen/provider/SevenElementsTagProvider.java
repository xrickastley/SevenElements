package io.github.xrickastley.sevenelements.datagen.provider;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistryKeys;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider.FabricIntrinsicHolderTagsProvider;
import net.minecraft.core.HolderLookup;

public class SevenElementsTagProvider {
	public abstract static class ElementalReactionTagProvider extends FabricIntrinsicHolderTagsProvider<ElementalReaction> {
		public ElementalReactionTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
			super(output, SevenElementsRegistryKeys.ELEMENTAL_REACTION, registriesFuture, reaction -> reaction.getRegistryEntry().key());
		}
	}
}
