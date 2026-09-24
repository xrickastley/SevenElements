package io.github.xrickastley.sevenelements.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.interfaces.ElementModifyingComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext.Builder;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.InternalCooldownTag;
import io.github.xrickastley.sevenelements.element.InternalCooldownType;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.component.ComponentMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import net.minecraft.world.World;

public record ElementalInfusionComponent(@Nullable ElementalApplication.Builder elementalInfusion, @Nullable InternalCooldownContext.Builder internalCooldown) implements TooltipAppender {
	private static final List<Element> ELEMENTS = List.of(Element.PYRO, Element.HYDRO, Element.ANEMO, Element.ELECTRO, Element.DENDRO, Element.CRYO, Element.GEO);
	private static final List<Double> GAUGE_UNITS = List.of(1.0, 1.5, 2.0);

	public static final Codec<ElementalInfusionComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		ElementalApplication.Builder.CODEC.fieldOf("elemental_infusion").forGetter(ElementalInfusionComponent::elementalInfusion),
		InternalCooldownContext.Builder.CODEC.optionalFieldOf("internal_cooldown", InternalCooldownContext.Builder.ofNone()).forGetter(ElementalInfusionComponent::internalCooldown)
	).apply(instance, ElementalInfusionComponent::new));

	@ApiStatus.Internal
	public static Pair<Element, Double> generateAndApplyInfusion(ItemStack stack, World world) {
		final ComponentMap components = stack.getComponents();

		final Element element = components.contains(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT)
			? components.get(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT).element()
			: ELEMENTS.get(world.getRandom().nextInt(ELEMENTS.size()));
		final double gaugeUnits = GAUGE_UNITS.get(world.getRandom().nextInt(GAUGE_UNITS.size()));

		ElementalInfusionComponent.applyInfusion(
			stack,
			ElementalApplication.builder()
				.element(element)
				.gaugeUnits(gaugeUnits),
			InternalCooldownContext.builder()
				.tag(InternalCooldownTag.of("seven-elements:elemental_infusion"))
				.type(InternalCooldownType.DEFAULT)
		);

		return new Pair<>(element, gaugeUnits);
	}

	public static Optional<ElementalDamageSource> applyToDamageSource(DamageSource source) {
		if (!source.isDirect() || !(source.getAttacker() instanceof final LivingEntity attacker)) 
			return Optional.empty();

		final ItemStack weapon = attacker.getWeaponStack();
		final @Nullable ElementalInfusionComponent component = weapon.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);

		if (component == null || !component.hasElementalInfusion()) 
			return Optional.empty();
	
		return Optional.of(
			new ElementalDamageSource(
				source,
				ElementModifyingComponent
					.getComponents(weapon)
					.reduce(
						component.elementalInfusion().copy(),
						(application, component2) -> component2.modifyApplication(application),
						ElementalApplication.Builder::fill
					),
				component.internalCooldown().build(attacker)
			)
		);
	}

	public static boolean applyInfusion(ItemStack stack, ElementalApplication.Builder elementalInfusion, InternalCooldownContext.Builder internalCooldown) {
		if (
			stack.contains(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT)
			&& stack.get(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT).element() != elementalInfusion.getElement()
		) return false;

		stack.set(
			SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT,
			new ElementalInfusionComponent(elementalInfusion, internalCooldown)
		);

		return true;
	}

	public static boolean removeInfusion(ItemStack stack) {
		if (!ElementalInfusionComponent.hasInfusion(stack)) return false;

		stack.remove(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);

		return true;
	}

	public static boolean hasInfusion(ItemStack stack) {
		return JavaScriptUtil.isTruthy(
			ClassInstanceUtil.mapOrNull(
				stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT),
				ElementalInfusionComponent::hasElementalInfusion
			)
		);
	}

	public static boolean hasInfusion(ItemStack stack, Element element) {
		return ElementalInfusionComponent.hasInfusion(stack)
			&& stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT).elementalInfusion.getElement() == element;
	}

	public static ElementalInfusionComponent ofNone() {
		return new ElementalInfusionComponent(null, null);
	}

	public boolean hasElementalInfusion() {
		return this.elementalInfusion != null;
	}

	@Deprecated
	public @Nullable ElementalApplication getElementalInfusion(LivingEntity target) {
		return this.hasElementalInfusion()
			? elementalInfusion.build(target)
			: null;
	}

	public @Nullable Element getElement() {
		return this.hasElementalInfusion()
			? elementalInfusion.getElement()
			: null;
	}

	public double getGaugeUnits() {
		return this.hasElementalInfusion()
			? elementalInfusion.getGaugeUnits()
			: 0;
	}

	public Optional<ElementalDamageSource> apply(DamageSource source) {
		if (!(source.getAttacker() instanceof final LivingEntity attacker) || !this.hasElementalInfusion())
			return Optional.empty();

		return Optional.of(
			new ElementalDamageSource(
				source,
				this.elementalInfusion(),
				this.internalCooldown().build(attacker)
			)
		);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;

		return obj instanceof final ElementalInfusionComponent component
			&& Objects.equals(this.elementalInfusion, component.elementalInfusion)
			&& Objects.equals(this.internalCooldown, component.internalCooldown);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.elementalInfusion, this.internalCooldown);
	}

	@Override
	public void appendTooltip(TooltipContext context, Consumer<Text> tooltip, TooltipType type) {
		final Builder icdContext = this.internalCooldown();

		tooltip.accept(
			Text.empty()
				.append(Text.translatable("item.seven-elements.components.elemental_infusion.infusion").formatted(Formatting.WHITE))
				.append(ElementalApplication.Builder.getText(this.elementalInfusion()))
		);

		@Nullable InternalCooldownTag tag = ClassInstanceUtil.mapOrNull(icdContext, Builder::getTag);

		final Text tagText = tag != null
			? tag.getText(Formatting.DARK_GRAY)
			: Text.literal("none").formatted(Formatting.RED);

		tooltip.accept(
			Text.empty()
				.append(Text.translatable("item.seven-elements.components.elemental_infusion.tag").formatted(Formatting.WHITE))
				.append(tagText)
		);

		final InternalCooldownType icdType = JavaScriptUtil.nullishCoalesing(
			ClassInstanceUtil.mapOrNull(icdContext, Builder::getType),
			InternalCooldownType.DEFAULT
		);

		tooltip.accept(
			Text.empty()
				.append(Text.translatable("item.seven-elements.components.elemental_infusion.type").formatted(Formatting.WHITE))
				.append(icdType.getText(true).formatted(Formatting.DARK_GRAY))
		);
	}
}
