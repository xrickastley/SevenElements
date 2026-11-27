package io.github.xrickastley.sevenelements.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;

public class SevenElementsDynamicRegistryProvider extends FabricDynamicRegistryProvider {
	private final List<RegistryKey<? extends Registry<?>>> registryKeys = List.of(
		RegistryKeys.DAMAGE_TYPE
	);

	public SevenElementsDynamicRegistryProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup registries, Entries entries) {
		this.registryKeys
			.stream()
			.map(registries::getWrapperOrThrow)
			.forEach(entries::addAll);
	}

	@Override
	public String getName() {
		return "Dynamic Registries [" + registryKeys.stream().map(RegistryKey::toString).collect(Collectors.joining(", ")) + "]";
	}
}
