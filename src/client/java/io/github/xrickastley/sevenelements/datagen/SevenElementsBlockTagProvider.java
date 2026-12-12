package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.references.SevenElementsBlockItemIds;
import io.github.xrickastley.sevenelements.registry.SevenElementsBlockTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.references.BlockItemIds;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;

public class SevenElementsBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
	public SevenElementsBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	protected void addTags(HolderLookup.Provider wrapperLookup) {
		builder(BlockTags.MINEABLE_WITH_PICKAXE)
			.add(SevenElementsBlockItemIds.INFUSION_TABLE);

		builder(BlockTags.NEEDS_IRON_TOOL)
			.add(SevenElementsBlockItemIds.INFUSION_TABLE);

		builder(SevenElementsBlockTags.PROGRESSES_DENDRO_ATTUNEMENT)
			.forceAddTag(BlockTags.BEE_GROWABLES)
			.forceAddTag(BlockTags.FLOWERS)
			.forceAddTag(BlockTags.LEAVES)
			.forceAddTag(BlockItemTags.SAPLINGS.block())
			.add(BlockItemIds.MOSS_BLOCK.block());

		builder(SevenElementsBlockTags.PROGRESSES_GEO_ATTUNEMENT)
			.forceAddTag(BlockTags.BASE_STONE_OVERWORLD)
			.add(BlockItemIds.DEEPSLATE_COAL_ORE.block())
			.add(BlockItemIds.DEEPSLATE_COPPER_ORE.block())
			.add(BlockItemIds.DEEPSLATE_DIAMOND_ORE.block())
			.add(BlockItemIds.DEEPSLATE_EMERALD_ORE.block())
			.add(BlockItemIds.DEEPSLATE_GOLD_ORE.block())
			.add(BlockItemIds.DEEPSLATE_IRON_ORE.block())
			.add(BlockItemIds.DEEPSLATE_LAPIS_ORE.block())
			.add(BlockItemIds.DEEPSLATE_REDSTONE_ORE.block());
	}
}
