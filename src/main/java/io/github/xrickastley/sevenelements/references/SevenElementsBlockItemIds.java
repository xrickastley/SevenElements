package io.github.xrickastley.sevenelements.references;

import io.github.xrickastley.sevenelements.SevenElements;
import net.minecraft.references.BlockItemId;

public class SevenElementsBlockItemIds {
	public static final BlockItemId INFUSION_TABLE = create("infusion_table");

	private static BlockItemId create(String name) {
		return BlockItemId.create(SevenElements.identifier("infusion_table"), SevenElements.identifier("infusion_table"));
	}
}
