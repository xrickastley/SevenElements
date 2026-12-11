package io.github.xrickastley.sevenelements.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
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
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;

public record ElementalInfusionComponent(ElementalApplication.Builder elementalInfusion, @Nullable InternalCooldownContext.Builder internalCooldown) implements TooltipProvider {
	private static final List<Element> ELEMENTS = List.of(Element.PYRO, Element.HYDRO, Element.ANEMO, Element.ELECTRO, Element.DENDRO, Element.CRYO, Element.GEO);
	private static final List<Double> GAUGE_UNITS = List.of(1.0, 1.5, 2.0);
	private static final InternalCooldownTag INTERNAL_COOLDOWN_TAG = InternalCooldownTag.of("seven-elements:elemental_infusion");

	public static final Codec<ElementalInfusionComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		ElementalApplication.Builder.CODEC.fieldOf("elemental_infusion").forGetter(ElementalInfusionComponent::elementalInfusion),
		InternalCooldownContext.Builder.CODEC.optionalFieldOf("internal_cooldown", InternalCooldownContext.Builder.ofNone()).forGetter(ElementalInfusionComponent::internalCooldown)
	).apply(instance, ElementalInfusionComponent::new));

	public static final Identifier BY_INFUSION_COMPONENT_PHASE
		 = ElementComponent.addInfusionMethod(
			SevenElements.identifier("by_infusion_component"),
			ElementalInfusionComponent::applyInfusion
		);

	public static final Identifier BY_INNATE_INFUSION_PHASE
		 = ElementComponent.addInfusionMethod(
			SevenElements.identifier("by_innate_infusion"),
			ElementalInfusionComponent::applyInnateInfusion
		);

	public ElementalInfusionComponent {
		elementalInfusion = elementalInfusion.toImmutable();
	}

	@ApiStatus.Internal
	public static InfusionContext generateAndApplyInfusion(ItemStack stack, Level world) {
		final DataComponentMap components = stack.getComponents();

		final Element element = components.has(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT)
			? components.get(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT).element()
			: ELEMENTS.get(world.getRandom().nextInt(ELEMENTS.size()));
		final double gaugeUnits = GAUGE_UNITS.get(world.getRandom().nextInt(GAUGE_UNITS.size()));

		ElementalInfusionComponent.applyInfusion(
			stack,
			ElementalApplication.builder()
				.element(element)
				.gaugeUnits(gaugeUnits),
			InternalCooldownContext.builder()
				.tag(ElementalInfusionComponent.INTERNAL_COOLDOWN_TAG)
				.type(InternalCooldownType.DEFAULT)
		);

		return new InfusionContext(element, gaugeUnits);
	}

	public static Optional<ElementalDamageSource> applyInfusion(DamageSource source) {
		if (!source.isDirect() || !(source.getEntity() instanceof final LivingEntity attacker))
			return Optional.empty();

		final ItemStack weapon = attacker.getWeaponItem();
		final @Nullable ElementalInfusionComponent component = weapon.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);

		return component == null
			? Optional.empty()
			: component.apply(weapon, source);
	}

	public static Optional<ElementalDamageSource> applyInnateInfusion(DamageSource source) {
		return source.isDirect() && source.getEntity() instanceof final LivingEntity attacker
			? ElementalInfusionComponent.getInnateInfusion(attacker.getWeaponItem(), source)
			: Optional.empty();
	}

	public static Optional<ElementalDamageSource> getInnateInfusion(ItemStack stack, DamageSource source) {
		return source.getEntity() instanceof final LivingEntity attacker
			? Element.getElementsWithTags()
				.filter(element -> stack.is(element.getItemTag()))
				.findFirst()
				.map(element -> new ElementalDamageSource(
					source,
					ElementalApplication.builder()
						.element(element)
						.gaugeUnits(1.0),
					InternalCooldownContext.ofDefault(attacker, ElementalInfusionComponent.INTERNAL_COOLDOWN_TAG)
				))
			: Optional.empty();
	}

	public static Optional<ElementalDamageSource> getPossibleInfusion(ItemStack stack, DamageSource source) {
		return Optional.ofNullable(stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT))
			.flatMap(Functions.with(ElementalInfusionComponent::apply, stack, source))
			.or(Functions.supplier(ElementalInfusionComponent::getInnateInfusion, stack, source));
	}

	public static Optional<Element> getPossibleElement(ItemStack stack) {
		return Optional.ofNullable(stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT))
			.map(ElementalInfusionComponent::getElement)
			.or(() -> Element.getElementsWithTags()
				.filter(element -> stack.is(element.getItemTag()))
				.findFirst()
			);
	}

	public static boolean applyInfusion(ItemStack stack, ElementalApplication.Builder elementalInfusion, InternalCooldownContext.Builder internalCooldown) {
		if (
			stack.has(SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT)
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
			&& stack.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT).elementalInfusion(stack).getElement() == element;
	}

	public static ElementalInfusionComponent ofNone() {
		return new ElementalInfusionComponent(null, null);
	}

	public ElementalApplication.Builder elementalInfusion(DataComponentGetter access) {
		if (access.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT) != this)
			throw new IllegalArgumentException("Provided item stack does not have this component!");

		return ElementModifyingComponent.getComponents(access)
			.reduce(
				this.elementalInfusion().copy(),
				(application, component) -> component.modifyApplication(application).copy(),
				ElementalApplication.Builder::fill
			);
	}

	public boolean hasElementalInfusion() {
		return this.elementalInfusion != null;
	}

	@Deprecated
	public @Nullable ElementalApplication getElementalInfusion(LivingEntity target) {
		return this.hasElementalInfusion()
			? this.elementalInfusion.build(target)
			: null;
	}

	public Element getElement() {
		return this.elementalInfusion.getElement();
	}

	public Element getElement(DataComponentGetter components) {
		return this.elementalInfusion(components).getElement();
	}

	public double getGaugeUnits() {
		return this.elementalInfusion.getGaugeUnits();
	}

	public double getGaugeUnits(DataComponentGetter components) {
		return this.elementalInfusion(components).getGaugeUnits();
	}

	public Optional<ElementalDamageSource> apply(DamageSource source) {
		if (!(source.getEntity() instanceof final LivingEntity attacker) || !this.hasElementalInfusion())
			return Optional.empty();

		return Optional.of(
			new ElementalDamageSource(
				source,
				this.elementalInfusion(),
				this.internalCooldown().build(attacker)
			)
		);
	}

	public Optional<ElementalDamageSource> apply(DataComponentGetter components, DamageSource source) {
		if (!(source.getEntity() instanceof final LivingEntity attacker) || !this.hasElementalInfusion())
			return Optional.empty();

		return Optional.of(
			new ElementalDamageSource(
				source,
				this.elementalInfusion(components),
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
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> textConsumer, TooltipFlag type, DataComponentGetter components) {
		textConsumer.accept(
			Component.empty()
				.append(Component.translatable("item.seven-elements.components.elemental_infusion.infusion").withStyle(ChatFormatting.WHITE))
				.append(ElementalApplication.Builder.getText(this.elementalInfusion(components)))
		);

		final @Nullable Builder icdContext = this.internalCooldown();
		final @Nullable InternalCooldownTag tag = ClassInstanceUtil.mapOrNull(icdContext, Builder::getTag);

		final Component tagText = tag != null
			? tag.getText(ChatFormatting.DARK_GRAY)
			: Component.literal("none").withStyle(ChatFormatting.RED);

		textConsumer.accept(
			Component.empty()
				.append(Component.translatable("item.seven-elements.components.elemental_infusion.tag").withStyle(ChatFormatting.WHITE))
				.append(tagText)
		);

		final InternalCooldownType icdType = JavaScriptUtil.nullishCoalesing(
			ClassInstanceUtil.mapOrNull(icdContext, Builder::getType),
			InternalCooldownType.DEFAULT
		);

		textConsumer.accept(
			Component.empty()
				.append(Component.translatable("item.seven-elements.components.elemental_infusion.type").withStyle(ChatFormatting.WHITE))
				.append(icdType.getText(true).withStyle(ChatFormatting.DARK_GRAY))
		);
	}

	public record InfusionContext(Element element, double gaugeUnits) {}

	static {
		ElementComponent.INFUSION_METHOD.addPhaseOrdering(ElementalInfusionComponent.BY_INFUSION_COMPONENT_PHASE, ElementalInfusionComponent.BY_INNATE_INFUSION_PHASE);
		ElementComponent.INFUSION_METHOD.addPhaseOrdering(ElementalInfusionComponent.BY_INNATE_INFUSION_PHASE, ElementComponent.InfusionMethods.BY_DAMAGE_TYPE_PHASE);
	}
}
