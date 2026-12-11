package io.github.xrickastley.sevenelements.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.item.SevenElementsSmithingTemplateItem;
import io.github.xrickastley.sevenelements.recipe.display.SevenElementsSlotDisplay;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;

public class SmithingModificationRecipe implements SmithingRecipe {
	final Optional<Ingredient> template;
	final Ingredient base;
	final Optional<Ingredient> addition;
	private @Nullable PlacementInfo ingredientPlacement;

	public SmithingModificationRecipe(Optional<Ingredient> template, Ingredient base, Optional<Ingredient> addition) {
		this.template = template;
		this.base = base;
		this.addition = addition;
	}

	public ItemStack assemble(SmithingRecipeInput smithingRecipeInput, HolderLookup.Provider wrapperLookup) {
		return SmithingModificationRecipe.craft(wrapperLookup, smithingRecipeInput.base(), smithingRecipeInput.template());
	}

	public static ItemStack craft(HolderLookup.Provider registries, ItemStack base, ItemStack template) {
		if (!(template.getItem() instanceof final SevenElementsSmithingTemplateItem template2))
			return ItemStack.EMPTY;

		final ItemStack result = base.copy();

		result.applyComponentsAndValidate(template2.getComponentChanges());

		if (ItemStack.matches(result, base))
			return ItemStack.EMPTY;

		return result;
	}

	@Override
	public Optional<Ingredient> templateIngredient() {
		return this.template;
	}

	@Override
	public Ingredient baseIngredient() {
		return this.base;
	}

	@Override
	public Optional<Ingredient> additionIngredient() {
		return this.addition;
	}

	@Override
	public RecipeSerializer<SmithingModificationRecipe> getSerializer() {
		return SevenElementsRecipeSerializer.SMITHING_MODIFICATION;
	}

	@Override
	public PlacementInfo placementInfo() {
		if (this.ingredientPlacement == null) {
			this.ingredientPlacement = PlacementInfo.createFromOptionals(List.of(this.template, Optional.of(this.base), this.addition));
		}

		return this.ingredientPlacement;
	}

	@Override
	public List<RecipeDisplay> display() {
		SlotDisplay slotDisplay = Ingredient.optionalIngredientToDisplay(Optional.of(this.base));
		SlotDisplay slotDisplay2 = Ingredient.optionalIngredientToDisplay(this.addition);
		SlotDisplay slotDisplay3 = Ingredient.optionalIngredientToDisplay(this.template);
		return List.of(
			new SmithingRecipeDisplay(
				slotDisplay3,
				slotDisplay,
				slotDisplay2,
				new SevenElementsSlotDisplay.SmithingAttunementSlotDisplay(slotDisplay, slotDisplay3),
				new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)
			)
		);
	}

	public static class Serializer implements RecipeSerializer<SmithingModificationRecipe> {
		private static final MapCodec<SmithingModificationRecipe> CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					Ingredient.CODEC.optionalFieldOf("template").forGetter(recipe -> recipe.template),
					Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
					Ingredient.CODEC.optionalFieldOf("addition").forGetter(recipe -> recipe.addition)
				)
				.apply(instance, SmithingModificationRecipe::new)
		);

		public static final StreamCodec<RegistryFriendlyByteBuf, SmithingModificationRecipe> PACKET_CODEC = StreamCodec.composite(
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.template,
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base,
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
			SmithingModificationRecipe::new
		);

		@Override
		public MapCodec<SmithingModificationRecipe> codec() {
			return Serializer.CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SmithingModificationRecipe> streamCodec() {
			return Serializer.PACKET_CODEC;
		}
	}
}
