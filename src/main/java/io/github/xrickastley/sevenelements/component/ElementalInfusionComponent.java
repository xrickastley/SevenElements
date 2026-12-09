package io.github.xrickastley.sevenelements.component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.component.interfaces.ElementModifyingComponent;
import io.github.xrickastley.sevenelements.component.interfaces.StackContextedTooltipProvider;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext.Builder;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.InternalCooldownTag;
import io.github.xrickastley.sevenelements.element.InternalCooldownType;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.item.ItemComponent;

public final class ElementalInfusionComponent
	extends ItemComponent
	implements StackContextedTooltipProvider
{
	private static final Logger LOGGER = SevenElements.sublogger();
	private static final List<Element> ELEMENTS = List.of(Element.PYRO, Element.HYDRO, Element.ANEMO, Element.ELECTRO, Element.DENDRO, Element.CRYO, Element.GEO);
	private static final List<Double> GAUGE_UNITS = List.of(1.0, 1.5, 2.0);
	private static final InternalCooldownTag INTERNAL_COOLDOWN_TAG = InternalCooldownTag.of("seven-elements:elemental_infusion");

	public static final ComponentKey<ElementalInfusionComponent> KEY = ComponentRegistry.getOrCreate(SevenElements.identifier("elemental_infusion"), ElementalInfusionComponent.class);

	public ElementalInfusionComponent(ItemStack stack) {
		super(stack);
	}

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

	@ApiStatus.Internal
	public static InfusionContext generateAndApplyInfusion(ItemStack stack, World world) {
		final Element element = Optional.ofNullable(ElementalAttunementComponent.get(stack))
			.map(ElementalAttunementComponent::element)
			.orElse(ELEMENTS.get(world.getRandom().nextInt(ELEMENTS.size())));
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
		if (source.isIndirect() || !(source.getAttacker() instanceof final LivingEntity attacker))
			return Optional.empty();

		final ItemStack weapon = attacker.sevenelements$getWeaponStack();
		final @Nullable ElementalInfusionComponent component = ElementalInfusionComponent.get(weapon);

		return component == null
			? Optional.empty()
			: component.apply(weapon, source);
	}

	public static Optional<ElementalDamageSource> applyInnateInfusion(DamageSource source) {
		return !source.isIndirect() && source.getAttacker() instanceof final LivingEntity attacker
			? ElementalInfusionComponent.getInnateInfusion(attacker.sevenelements$getWeaponStack(), source)
			: Optional.empty();
	}

	public static Optional<ElementalDamageSource> getInnateInfusion(ItemStack stack, DamageSource source) {
		return source.getAttacker() instanceof final LivingEntity attacker
			? Element.getElementsWithTags()
				.filter(element -> stack.isIn(element.getItemTag()))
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
		return Optional.ofNullable(ElementalInfusionComponent.get(stack))
			.flatMap(Functions.with(ElementalInfusionComponent::apply, stack, source))
			.or(Functions.supplier(ElementalInfusionComponent::getInnateInfusion, stack, source));
	}

	public static Optional<Element> getPossibleElement(ItemStack stack) {
		return Optional.ofNullable(ElementalInfusionComponent.get(stack))
			.map(ElementalInfusionComponent::getElement)
			.or(() -> Element.getElementsWithTags()
				.filter(element -> stack.isIn(element.getItemTag()))
				.findFirst()
			);
	}

	public static boolean applyInfusion(ItemStack stack, ElementalApplication.Builder elementalInfusion, InternalCooldownContext.Builder internalCooldown) {
		if (
			ElementalAttunementComponent.hasAttunement(stack)
			&& ElementalAttunementComponent.get(stack).element() != elementalInfusion.getElement()
		) return false;

		final ElementalInfusionComponent component = ElementalInfusionComponent.get(stack);

		component.setElementalInfusion(elementalInfusion);
		component.setInternalCooldown(internalCooldown);

		return true;
	}

	public static boolean removeInfusion(ItemStack stack) {
		if (!ElementalInfusionComponent.hasInfusion(stack)) return false;

		final ElementalInfusionComponent component = ElementalInfusionComponent.get(stack);

		if (component == null) return false;

		component.remove("elemental_infusion");
		component.remove("internal_cooldown");

		return true;
	}

	public static boolean hasInfusion(ItemStack stack) {
		return Optional
			.ofNullable(ElementalInfusionComponent.get(stack))
			.map(ElementalInfusionComponent::hasElementalInfusion)
			.orElse(false);
	}

	public static boolean hasInfusion(ItemStack stack, Element element) {
		return Optional
			.ofNullable(ElementalInfusionComponent.get(stack))
			.<Boolean>map(c -> c.getElement(stack) == element)
			.orElse(false);
	}

	public static @Nullable ElementalInfusionComponent get(ItemStack stack) {
		return ElementalInfusionComponent.KEY.maybeGet(stack).orElse(null);
	}

	public @Nullable ElementalApplication.Builder elementalInfusion() {
		return this.hasElementalInfusion()
			? ElementalApplication.Builder.CODEC
				.parse(NbtOps.INSTANCE, this.getCompound("elemental_infusion"))
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
			: null;
	}

	public @Nullable ElementalApplication.Builder elementalInfusion(ItemStack stack) {
		if (ElementalInfusionComponent.get(stack) != this)
			throw new IllegalArgumentException("Provided item stack does not have this component!");

		return this.hasElementalInfusion()
			? ElementModifyingComponent.getComponents(stack)
				.reduce(
					this.elementalInfusion().copy(),
					(application, component) -> component.modifyApplication(application).copy(),
					ElementalApplication.Builder::fill
				)
			: null;
	}

	public @Nullable InternalCooldownContext.Builder internalCooldown() {
		return this.hasTag("internal_cooldown", NbtElement.COMPOUND_TYPE)
			? InternalCooldownContext.Builder.CODEC
				.parse(NbtOps.INSTANCE, this.getCompound("internal_cooldown"))
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
			: null;
	}

	public boolean hasElementalInfusion() {
		return this.hasTag("elemental_infusion", NbtElement.COMPOUND_TYPE);
	}

	@Deprecated
	public @Nullable ElementalApplication getElementalInfusion(LivingEntity target) {
		return this.hasElementalInfusion()
			? this.elementalInfusion().build(target)
			: null;
	}

	public void setElementalInfusion(ElementalApplication.Builder builder) {
		this.putCompound(
			"elemental_infusion",
			(NbtCompound) ElementalApplication.Builder.CODEC
				.encodeStart(NbtOps.INSTANCE, builder)
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
		);
	}

	public void setInternalCooldown(InternalCooldownContext.Builder builder) {
		this.putCompound(
			"internal_cooldown",
			(NbtCompound) InternalCooldownContext.Builder.CODEC
				.encodeStart(NbtOps.INSTANCE, builder)
				.resultOrPartial(LOGGER::error)
				.orElseThrow()
		);
	}

	public @Nullable Element getElement() {
		return this.hasElementalInfusion()
			? this.elementalInfusion().getElement()
			: null;
	}

	public @Nullable Element getElement(ItemStack stack) {
		return this.hasElementalInfusion()
			? this.elementalInfusion(stack).getElement()
			: null;
	}

	public @Nullable double getGaugeUnits() {
		return this.hasElementalInfusion()
			? this.elementalInfusion().getGaugeUnits()
			: 0;
	}

	public @Nullable double getGaugeUnits(ItemStack stack) {
		return this.hasElementalInfusion()
			? this.elementalInfusion(stack).getGaugeUnits()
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

	public Optional<ElementalDamageSource> apply(ItemStack stack, DamageSource source) {
		if (!(source.getAttacker() instanceof final LivingEntity attacker) || !this.hasElementalInfusion())
			return Optional.empty();

		return Optional.of(
			new ElementalDamageSource(
				source,
				this.elementalInfusion(stack),
				this.internalCooldown().build(attacker)
			)
		);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;

		if (!(obj instanceof final ElementalInfusionComponent component)) return false;

		return Objects.equals(this.elementalInfusion(), component.elementalInfusion())
			&& Objects.equals(this.internalCooldown(), component.internalCooldown());
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.elementalInfusion(), this.internalCooldown());
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable PlayerEntity player, TooltipContext context, Consumer<Text> textConsumer) {
		if (!this.hasElementalInfusion()) return;

		textConsumer.accept(
			Text.empty()
				.append(Text.translatable("item.seven-elements.components.elemental_infusion.infusion").formatted(Formatting.WHITE))
				.append(ElementalApplication.Builder.getText(this.elementalInfusion(stack)))
		);

		final @Nullable Builder icdContext = this.internalCooldown();
		final @Nullable InternalCooldownTag tag = ClassInstanceUtil.mapOrNull(icdContext, Builder::getTag);

		final Text tagText = tag != null
			? tag.getText(Formatting.DARK_GRAY)
			: Text.literal("none").formatted(Formatting.RED);

		textConsumer.accept(
			Text.empty()
				.append(Text.translatable("item.seven-elements.components.elemental_infusion.tag").formatted(Formatting.WHITE))
				.append(tagText)
		);

		final InternalCooldownType icdType = JavaScriptUtil.nullishCoalesing(
			ClassInstanceUtil.mapOrNull(icdContext, Builder::getType),
			InternalCooldownType.DEFAULT
		);

		textConsumer.accept(
			Text.empty()
				.append(Text.translatable("item.seven-elements.components.elemental_infusion.type").formatted(Formatting.WHITE))
				.append(icdType.getText(true).formatted(Formatting.DARK_GRAY))
		);
	}

	public record InfusionContext(Element element, double gaugeUnits) {}

	static {
		ElementComponent.INFUSION_METHOD.addPhaseOrdering(ElementalInfusionComponent.BY_INFUSION_COMPONENT_PHASE, ElementalInfusionComponent.BY_INNATE_INFUSION_PHASE);
		ElementComponent.INFUSION_METHOD.addPhaseOrdering(ElementalInfusionComponent.BY_INNATE_INFUSION_PHASE, ElementComponent.InfusionMethods.BY_DAMAGE_TYPE_PHASE);
	}
}
