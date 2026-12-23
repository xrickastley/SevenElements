package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.registry.SevenElementsItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.ItemTags;

public class SevenElementsItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public SevenElementsItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void addTags(HolderLookup.Provider wrapperLookup) {
		builder(SevenElementsItemTags.HEAVY_WEAPON)
			.forceAddTag(ItemTags.AXES)
			.forceAddTag(ItemTags.PICKAXES)
			.add(ItemIds.MACE);

		builder(SevenElementsItemTags.ALL_SMITHABLE)
			.forceAddTag(SevenElementsItemTags.ARMOR_SMITHABLE)
			.forceAddTag(SevenElementsItemTags.WEAPON_SMITHABLE);

		builder(SevenElementsItemTags.ARMOR_SMITHABLE)
			.forceAddTag(ItemTags.ARMOR_ENCHANTABLE);

		builder(SevenElementsItemTags.WEAPON_SMITHABLE)
			.forceAddTag(ItemTags.WEAPON_ENCHANTABLE)
			.add(ItemIds.TRIDENT);

		builder(SevenElementsItemTags.CRYO_INNATE_INFUSION)
			.add(ItemIds.ICE_BALL);
	}
}
