package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.registry.SevenElementsItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;

public class SevenElementsItemTagProvider extends FabricTagProvider.ItemTagProvider {
	public SevenElementsItemTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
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
