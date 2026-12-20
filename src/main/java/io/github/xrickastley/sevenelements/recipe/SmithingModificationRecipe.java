package io.github.xrickastley.sevenelements.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.item.SevenElementsSmithingTemplateItem;
import io.github.xrickastley.sevenelements.recipe.display.SevenElementsSlotDisplay;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.IngredientPlacement;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.recipe.display.SmithingRecipeDisplay;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.RegistryWrapper;

public class SmithingModificationRecipe implements SmithingRecipe {
	final Optional<Ingredient> template;
	final Optional<Ingredient> base;
	final Optional<Ingredient> addition;
	private @Nullable IngredientPlacement ingredientPlacement;

	public SmithingModificationRecipe(Optional<Ingredient> template, Optional<Ingredient> base, Optional<Ingredient> addition) {
		this.template = template;
		this.base = base;
		this.addition = addition;
	}

	public ItemStack craft(SmithingRecipeInput smithingRecipeInput, RegistryWrapper.WrapperLookup wrapperLookup) {
		return SmithingModificationRecipe.craft(wrapperLookup, smithingRecipeInput.base(), smithingRecipeInput.template());
	}

	public static ItemStack craft(RegistryWrapper.WrapperLookup registries, ItemStack base, ItemStack template) {
		if (!(template.getItem() instanceof final SevenElementsSmithingTemplateItem template2))
			return ItemStack.EMPTY;

		final ItemStack result = base.copy();

		result.applyChanges(template2.getComponentChanges());

		if (ItemStack.areEqual(result, base))
			return ItemStack.EMPTY;

		return result;
	}

	@Override
	public Optional<Ingredient> template() {
		return this.template;
	}

	@Override
	public Optional<Ingredient> base() {
		return this.base;
	}

	@Override
	public Optional<Ingredient> addition() {
		return this.addition;
	}

	@Override
	public RecipeSerializer<SmithingModificationRecipe> getSerializer() {
		return SevenElementsRecipeSerializer.SMITHING_MODIFICATION;
	}

	@Override
	public IngredientPlacement getIngredientPlacement() {
		if (this.ingredientPlacement == null) {
			this.ingredientPlacement = IngredientPlacement.forMultipleSlots(List.of(this.template, this.base, this.addition));
		}

		return this.ingredientPlacement;
	}

	@Override
	public List<RecipeDisplay> getDisplays() {
		SlotDisplay slotDisplay = Ingredient.toDisplay(this.base);
		SlotDisplay slotDisplay2 = Ingredient.toDisplay(this.addition);
		SlotDisplay slotDisplay3 = Ingredient.toDisplay(this.template);
		return List.of(
			new SmithingRecipeDisplay(
				slotDisplay3,
				slotDisplay,
				slotDisplay2,
				new SevenElementsSlotDisplay.SmithingModificationSlotDisplay(slotDisplay, slotDisplay3),
				new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)
			)
		);
	}

	public static class Serializer implements RecipeSerializer<SmithingModificationRecipe> {
		private static final MapCodec<SmithingModificationRecipe> CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					Ingredient.CODEC.optionalFieldOf("template").forGetter(recipe -> recipe.template),
					Ingredient.CODEC.optionalFieldOf("base").forGetter(recipe -> recipe.base),
					Ingredient.CODEC.optionalFieldOf("addition").forGetter(recipe -> recipe.addition)
				)
				.apply(instance, SmithingModificationRecipe::new)
		);

		public static final PacketCodec<RegistryByteBuf, SmithingModificationRecipe> PACKET_CODEC = PacketCodec.tuple(
			Ingredient.OPTIONAL_PACKET_CODEC, recipe -> recipe.template,
			Ingredient.OPTIONAL_PACKET_CODEC, recipe -> recipe.base,
			Ingredient.OPTIONAL_PACKET_CODEC, recipe -> recipe.addition,
			SmithingModificationRecipe::new
		);

		@Override
		public MapCodec<SmithingModificationRecipe> codec() {
			return Serializer.CODEC;
		}

		@Override
		public PacketCodec<RegistryByteBuf, SmithingModificationRecipe> packetCodec() {
			return Serializer.PACKET_CODEC;
		}
	}
}
