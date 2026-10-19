package io.github.xrickastley.sevenelements.component;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.serialization.Codec;

import io.github.xrickastley.sevenelements.component.interfaces.AttributeModifyingComponent;
import io.github.xrickastley.sevenelements.component.interfaces.ElementModifyingComponent;
import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.TextHelper;
import io.github.xrickastley.sevenelements.element.ElementalApplication.Builder;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public record ElementalAttributeComponent(ElementalAttribute attribute) implements AttributeModifyingComponent, ElementModifyingComponent, TooltipAppender {
	public static final Codec<ElementalAttributeComponent> CODEC = ElementalAttribute.NON_ENTRY_REGISTRY_CODEC.xmap(ElementalAttributeComponent::new, ElementalAttributeComponent::attribute);

	public static boolean hasAttribute(ItemStack stack) {
		return stack.contains(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT);
	}

	public static boolean hasAttribute(ItemStack stack, ElementalAttribute attribute) {
		return ElementalAttributeComponent.hasAttribute(stack)
			&& stack.get(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT).attribute == attribute;
	}

	@Override
	public Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> getModifiers(ItemStack stack, AttributeModifierSlot slot) {
		return slot == AttributeModifierSlot.MAINHAND && stack.contains(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT)
			? attribute.getElementAttributeModifiers(stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT).getElement())
			: HashMultimap.create();
	}

	@Override
	public @Nullable Text getSymbol() {
		return this.attribute.getSymbol();
	}

	@Override
	public Builder modifyApplication(Builder application) {
		return application.attributes(this.attribute);
	}

	@Override
	public boolean shouldModify(ElementalInfusionComponent component) {
		return this.attribute.canApply(component.elementalInfusion());
	}

	@Override
	public void appendTooltip(TooltipContext context, Consumer<Text> tooltip, TooltipType type) {
		tooltip.accept(
			TextHelper.join(
				Text.translatable("item.seven-elements.components.elemental_attribute.attribute")
					.formatted(Formatting.GRAY),
				TextHelper.color(
					TextHelper.join(
						JavaScriptUtil.nullishCoalesing(this.attribute.getSymbol().copy().append(" "), Text.empty()),
						this.attribute.getName()
					),
					this.attribute.getColor()
				),
				type.isAdvanced()
					? TextHelper.join(" (", this.attribute.getId().toString(), ")").formatted(Formatting.DARK_GRAY)
					: Text.empty()
			)
		);
	}
}
