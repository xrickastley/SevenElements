package io.github.xrickastley.sevenelements.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.xrickastley.sevenelements.block.SevenElementsBlocks;
import io.github.xrickastley.sevenelements.registry.SevenElementsBlockTags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;

public class SevenElementsBlockTagProvider extends FabricTagProvider.BlockTagProvider {
	public SevenElementsBlockTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(output, registryLookup);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
		valueLookupBuilder(BlockTags.PICKAXE_MINEABLE)
			.add(SevenElementsBlocks.INFUSION_TABLE);

		valueLookupBuilder(BlockTags.NEEDS_IRON_TOOL)
			.add(SevenElementsBlocks.INFUSION_TABLE);

		valueLookupBuilder(SevenElementsBlockTags.PROGRESSES_DENDRO_ATTUNEMENT)
			.forceAddTag(BlockTags.BEE_GROWABLES)
			.forceAddTag(BlockTags.FLOWERS)
			.forceAddTag(BlockTags.LEAVES)
			.forceAddTag(BlockTags.SAPLINGS)
			.add(Blocks.MOSS_BLOCK);

		valueLookupBuilder(SevenElementsBlockTags.PROGRESSES_GEO_ATTUNEMENT)
			.forceAddTag(BlockTags.BASE_STONE_OVERWORLD)
			.add(Blocks.DEEPSLATE_COAL_ORE)
			.add(Blocks.DEEPSLATE_COPPER_ORE)
			.add(Blocks.DEEPSLATE_DIAMOND_ORE)
			.add(Blocks.DEEPSLATE_EMERALD_ORE)
			.add(Blocks.DEEPSLATE_GOLD_ORE)
			.add(Blocks.DEEPSLATE_IRON_ORE)
			.add(Blocks.DEEPSLATE_LAPIS_ORE)
			.add(Blocks.DEEPSLATE_REDSTONE_ORE);
	}
}
