package io.github.xrickastley.sevenelements.datagen.provider;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistryKeys;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider.FabricValueLookupTagProvider;
import net.minecraft.registry.RegistryWrapper;

public class SevenElementsTagProvider {
	public abstract static class ElementalReactionTagProvider extends FabricValueLookupTagProvider<ElementalReaction> {
		public ElementalReactionTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
			super(output, SevenElementsRegistryKeys.ELEMENTAL_REACTION, registriesFuture, reaction -> reaction.getRegistryEntry().registryKey());
		}
	}
}
