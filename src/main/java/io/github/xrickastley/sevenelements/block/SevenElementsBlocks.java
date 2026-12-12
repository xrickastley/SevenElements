package io.github.xrickastley.sevenelements.block;

import io.github.xrickastley.sevenelements.references.SevenElementsBlockItemIds;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.world.level.block.Block;

public class SevenElementsBlocks {
	public static final Block INFUSION_TABLE = new InfusionTableBlock();

	public static void register() {
		register(SevenElementsBlockItemIds.INFUSION_TABLE, SevenElementsBlocks.INFUSION_TABLE);
	}

	public static void register(BlockItemId id, Block block) {
		Registry.register(BuiltInRegistries.BLOCK, id.block(), block);
	}
}
