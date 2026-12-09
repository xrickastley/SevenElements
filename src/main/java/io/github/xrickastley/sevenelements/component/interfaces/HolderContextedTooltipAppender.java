package io.github.xrickastley.sevenelements.component.interfaces;

import java.util.function.Consumer;

import net.minecraft.component.ComponentHolder;
import net.minecraft.item.Item;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;

public interface HolderContextedTooltipAppender {
	void appendTooltip(ComponentHolder holder, Item.TooltipContext context, Consumer<Text> tooltip, TooltipType type);
}
