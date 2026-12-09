package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.entity.SevenElementsEntityType;
import io.github.xrickastley.sevenelements.registry.SevenElementsEntityTypeTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;

public class SevenElementsEntityTypeTagProvider extends FabricTagProvider<EntityType<?>> {
	public SevenElementsEntityTypeTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, RegistryKeys.ENTITY_TYPE, registryLookup);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		getOrCreateTagBuilder(SevenElementsEntityTypeTags.CAN_BE_WILDERNESS)
			.add(EntityType.ZOMBIE)
			.add(EntityType.HUSK)
			.add(EntityType.DROWNED)
			.add(EntityType.SKELETON)
			.add(EntityType.STRAY)
			.add(EntityType.BOGGED);

		getOrCreateTagBuilder(SevenElementsEntityTypeTags.IGNORED_TARGETS)
			.add(EntityType.ARMOR_STAND)
			.add(SevenElementsEntityType.DENDRO_CORE);

		getOrCreateTagBuilder(SevenElementsEntityTypeTags.DEALS_PYRO_DAMAGE)
			.add(EntityType.BLAZE)
			.add(EntityType.MAGMA_CUBE);

		getOrCreateTagBuilder(SevenElementsEntityTypeTags.DEALS_HYDRO_DAMAGE)
			.add(EntityType.AXOLOTL)
			.add(EntityType.DROWNED)
			.add(EntityType.ELDER_GUARDIAN)
			.add(EntityType.GUARDIAN);

		getOrCreateTagBuilder(SevenElementsEntityTypeTags.DEALS_ANEMO_DAMAGE)
			.add(EntityType.BREEZE);

		getOrCreateTagBuilder(SevenElementsEntityTypeTags.DEALS_CRYO_DAMAGE)
			.add(EntityType.SNOW_GOLEM)
			.add(EntityType.STRAY);
	}
}
