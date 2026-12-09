package io.github.xrickastley.sevenelements.recipe;

import com.google.gson.JsonObject;

import java.util.stream.Stream;

import io.github.xrickastley.sevenelements.component.ElementalAttunementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.item.SevenElementsSmithingTemplateItem;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.world.World;

public class SmithingModificationRecipe implements SmithingRecipe {
	private final Identifier id;
	final Ingredient template;
	final Ingredient base;
	final Ingredient addition;

	public SmithingModificationRecipe(Identifier id, Ingredient template, Ingredient base, Ingredient addition) {
		this.id = id;
		this.template = template;
		this.base = base;
		this.addition = addition;
	}

	public boolean matches(Inventory inventory, World world) {
		return this.template.test(inventory.getStack(0))
			&& this.base.test(inventory.getStack(1))
			&& this.addition.test(inventory.getStack(2));
	}

	public ItemStack craft(Inventory inventory, DynamicRegistryManager registryManager) {
		ItemStack itemStack = inventory.getStack(1);

		if (!this.base.test(itemStack)) return ItemStack.EMPTY;

		if (!(inventory.getStack(0).getItem() instanceof final SevenElementsSmithingTemplateItem template))
			return ItemStack.EMPTY;

		final ItemStack result = itemStack.copy();

		template.applyModifiers(result);

		if (ItemStack.areEqual(result, itemStack))
			return ItemStack.EMPTY;

		return result;
	}

	@Override
	public ItemStack getOutput(DynamicRegistryManager registryManager) {
		final ItemStack itemStack = new ItemStack(Items.IRON_SWORD);

		ElementalAttunementComponent.applyAttunement(itemStack, Element.PYRO);

		return itemStack;
	}

	@Override
	public boolean testTemplate(ItemStack stack) {
		return this.template.test(stack);
	}

	@Override
	public boolean testBase(ItemStack stack) {
		return this.base.test(stack);
	}

	@Override
	public boolean testAddition(ItemStack stack) {
		return this.addition.test(stack);
	}

	@Override
	public Identifier getId() {
		return this.id;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SevenElementsRecipeSerializer.SMITHING_MODIFICATION;
	}

	@Override
	public boolean isEmpty() {
		return Stream.of(this.template, this.base, this.addition)
			.anyMatch(Ingredient::isEmpty);
	}

	public static class Serializer implements RecipeSerializer<SmithingModificationRecipe> {
		public SmithingModificationRecipe read(Identifier identifier, JsonObject jsonObject) {
			Ingredient ingredient = Ingredient.fromJson(JsonHelper.getElement(jsonObject, "template"));
			Ingredient ingredient2 = Ingredient.fromJson(JsonHelper.getElement(jsonObject, "base"));
			Ingredient ingredient3 = Ingredient.fromJson(JsonHelper.getElement(jsonObject, "addition"));
			return new SmithingModificationRecipe(identifier, ingredient, ingredient2, ingredient3);
		}

		public SmithingModificationRecipe read(Identifier identifier, PacketByteBuf packetByteBuf) {
			Ingredient ingredient = Ingredient.fromPacket(packetByteBuf);
			Ingredient ingredient2 = Ingredient.fromPacket(packetByteBuf);
			Ingredient ingredient3 = Ingredient.fromPacket(packetByteBuf);
			return new SmithingModificationRecipe(identifier, ingredient, ingredient2, ingredient3);
		}

		public void write(PacketByteBuf packetByteBuf, SmithingModificationRecipe smithingModificationRecipe) {
			smithingModificationRecipe.template.write(packetByteBuf);
			smithingModificationRecipe.base.write(packetByteBuf);
			smithingModificationRecipe.addition.write(packetByteBuf);
		}
	}
}
