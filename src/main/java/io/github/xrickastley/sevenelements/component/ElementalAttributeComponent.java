package io.github.xrickastley.sevenelements.component;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import java.util.Optional;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.interfaces.AttributeModifyingComponent;
import io.github.xrickastley.sevenelements.component.interfaces.ElementModifyingComponent;
import io.github.xrickastley.sevenelements.component.interfaces.TooltipProvider;
import io.github.xrickastley.sevenelements.element.ElementalApplication.Builder;
import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.item.ItemComponent;

public final class ElementalAttributeComponent
	extends ItemComponent
	implements AttributeModifyingComponent, ElementModifyingComponent, TooltipProvider
{
	private static final Logger LOGGER = SevenElements.sublogger();

	public static final ComponentKey<ElementalAttributeComponent> KEY = ComponentRegistry.getOrCreate(SevenElements.identifier("elemental_attribute"), ElementalAttributeComponent.class);

	public ElementalAttributeComponent(ItemStack stack) {
		super(stack);
	}

	public static void applyAttribute(ItemStack stack, ElementalAttribute attribute) {
		final ElementalAttributeComponent component = ElementalAttributeComponent.get(stack);

		if (component == null) return;

		component.setAttribute(attribute);
	}

	public static boolean removeAttribute(ItemStack stack) {
		if (!ElementalAttributeComponent.hasAttribute(stack))
			return false;

		final ElementalAttributeComponent component = ElementalAttributeComponent.get(stack);

		if (component == null)
			return false;

		component.remove("attribute");

		return true;
	}

	public static boolean hasAttribute(ItemStack stack) {
		return Optional
			.ofNullable(ElementalAttributeComponent.get(stack))
			.map(ElementalAttributeComponent::hasAttribute)
			.orElse(false);
	}

	public static boolean hasAttribute(ItemStack stack, ElementalAttribute attribute) {
		return ElementalAttributeComponent.hasAttribute(stack)
			&& ElementalAttributeComponent.get(stack).attribute() == attribute;
	}

	public static @Nullable ElementalAttributeComponent get(ItemStack stack) {
		return ElementalAttributeComponent.KEY.maybeGet(stack).orElse(null);
	}

	public @Nullable ElementalAttribute attribute() {
		return this.hasAttribute()
			? ElementalAttribute.NON_ENTRY_REGISTRY_CODEC
				.parse(NbtOps.INSTANCE, this.getTag("attribute"))
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
			: null;
	}

	public boolean hasAttribute() {
		return this.hasTag("attribute", NbtElement.STRING_TYPE);
	}

	private void setAttribute(ElementalAttribute atttribute) {
		this.getOrCreateRootTag().put(
			"attribute",
			ElementalAttribute.NON_ENTRY_REGISTRY_CODEC
				.encodeStart(NbtOps.INSTANCE, atttribute)
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
		);
	}

	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, EquipmentSlot slot) {
		return slot == EquipmentSlot.MAINHAND && this.hasAttribute() && ElementalInfusionComponent.hasInfusion(stack)
			? this.attribute().getElementAttributeModifiers(ElementalInfusionComponent.get(stack).getElement(stack))
			: HashMultimap.create();
	}

	@Override
	public @Nullable Text getSymbol() {
		return this.attribute().getSymbol();
	}

	@Override
	public Builder modifyApplication(Builder application) {
		return this.attribute().modifyApplication(application.attributes(this.attribute()));
	}

	@Override
	public boolean shouldModify(ElementalInfusionComponent component) {
		return this.hasAttribute() && this.attribute().canApply(component.elementalInfusion());
	}

	@Override
	public void appendTooltip(@Nullable PlayerEntity player, TooltipContext context, Consumer<Text> tooltip) {
		if (!this.hasAttribute()) return;

		tooltip.accept(
			TextHelper.join(
				Text.translatable("item.seven-elements.components.elemental_attribute.attribute")
					.formatted(Formatting.GRAY),
				this.attribute().getStyledName(),
				context.isAdvanced()
					? TextHelper.join(" (", this.attribute().getId().toString(), ")").formatted(Formatting.DARK_GRAY)
					: Text.empty()
			)
		);
	}

	static {
		AttributeModifyingComponent.register(ElementalAttributeComponent.KEY);
		ElementModifyingComponent.register(ElementalAttributeComponent.KEY);
	}
}
