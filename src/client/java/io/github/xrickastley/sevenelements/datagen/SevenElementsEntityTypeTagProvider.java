package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.references.SevenElementsEntityTypeIds;
import io.github.xrickastley.sevenelements.registry.SevenElementsEntityTypeTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityTypeIds;

public class SevenElementsEntityTypeTagProvider extends FabricTagsProvider.EntityTypeTagsProvider {
	public SevenElementsEntityTypeTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void addTags(HolderLookup.Provider wrapperLookup) {
		builder(SevenElementsEntityTypeTags.CAN_BE_WILDERNESS)
			.add(EntityTypeIds.ZOMBIE)
			.add(EntityTypeIds.HUSK)
			.add(EntityTypeIds.DROWNED)
			.add(EntityTypeIds.FROSTBITE)
			.add(EntityTypeIds.SKELETON)
			.add(EntityTypeIds.STRAY)
			.add(EntityTypeIds.BOGGED);

		builder(SevenElementsEntityTypeTags.IGNORED_TARGETS)
			.add(EntityTypeIds.ARMOR_STAND)
			.add(SevenElementsEntityTypeIds.DENDRO_CORE);

		builder(SevenElementsEntityTypeTags.DEALS_PYRO_DAMAGE)
			.add(EntityTypeIds.BLAZE)
			.add(EntityTypeIds.MAGMA_CUBE);

		builder(SevenElementsEntityTypeTags.DEALS_HYDRO_DAMAGE)
			.add(EntityTypeIds.AXOLOTL)
			.add(EntityTypeIds.DROWNED)
			.add(EntityTypeIds.ELDER_GUARDIAN)
			.add(EntityTypeIds.GUARDIAN);

		builder(SevenElementsEntityTypeTags.DEALS_ANEMO_DAMAGE)
			.add(EntityTypeIds.BREEZE);

		builder(SevenElementsEntityTypeTags.DEALS_CRYO_DAMAGE)
			.add(EntityTypeIds.FROSTBITE)
			.add(EntityTypeIds.SNOW_GOLEM)
			.add(EntityTypeIds.STRAY);
	}
}
