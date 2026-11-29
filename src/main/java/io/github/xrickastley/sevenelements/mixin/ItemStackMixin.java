package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.ElementalAttunementComponent;
import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.component.interfaces.AttributeModifyingComponent;
import io.github.xrickastley.sevenelements.component.interfaces.ElementModifyingComponent;
import io.github.xrickastley.sevenelements.component.interfaces.HolderContextedTooltipAppender;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.interfaces.IItemStack;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.TextHelper;
import io.github.xrickastley.sevenelements.util.Util;

import net.minecraft.component.ComponentHolder;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements ComponentHolder, IItemStack {
	@Shadow
	private <T extends TooltipAppender> void appendTooltip(ComponentType<T> componentType, Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type) { throw new AssertionError(); }

	@Shadow
	public abstract Item getItem();

	@Shadow
	public abstract Text getName();

	@Shadow
	public abstract boolean hasGlint();

	@Unique 
	private <T extends HolderContextedTooltipAppender> void sevenelements$appendTooltip(ComponentType<T> componentType, Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type) {
		final T tooltipAppender = this.get(componentType);
		
		if (tooltipAppender != null)
			tooltipAppender.appendTooltip((ItemStack)(Object) this, context, textConsumer, type);
	}

	@ModifyReturnValue(
		method = "getName",
		at = @At("RETURN")
	)
	private Text modifyName(Text original) {
		final @Nullable ElementalInfusionComponent component = this.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);

		if (
			component == null
			|| !component.hasElementalInfusion()
			|| Util.isCalledBy(ItemStack.class, "sevenelements$getTrueName", 1)
		) return original;

		final Element element = component.getElement();

		final Text symbols = ElementModifyingComponent.getComponents(this)
			.map(ElementModifyingComponent::getSymbol)
			.collect(TextHelper.joiningCollector(Text.literal(" "), Text.literal(" "), Text.empty()));

		return TextHelper.join(
			original,
			TextHelper.noModifiers(TextHelper.color(TextHelper.join(" [", element.getText(), symbols, "]"), element.getColor()))
		);
	}

	@Inject(
		method = "getTooltip",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/ItemStack;appendTooltip(Lnet/minecraft/component/ComponentType;Lnet/minecraft/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/item/tooltip/TooltipType;)V",
			ordinal = 1,
			shift = At.Shift.AFTER
		)
	)
	private void addAttunementData(Item.TooltipContext context, @Nullable PlayerEntity player, TooltipType type, CallbackInfoReturnable<List<Text>> cir, @Local Consumer<Text> consumer) {
		this.appendTooltip(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT, context, consumer, type);
		this.appendTooltip(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT, context, consumer, type);
	}

	@Inject(
		method = "getTooltip",
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
			ordinal = 3
		)
	)
	private void addInfusionData(Item.TooltipContext context, @Nullable PlayerEntity player, TooltipType type, CallbackInfoReturnable<List<Text>> cir, @Local List<Text> list) {
		this.sevenelements$appendTooltip(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT, context, list::add, type);
	}

	@Inject(
		method = "applyAttributeModifier",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/enchantment/EnchantmentHelper;applyAttributeModifiers(Lnet/minecraft/item/ItemStack;Lnet/minecraft/component/type/AttributeModifierSlot;Ljava/util/function/BiConsumer;)V"
		)
	)
	private void applyAttributeModifyingComponents(AttributeModifierSlot slot, BiConsumer<RegistryEntry<EntityAttribute>, EntityAttributeModifier> attributeModifierConsumer, CallbackInfo ci) {
		AttributeModifyingComponent.applyModifiers((ItemStack)(Object) this, slot, attributeModifierConsumer);
	}

	@ModifyExpressionValue(
		method = "appendAttributeModifierTooltip",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/attribute/EntityAttributeModifier$Operation;getId()I"
		)
	)
	private int modifyIdForMultiplicativeLikeAttributes(int original, @Local(argsOnly = true) RegistryEntry<EntityAttribute> attribute) {
		return SevenElementsAttributes.isMultiplicativeLikeAttribute(attribute)
			? 1
			: original;
	}

	@Unique
	@Override
	public final Text sevenelements$getTrueName() {
		// Do this so that any other injects to ItemStack#getName work properly with Seven Elements.
		return this.getName();
	}

	@Unique
	@Override
	public final boolean sevenelements$hasElementalGlint() {
		return JavaScriptUtil.nullishCoalesing(this.get(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE), Boolean.TRUE)
			&& (this.contains(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT) || this.sevenelements$hasAttunementGlint());
	}

	@Unique
	@Override
	public final boolean sevenelements$hasAttunementGlint() {
		return JavaScriptUtil.nullishCoalesing(this.get(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE), Boolean.TRUE)
			&& this.contains(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT)
			&& (this.getItem() instanceof ArmorItem
				|| ClassInstanceUtil.nonNullEquals(
					ClassInstanceUtil.mapOrNull(this.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT), ElementalInfusionComponent::getElement),
					ClassInstanceUtil.mapOrNull(this.get(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT), ElementalAttunementComponent::element)
				)
			);
	}
}
