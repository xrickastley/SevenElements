package io.github.xrickastley.sevenelements.element;

import com.google.common.base.Predicates;
import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.EntityContext;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierCondition;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.component.ElementComponentImpl;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.util.Color;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.TextHelper;
import io.github.xrickastley.sevenelements.util.codecs.EnumCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public enum Element {
	// Only here to serve as a damage alignment. Other than that, this serves no use, since Physical isn't really an Element.
	PHYSICAL(
		SevenElements.identifier("physical"),
		ElementSettings.create()
			.color(Colors.PHYSICAL)
			.damageModifier(ElementalDamageModifier.baseBuilder(SevenElementsAttributes.PHYSICAL_DMG_BONUS, SevenElementsAttributes.PHYSICAL_RES))
			.damageBonusAttribute(SevenElementsAttributes.PHYSICAL_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.PHYSICAL_RES)
			.canBeAura(false)
			.bypassesCooldown(true)
	),
	PYRO(
		SevenElements.identifier("pyro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/pyro.png"))
			.color(Colors.PYRO)
			.damageModifier(ElementalDamageModifier.baseBuilder(SevenElementsAttributes.PYRO_DMG_BONUS, SevenElementsAttributes.PYRO_RES))
			.damageBonusAttribute(SevenElementsAttributes.PYRO_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.PYRO_RES)
			.priority(PriorityFunction.BASE)
			.refreshMode(RefreshMode.GREATER)
			.decayInheritance(false)
			.particleRenderer(new ParticleRenderer(ParticleTypes.FLAME, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.025, 2))
	),
	HYDRO(
		SevenElements.identifier("hydro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/hydro.png"))
			.color(Colors.HYDRO)
			.damageModifier(ElementalDamageModifier.baseBuilder(SevenElementsAttributes.HYDRO_DMG_BONUS, SevenElementsAttributes.HYDRO_RES))
			.damageBonusAttribute(SevenElementsAttributes.HYDRO_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.HYDRO_RES)
			.priority(PriorityFunction.HYDRO)
			.particleRenderer(new ParticleRenderer(ParticleTypes.FALLING_WATER, new Vec3d(0, 0.75, 0), new Vec3d(0.25, 0.25, 0.25), 0.025, 2))
	),
	ANEMO(
		SevenElements.identifier("anemo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/anemo.png"))
			.color(Colors.ANEMO)
			.damageModifier(ElementalDamageModifier.baseBuilder(SevenElementsAttributes.ANEMO_DMG_BONUS, SevenElementsAttributes.ANEMO_RES))
			.damageBonusAttribute(SevenElementsAttributes.ANEMO_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.ANEMO_RES)
			.priority(PriorityFunction.BASE)
			.canBeAura(false)
	),
	ELECTRO(
		SevenElements.identifier("electro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/electro.png"))
			.color(Colors.ELECTRO)
			.damageModifier(
				ElementalDamageModifier.builder()
					.addProvided(ModifierType.BASE_REACTION_COEFFICIENT,
						ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
						ElementalReactions.LUNAR_CHARGED::getReactionCoefficient, EntityContext.ATTACKER
					)
					.addAttribute(ModifierType.DMG_BONUS,
						ModifierCondition.not(ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN)),
						SevenElementsAttributes.ELECTRO_DMG_BONUS, EntityContext.ATTACKER
					)
					.addProvided(ModifierType.REACTION_DMG_BONUS,
						ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
						ElementalReactions.LUNAR_CHARGED::getBonusReactionMultiplier, EntityContext.ATTACKER
					)
					.addAttribute(ModifierType.ELEVATION, SevenElementsAttributes.ELEVATION)
					.addAttribute(ModifierType.RES, SevenElementsAttributes.ELECTRO_RES, EntityContext.TARGET)
			)
			.damageBonusAttribute(SevenElementsAttributes.ELECTRO_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.ELECTRO_RES)
			.priority(PriorityFunction.BASE)
	),
	DENDRO(
		SevenElements.identifier("dendro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/dendro.png"))
			.color(Colors.DENDRO)
			.damageModifier(
				ElementalDamageModifier.builder()
					.addProvided(ModifierType.BASE_REACTION_COEFFICIENT,
						ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
						ElementalReactions.LUNAR_DENDRO_BLOOM::getReactionCoefficient, EntityContext.ATTACKER
					)
					.addAttribute(ModifierType.DMG_BONUS,
						ModifierCondition.not(ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN)),
						SevenElementsAttributes.DENDRO_DMG_BONUS, EntityContext.ATTACKER
					)
					.addProvided(ModifierType.REACTION_DMG_BONUS,
						ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
						ElementalReactions.LUNAR_DENDRO_BLOOM::getBonusReactionMultiplier, EntityContext.ATTACKER
					)
					.addAttribute(ModifierType.ELEVATION, SevenElementsAttributes.ELEVATION)
					.addAttribute(ModifierType.RES, SevenElementsAttributes.DENDRO_RES, EntityContext.TARGET)
			)
			.damageModifier(ElementalDamageModifier.baseBuilder(SevenElementsAttributes.PHYSICAL_DMG_BONUS, SevenElementsAttributes.PHYSICAL_RES))
			.damageBonusAttribute(SevenElementsAttributes.DENDRO_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.DENDRO_RES)
			.priority(PriorityFunction.BASE)
			.decayRate(DecayFunction.CONSUMED_BY_BURNING)
			.particleRenderer(new ParticleRenderer(SevenElementsParticleTypes.TINTED_LEAVES, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.01, 2, "{color: [0, 1, 0, 1]}"))
	),
	CRYO(
		SevenElements.identifier("cryo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/cryo.png"))
			.color(Colors.CRYO)
			.damageModifier(ElementalDamageModifier.baseBuilder(SevenElementsAttributes.CRYO_DMG_BONUS, SevenElementsAttributes.CRYO_RES))
			.damageBonusAttribute(SevenElementsAttributes.CRYO_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.CRYO_RES)
			.priority(PriorityFunction.BASE)
			.particleRenderer(new ParticleRenderer(ParticleTypes.SNOWFLAKE, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.01, 2))
	),
	GEO(
		SevenElements.identifier("geo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/geo.png"))
			.color(Colors.GEO)
			.damageModifier(
				ElementalDamageModifier.builder()
					.addProvided(ModifierType.BASE_REACTION_COEFFICIENT,
						ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
						ElementalReactions.LUNAR_CRYSTALLIZE::getReactionCoefficient, EntityContext.ATTACKER
					)
					.addAttribute(ModifierType.DMG_BONUS,
						ModifierCondition.not(ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN)),
						SevenElementsAttributes.GEO_DMG_BONUS, EntityContext.ATTACKER
					)
					.addProvided(ModifierType.REACTION_DMG_BONUS,
						ModifierCondition.requireAttribute(ElementalAttributes.MOONSIGN),
						ElementalReactions.LUNAR_CRYSTALLIZE::getBonusReactionMultiplier, EntityContext.ATTACKER
					)
					.addAttribute(ModifierType.ELEVATION, SevenElementsAttributes.ELEVATION)
					.addAttribute(ModifierType.RES, SevenElementsAttributes.GEO_RES, EntityContext.TARGET)
			)
			.damageBonusAttribute(SevenElementsAttributes.GEO_DMG_BONUS)
			.resistanceAttribute(SevenElementsAttributes.GEO_RES)
			.priority(PriorityFunction.BASE)
			.canBeAura(false)
	),
	FREEZE(
		SevenElements.identifier("freeze"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/cryo.png"))
			.color(Colors.FREEZE)
			.priority(PriorityFunction.FREEZE)
			.duration(DurationFunction.FREEZE)
			.bypassesCooldown(true)
			.decayInheritance(false)
			.link(new Link(Element.CRYO))
	),
	BURNING(
		SevenElements.identifier("burning"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/pyro.png"))
			.color(Colors.PYRO)
			.priority(PriorityFunction.SPECIAL_AURA)
			.decayRate(DecayFunction.NONE)
			.bypassesCooldown(true)
			.hasAuraTax(false)
			.link(new Link(Element.PYRO))
	),
	QUICKEN(
		SevenElements.identifier("quicken"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/dendro.png"))
			.color(Colors.QUICKEN)
			.priority(PriorityFunction.SPECIAL_AURA)
			.duration(DurationFunction.QUICKEN)
			.decayRate(DecayFunction.CONSUMED_BY_BURNING)
			.refreshMode(RefreshMode.GREATER)
			.bypassesCooldown(true)
			.link(new Link(Element.DENDRO))
	);

	public static final Codec<Element> CODEC = EnumCodec.byLenientConstant(Element.class);
	public static final PacketCodec<ByteBuf, Element> PACKET_CODEC = PacketCodecs.codec(Element.CODEC);

	private final Identifier id;
	private final ElementSettings settings;
	private final ElementalDamageModifier damageModifier;
	private final List<Link> linkedElements;

	@ApiStatus.Internal
	static Stream<Element> getLinkedElementsFor(ElementalApplication application, boolean isGaugeDecay) {
		return application.getElement().linkedElements
			.stream()
			.filter(link -> !isGaugeDecay || link.linkDecay.test(application))
			.map(link -> link.linkToElement);
	}

	private Element(Identifier id, ElementSettings settings) {
		this.id = id;
		this.settings = settings;
		this.damageModifier = settings.damageModifier.build();
		this.linkedElements = new ArrayList<>();

		if (settings.link == null) return;

		settings.link.linkToElement.linkedElements.add(
			new Link(this, settings.link.linkDecay)
		);
	}

	public Identifier getId() {
		return this.id;
	}

	public boolean hasTexture() {
		return settings.texture != null;
	}

	public Identifier getTexture() {
		return settings.texture;
	}

	public boolean hasColor() {
		return settings.color != null;
	}

	public Color getColor() {
		return settings.color;
	}

	public Style getTextStyle() {
		return Style.EMPTY
			.withFont(TextHelper.GENSHIN_FONT)
			.withColor(this.settings.color.asTextColor());
	}

	public ElementalDamageModifier getDamageModifier() {
		return this.damageModifier;
	}

	/**
	 * Gets the registry entry of the {@link EntityAttribute} that refers to the DMG Bonus% 
	 * attribute of this element.
	 * 
	 * This is guaranteed to be not null for elements that are used in DMG types, and is 
	 * nullable for elements that are mainly auras (e.g. Freeze, Quicken, Burning).
	 */
	public RegistryEntry<EntityAttribute> getDamageBonusAttribute() {
		return this.settings.damageBonusAttribute;
	}

	/**
	 * Gets the registry entry of the {@link EntityAttribute} that refers to the RES% attribute of
	 * this element.
	 * 
	 * This is guaranteed to be not null for elements that are used in DMG types, and is 
	 * nullable for elements that are mainly auras (e.g. Freeze, Quicken, Burning).
	 */
	public RegistryEntry<EntityAttribute> getResistanceAttribute() {
		return this.settings.resistanceAttribute;
	}

	public PriorityFunction getPriorityFunction() {
		return this.settings.priority;
	}

	public DurationFunction getDurationFunction() {
		return settings.duration;
	}

	public @Nullable DecayFunction getDecayFunction() {
		return settings.decayRate;
	}

	public RefreshMode getRefreshMode() {
		return settings.refreshMode;
	}

	public boolean canBeAura() {
		return settings.canBeAura;
	}

	public boolean hasDecayInheritance() {
		return settings.decayInheritance;
	}

	public boolean bypassesInternalCooldown() {
		return this.settings.bypassesCooldown;
	}

	public boolean hasAuraTax() {
		return settings.hasAuraTax;
	}

	public Text getText() {
		final String string = this.toString();
		final String fallback = string.substring(0, 1).toUpperCase() + string.substring(1).toLowerCase();

		return Text.translatableWithFallback("seven-elements.element." + string.toLowerCase(), fallback);
	}

	public Text getText(boolean withColor) {
		return withColor
			? ((MutableText) this.getText())
				.withColor(JavaScriptUtil.nullishCoalesing(this.getColor(), Colors.WHITE).asARGB())
			: this.getText();
	}

	public String getString() {
		return this.getText().getString();
	}

	public void renderEffects(LivingEntity entity) {
		if (this.settings.particleRenderer == null) return;

		this.settings.particleRenderer.render(entity);
	}

	/**
	 * A class used in creating data for Elements, instead of multiple overloaded constructors.
	 */
	private static class ElementSettings {
		private Identifier texture;
		private Color color;
		private ElementalDamageModifier.Builder damageModifier = ElementalDamageModifier.builder();
		private RegistryEntry<EntityAttribute> damageBonusAttribute;
		private RegistryEntry<EntityAttribute> resistanceAttribute;
		private PriorityFunction priority = PriorityFunction.NONE;
		private DurationFunction duration = DurationFunction.BASE;
		private @Nullable DecayFunction decayRate = null;
		private RefreshMode refreshMode = RefreshMode.STANDARD;
		private boolean canBeAura = true;
		private boolean decayInheritance = true;
		private boolean bypassesCooldown = false;
		private boolean hasAuraTax = true;
		private @Nullable Link link = null;
		private @Nullable ParticleRenderer particleRenderer = null;

		private ElementSettings() {}

		/**
		 * Creates a new, empty instance of {@code ElementSettings}.
		 */
		public static ElementSettings create() {
			return new ElementSettings();
		}

		/**
		 * Sets the texture of this element.
		 * 
		 * @param texture The texture of this element.
		 */
		public ElementSettings texture(Identifier texture) {
			this.texture = texture;

			return this;
		}

		/**
		 * Sets the color of this element.
		 * 
		 * <p>This is normally applied to the damage text attributed with this element.
		 * 
		 * @param color The color of this element.
		 */
		public ElementSettings color(Color color) {
			this.color = color;

			return this;
		}

		/**
		 * Sets the damage modifiers of this element.
		 *
		 * @param damageModifier The builder containing the damage modifiers of this element.
		 */
		public ElementSettings damageModifier(@NotNull ElementalDamageModifier.Builder damageModifier) {
			this.damageModifier = damageModifier;

			return this;
		}

		/**
		 * Sets the damage bonus attribute of this element.
		 *
		 * @param attribute The registry entry of the entity attribute that refers to the DMG 
		 * Bonus% attribute of this element.
		 */
		public ElementSettings damageBonusAttribute(@NotNull RegistryEntry<EntityAttribute> attribute) {
			this.damageBonusAttribute = attribute;

			return this;
		}

		/**
		 * Sets the resistance attribute modifiers of this element.
		 *
		 * @param attribute The registry entry of the entity attribute that refers to the RES%
		 * attribute of this element.
		 */
		public ElementSettings resistanceAttribute(@NotNull RegistryEntry<EntityAttribute> attribute) {
			this.resistanceAttribute = attribute;

			return this;
		}

		/**
		 * Sets the priority function of this element.
		 *
		 * <p>An element's <b>priority</b> dictates when it can be reacted with or when it is 
		 * rendered on top of the entity. Element priority uses reverse ordering, also known as 
		 * descending order or "greatest to least".
		 *
		 * <p>For more information, you may refer to the methods that use Element priority.
		 *
		 * @param priorityFunction The priority of this element.
		 * 
		 * @see ElementComponent#getPrioritizedElements() ElementComponent#getPrioritizedElements
		 * @see ElementComponentImpl#triggerReactions(ElementalApplication, net.minecraft.entity.LivingEntity) ElementComponentImpl#triggerReactions
		 * @see ElementComponentImpl#attemptReapply(ElementalApplication) ElementComponentImpl#attemptReapply
		 */
		public ElementSettings priority(@NotNull PriorityFunction priorityFunction) {
			this.priority = priorityFunction;

			return this;
		}

		/**
		 * Sets the function controlling the duration of this element.
		 *
		 * <p>This function must output a number {@code x} such that {@code x} is the duration of this
		 * element in seconds, to be used in calculating the per-tick gauge decay.
		 *
		 * @param durationFunction The duration function of this element.
		 */
		public ElementSettings duration(@NotNull DurationFunction durationFunction) {
			this.duration = durationFunction;

			return this;
		}

		/**
		 * Sets the function controlling the decay rate of this element.
		 *
		 * <p>This function must output a number {@code x} such that {@code x} is the amount of Gauge
		 * Units deducted per tick.
		 *
		 * @param decayFunction The decay function of this element.
		 */
		public ElementSettings decayRate(@NotNull DecayFunction decayFunction) {
			this.decayRate = decayFunction;

			return this;
		}

		/**
		 * Sets the mode controlling how this element is refreshed.
		 *
		 * @param refreshMode The refresh mode of this element.
		 */
		public ElementSettings refreshMode(@NotNull RefreshMode refreshMode) {
			this.refreshMode = refreshMode;

			return this;
		}

		/**
		 * Sets if this element can be an Aura Element.
		 * 
		 * @param aura If this element can be an Aura Element.
		 */
		public ElementSettings canBeAura(boolean aura) {
			this.canBeAura = aura;

			return this;
		}

		/**
		 * Sets if this element has <a href="https://genshin-impact.fandom.com/wiki/Elemental_Gauge_Theory#Decay_Rate_Inheritance">decay rate inheritance</a>.
		 * 
		 * @param decayInheritance If this element has decay rate inheritance.
		 */
		public ElementSettings decayInheritance(boolean decayInheritance) {
			this.decayInheritance = decayInheritance;

			return this;
		}

		/**
		 * Sets if this Elemental Application tied to this element is tied to can bypass <a href="https://genshin-impact.fandom.com/wiki/Internal_Cooldown">Internal Cooldown</a>.
		 * 
		 * @param bypassesCooldown If this Elemental Application tied to this element can bypass Internal Cooldown.
		 */
		public ElementSettings bypassesCooldown(boolean bypassesCooldown) {
			this.bypassesCooldown = bypassesCooldown;

			return this;
		}

		/**
		 * Sets if this element, when applied as an Aura Element, would have its Gauge Units
		 * deducted by the <a href="https://genshin-impact.fandom.com/wiki/Elemental_Gauge_Theory#Aura_Tax">Aura Tax</a>.
		 * 
		 * @param auraTax If this element's Gauge Units should be deducted by the Aura Tax.
		 */
		public ElementSettings hasAuraTax(boolean auraTax) {
			this.hasAuraTax = auraTax;

			return this;
		}

		/**
		 * Links this element using the provided {@code elementLink}.
		 *
		 * <p>Upon linking, if this element provided has its elemental gauge reduced and it does not
		 * originate from the gauge decay, the reduction will be <i>synced</i> to this elemental 
		 * gauge units of this element, if it exists.
		 *
		 * <p>Do note that linking isn't a <i>recursive</i> operation, i.e. Element A linked to 
		 * Element B and Element B linked to Element C will not sync the gauge reduction on Element
		 * A, B and C, only Element A and B.
		 *
		 * <p>In addition, this elemental gauge reduction caused by gauge decay may be optionally
		 * linked. Using the second overload of {@link Link} will automatically link it.
		 *
		 * @param elementLink The {@link Link} to use in linking this element.
		 */
		public ElementSettings link(Link elementLink) {
			this.link = elementLink;

			return this;
		}

		/**
		 * Sets the particle renderer for this Element.
		 *
		 * <p>This renders particles on the entity per tick while this element is applied.
		 *
		 * @param particleRenderer The particle renderer to use.
		 */
		public ElementSettings particleRenderer(ParticleRenderer particleRenderer) {
			this.particleRenderer = particleRenderer;

			return this;
		}
	}

	public static final class PriorityFunction {
		public static final PriorityFunction NONE = PriorityFunction.constant(0);
		public static final PriorityFunction BASE = PriorityFunction.constant(1);
		public static final PriorityFunction HYDRO = PriorityFunction.mapped(application -> {
			return application != null && Optional.ofNullable(ElementComponent.KEY.get(application.getOwner()).getElementalApplication(Element.FREEZE)).map(ElementalApplication::getAppliedAt).orElse(-1L) >= application.getAppliedAt()
				? PriorityFunction.FREEZE
				: PriorityFunction.BASE;
		});
		public static final PriorityFunction FREEZE = PriorityFunction.constant(2);
		public static final PriorityFunction SPECIAL_AURA = PriorityFunction.renderOnly(PriorityFunction.BASE, 2);

		private final Function<@Nullable ElementalApplication, Integer> priorityFn;
		private final Function<@Nullable ElementalApplication, Integer> renderPriorityFn;
		
		private PriorityFunction(Function<@Nullable ElementalApplication, Integer> priorityFn) {
			this(priorityFn, priorityFn);
		}

		private PriorityFunction(Function<@Nullable ElementalApplication, Integer> priorityFn, Function<@Nullable ElementalApplication, Integer> renderPriorityFn) {
			this.priorityFn = priorityFn;
			this.renderPriorityFn = renderPriorityFn;
		}

		private static PriorityFunction constant(final int value) {
			return new PriorityFunction(a -> value);
		}

		private static PriorityFunction mapped(final Function<@Nullable ElementalApplication, PriorityFunction> mapper) {
			return new PriorityFunction(a -> mapper.apply(a).getPriority(a), a -> mapper.apply(a).getRenderPriority(a));
		}

		private static PriorityFunction renderOnly(final PriorityFunction base, final int value) {
			return PriorityFunction.renderOnly(base, a -> value);
		}

		private static PriorityFunction renderOnly(final PriorityFunction base, Function<@Nullable ElementalApplication, Integer> renderPriorityFn) {
			return new PriorityFunction(base.priorityFn, renderPriorityFn);
		}

		/**
		 * Creates a comparator for {@code Element} instances, comparing them in <b>reverse
		 * order</b>, the natural ordering for element priority.
		 * 
		 * @param component The element component to use in creating the comparator.
		 */
		public static Comparator<ElementalApplication> createComparator() {
			return Comparator.comparingInt(ElementalApplication::getElementPriority).reversed();
		}

		/**
		 * Creates a comparator for {@code Element} instances, comparing them in <b>reverse
		 * order</b>, the natural ordering for element priority.
		 * 
		 * @param component The element component to use in creating the comparator.
		 */
		public static Comparator<Element> createComparator(final ElementComponent component) {
			return (a, b) -> b.getPriorityFunction().getPriority(component.getElementalApplication(b)) - a.getPriorityFunction().getPriority(component.getElementalApplication(a));
		}

		public final int getPriority(ElementalApplication application) {
			return priorityFn.apply(application);
		}

		public final int getRenderPriority(ElementalApplication application) {
			return renderPriorityFn.apply(application);
		}
	}

	@FunctionalInterface
	public static interface DurationFunction {
		public static final DurationFunction BASE = application -> 2.5 * application.getGaugeUnits() + 7;
		public static final DurationFunction QUICKEN = application -> 5 * application.getGaugeUnits() + 6;
		public static final DurationFunction FREEZE = application -> {
			final ElementComponent component = ElementComponent.KEY.get(application.getOwner());
			final double decayTimeModifier = component.getFreezeDecayTimeModifier();

			return decayTimeModifier <= 0
				// = 2√(5 * freezeAuraGauge) + 4) - 4
				? 2.0 * Math.sqrt((5 * application.getGaugeUnits()) + 4) - 4
				: Math.sqrt(20 * application.getGaugeUnits() + Math.pow(decayTimeModifier + 4, 2)) - decayTimeModifier - 4;
		};

		public double getTotalDuration(ElementalApplication application);

		/**
		 * {@return the decay rate of the provided {@code application}, in seconds/GU}
		 * 
		 * @param application This elemental application to get the decay rate of.
		 */
		default double getDecayRate(ElementalApplication application) {
			return this.getTotalDuration(application) / application.getInitialGauge();
		}
	}

	@FunctionalInterface
	public static interface DecayFunction {
		public static final DecayFunction NONE = a -> 0;
		public static final DecayFunction CONSUMED_BY_BURNING = application -> {
			final ElementComponent component = ElementComponent.KEY.get(application.getOwner());

			return component.hasElementalApplication(Element.BURNING)
				// max(0.4, Natural Decay Rate_Dendro Aura × 2)
				// 0.4 is in GU/s, convert to GU/tick
				? Math.max(0.02, application.getDefaultDecayRate() * 2)
				: application.getDefaultDecayRate();
		};

		public double getCustomDecayRate(ElementalApplication application);
	}

	public static enum RefreshMode {
		STANDARD {
			@Override
			public double refreshGaugeUnits(double current, double reapplied) {
				return Math.max(current, reapplied);
			}

			@Override
			public double refreshCurrentGauge(ElementalApplication current, ElementalApplication reapplied) {
				return current.getInitialGauge();
			}
		},
		GREATER {
			@Override
			public double refreshGaugeUnits(double current, double reapplied) {
				return Math.max(current, reapplied);
			}

			@Override
			public double refreshCurrentGauge(ElementalApplication current, ElementalApplication reapplied) {
				return current.getGaugeUnits() > reapplied.getGaugeUnits()
					? current.getCurrentGauge()
					: current.getInitialGauge();
			}
		},
		OVERRIDE {
			@Override
			public double refreshGaugeUnits(double current, double reapplied) {
				return reapplied;
			}

			@Override
			public double refreshCurrentGauge(ElementalApplication current, ElementalApplication reapplied) {
				return reapplied.getCurrentGauge();
			}
		};

		public abstract double refreshGaugeUnits(double current, double reapplied);

		public abstract double refreshCurrentGauge(ElementalApplication current, ElementalApplication reapplied);
	}

	private static record Link(Element linkToElement, Predicate<ElementalApplication> linkDecay) {
		Link(Element linkToElement) {
			this(linkToElement, Predicates.alwaysFalse());
		}
	}

	private static record ParticleRenderer(ParticleType<? extends ParticleEffect> particle, Vec3d relativePos, Vec3d delta, double speed, int count, NbtCompound compound) {
		private static final Random random = Random.create();

		ParticleRenderer(ParticleType<? extends ParticleEffect> particle, Vec3d relativePos, Vec3d delta, double speed, int count, String nbt) {
			this(particle, relativePos, delta, speed, count, parseCompound(nbt));
		}

		ParticleRenderer(ParticleType<? extends ParticleEffect> particle, Vec3d relativePos, Vec3d delta, double speed, int count) {
			this(particle, relativePos, delta, speed, count, new NbtCompound());
		}

		private static NbtCompound parseCompound(String nbt) {
			try {
				return StringNbtReader.parse(nbt);
			} catch (Exception e) {
				RuntimeException e2 = new NbtException("An invalid NBT string was provided!");
				e2.addSuppressed(e);

				throw e2;
			}
		}

		private ParticleEffect getParticle(World world) {
			return particle
				.getCodec()
				.codec()
				.parse(world.getRegistryManager().getOps(NbtOps.INSTANCE), compound)
				.getOrThrow();
		}

		private void render(LivingEntity entity) {
			// ServerWorld has no impl. for addParticle.
			if (!entity.getWorld().isClient) return;

			final Box box = entity.getBoundingBox();
			final Vec3d pos = entity.getPos().add(relativePos.multiply(box.getLengthX(), box.getLengthY(), box.getLengthZ()));

			if (count == 0)
				this.addSingleParticle(entity, pos);
			else
				this.addMultipleParticles(entity, pos);
		}

		private void addSingleParticle(LivingEntity entity, Vec3d pos) {
			final World world = entity.getWorld();

			double velX = speed * delta.x;
			double velY = speed * delta.y;
			double velZ = speed * delta.z;

			world.addParticle(this.getParticle(world), false, pos.x, pos.y, pos.z, velX, velY, velZ);
		}

		private void addMultipleParticles(LivingEntity entity, Vec3d pos) {
			final World world = entity.getWorld();

			for (int i = 0; i < count; ++i) {
				double randX = random.nextGaussian() * delta.x;
				double randY = random.nextGaussian() * delta.y;
				double randZ = random.nextGaussian() * delta.z;
				double velX = random.nextGaussian() * speed;
				double velY = random.nextGaussian() * speed;
				double velZ = random.nextGaussian() * speed;

				world.addParticle(this.getParticle(world), false, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
			}
		}
	}
}
