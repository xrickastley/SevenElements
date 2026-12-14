package io.github.xrickastley.sevenelements.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class SevenElementsDynamicRegistryProvider extends FabricDynamicRegistryProvider {
	private final List<ResourceKey<? extends Registry<?>>> registryKeys = List.of(
		Registries.DAMAGE_TYPE,
		Registries.LOOT_TABLE
	);

	public SevenElementsDynamicRegistryProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void configure(HolderLookup.Provider registries, Entries entries) {
		this.registryKeys
			.stream()
			.map(registries::lookupOrThrow)
			.forEach(entries::addAll);
	}

	@Override
	public String getName() {
		return "Dynamic Registries [" + registryKeys.stream().map(ResourceKey::toString).collect(Collectors.joining(", ")) + "]";
	}
}
