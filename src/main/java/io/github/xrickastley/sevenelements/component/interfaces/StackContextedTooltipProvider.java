package io.github.xrickastley.sevenelements.component.interfaces;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;

public interface StackContextedTooltipProvider {
	public static void appendTooltip(ComponentKey<? extends StackContextedTooltipProvider> component, ItemStack stack, @Nullable PlayerEntity player, TooltipContext context, Consumer<Text> textConsumer) {
		final StackContextedTooltipProvider provider = component.get(stack);

		if (provider == null) return;

		provider.appendTooltip(stack, player, context, textConsumer);
	}

	void appendTooltip(ItemStack stack, @Nullable PlayerEntity player, TooltipContext context, Consumer<Text> textConsumer);
}
