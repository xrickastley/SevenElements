package io.github.xrickastley.sevenelements.component;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.serialization.Codec;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.interfaces.AttributeModifyingComponent;
import io.github.xrickastley.sevenelements.component.interfaces.ElementModifyingComponent;
import io.github.xrickastley.sevenelements.element.ElementalApplication.Builder;
import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

public record ElementalAttributeComponent(ElementalAttribute attribute) implements AttributeModifyingComponent, ElementModifyingComponent, TooltipProvider {
	public static final Codec<ElementalAttributeComponent> CODEC = ElementalAttribute.NON_ENTRY_REGISTRY_CODEC.xmap(ElementalAttributeComponent::new, ElementalAttributeComponent::attribute);

	public static boolean hasAttribute(ItemStack stack) {
		return stack.has(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT);
	}

	public static boolean hasAttribute(ItemStack stack, ElementalAttribute attribute) {
		return ElementalAttributeComponent.hasAttribute(stack)
			&& stack.get(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT).attribute == attribute;
	}

	@Override
	public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, EquipmentSlotGroup slot) {
		return slot == EquipmentSlotGroup.MAINHAND && stack.has(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT)
			? attribute.getElementAttributeModifiers(stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT).getElement(stack))
			: HashMultimap.create();
	}

	@Override
	public @Nullable Component getSymbol() {
		return this.attribute.getSymbol();
	}

	@Override
	public Builder modifyApplication(Builder application) {
		return this.attribute.modifyApplication(application.attributes(this.attribute));
	}

	@Override
	public boolean shouldModify(ElementalInfusionComponent component) {
		return this.attribute.canApply(component.elementalInfusion());
	}

	@Override
	public void addToTooltip(TooltipContext context, Consumer<Component> textConsumer, TooltipFlag type, DataComponentGetter components) {
		textConsumer.accept(
			TextHelper.join(
				Component.translatable("item.seven-elements.components.elemental_attribute.attribute")
					.withStyle(ChatFormatting.GRAY),
				this.attribute.getStyledName(),
				type.isAdvanced()
					? TextHelper.join(" (", this.attribute.getId().toString(), ")").withStyle(ChatFormatting.DARK_GRAY)
					: Component.empty()
			)
		);
	}
}
