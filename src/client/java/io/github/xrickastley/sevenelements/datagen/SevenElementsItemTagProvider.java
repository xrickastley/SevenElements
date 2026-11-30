package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.registry.SevenElementsItemTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;

public class SevenElementsItemTagProvider extends FabricTagProvider<Item> {
	public SevenElementsItemTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, RegistryKeys.ITEM, registryLookup);
	}

	@Override
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		getOrCreateTagBuilder(SevenElementsItemTags.HEAVY_WEAPON)
			.forceAddTag(ItemTags.AXES)
			.forceAddTag(ItemTags.PICKAXES)
			.add(Items.MACE);

		getOrCreateTagBuilder(SevenElementsItemTags.ALL_SMITHABLE)
			.forceAddTag(SevenElementsItemTags.ARMOR_SMITHABLE)
			.forceAddTag(SevenElementsItemTags.WEAPON_SMITHABLE);

		getOrCreateTagBuilder(SevenElementsItemTags.ARMOR_SMITHABLE)
			.forceAddTag(ItemTags.ARMOR_ENCHANTABLE);

		getOrCreateTagBuilder(SevenElementsItemTags.WEAPON_SMITHABLE)
			.forceAddTag(ItemTags.WEAPON_ENCHANTABLE)
			.add(Items.TRIDENT);
	}
}
