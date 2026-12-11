package io.github.xrickastley.sevenelements.component.interfaces;

import java.util.function.Consumer;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

public interface HolderContextedTooltipAppender {
	void appendTooltip(DataComponentHolder holder, Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag type);
}
