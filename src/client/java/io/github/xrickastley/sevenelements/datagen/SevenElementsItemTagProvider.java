package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.registry.SevenElementsItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;

public class SevenElementsItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public SevenElementsItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void addTags(HolderLookup.Provider wrapperLookup) {
		valueLookupBuilder(SevenElementsItemTags.HEAVY_WEAPON)
			.forceAddTag(ItemTags.AXES)
			.forceAddTag(ItemTags.PICKAXES)
			.add(Items.MACE);

		valueLookupBuilder(SevenElementsItemTags.ALL_SMITHABLE)
			.forceAddTag(SevenElementsItemTags.ARMOR_SMITHABLE)
			.forceAddTag(SevenElementsItemTags.WEAPON_SMITHABLE);

		valueLookupBuilder(SevenElementsItemTags.ARMOR_SMITHABLE)
			.forceAddTag(ItemTags.ARMOR_ENCHANTABLE);

		valueLookupBuilder(SevenElementsItemTags.WEAPON_SMITHABLE)
			.forceAddTag(ItemTags.WEAPON_ENCHANTABLE)
			.add(Items.TRIDENT);
	}
}
