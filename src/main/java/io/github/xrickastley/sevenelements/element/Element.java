package io.github.xrickastley.sevenelements.element;

import com.google.common.base.Predicates;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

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
import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.component.ElementComponentImpl;
import io.github.xrickastley.sevenelements.element.reaction.AbstractBurningElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.Color;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public enum Element {
	// Only here for Attribute Identification. Other than that, this serves no use, since Physical isn't really an Element.
	PHYSICAL(
		SevenElements.identifier("physical"),
		ElementSettings.create()
			.damageColor(Color.fromRGBAHex("#ffffff"))
			.canBeAura(false)
	),
	PYRO(
		SevenElements.identifier("pyro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/pyro.png"))
			.damageColor(Colors.PYRO)
			.priority(PriorityFunction.BASE)
			.decayInheritance(false)
			.particleRenderer(new ParticleRenderer(ParticleTypes.FLAME, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.025, 2))
	),
	HYDRO(
		SevenElements.identifier("hydro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/hydro.png"))
			.damageColor(Colors.HYDRO)
			.priority(PriorityFunction.HYDRO)
			.tick(TickFunction.ELECTRO_CHARGED)
			.particleRenderer(new ParticleRenderer(ParticleTypes.FALLING_WATER, new Vec3d(0, 0.75, 0), new Vec3d(0.25, 0.25, 0.25), 0.025, 2))
	),
	ANEMO(
		SevenElements.identifier("anemo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/anemo.png"))
			.damageColor(Colors.ANEMO)
			.priority(PriorityFunction.BASE)
			.canBeAura(false)
	),
	ELECTRO(
		SevenElements.identifier("electro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/electro.png"))
			.damageColor(Colors.ELECTRO)
			.priority(PriorityFunction.BASE)
			.tick(TickFunction.ELECTRO_CHARGED)
	),
	DENDRO(
		SevenElements.identifier("dendro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/dendro.png"))
			.damageColor(Colors.DENDRO)
			.priority(PriorityFunction.BASE)
			.decayRate(DecayFunction.CONSUMED_BY_BURNING)
			.particleRenderer(new ParticleRenderer(SevenElementsParticleTypes.TINTED_LEAVES, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.01, 2, "{color: [0, 1, 0, 1]}"))
	),
	CRYO(
		SevenElements.identifier("cryo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/cryo.png"))
			.damageColor(Colors.CRYO)
			.priority(PriorityFunction.BASE)
			.particleRenderer(new ParticleRenderer(ParticleTypes.SNOWFLAKE, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.01, 2))
	),
	GEO(
		SevenElements.identifier("geo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/geo.png"))
			.damageColor(Colors.GEO)
			.priority(PriorityFunction.BASE)
			.canBeAura(false)
	),
	FREEZE(
		SevenElements.identifier("freeze"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/cryo.png"))
			.damageColor(Color.fromRGBAHex("#b4ffff"))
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
			.damageColor(Colors.PYRO)
			.priority(PriorityFunction.SPECIAL_AURA)
			.decayRate(DecayFunction.NONE)
			.bypassesCooldown(true)
			.hasAuraTax(false)
			.tick(TickFunction.BURNING)
			.link(new Link(Element.PYRO))
	),
	QUICKEN(
		SevenElements.identifier("quicken"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/dendro.png"))
			.damageColor(Color.fromRGBAHex("#01e858"))
			.priority(PriorityFunction.SPECIAL_AURA)
			.duration(DurationFunction.QUICKEN)
			.decayRate(DecayFunction.CONSUMED_BY_BURNING)
			.refreshMode(RefreshMode.GREATER)
			.bypassesCooldown(true)
			.link(new Link(Element.DENDRO))
	);

	public static final Codec<Element> CODEC = Codecs.NON_EMPTY_STRING.comapFlatMap(Element::validate, Element::toString);

	private final Identifier id;
	private final ElementSettings settings;
	private final List<Link> linkedElements;

	private static DataResult<Element> validate(String element) {
		try {
			return DataResult.success(Element.valueOf(element.toUpperCase()));
		} catch (IllegalArgumentException e) {
			return DataResult.error(() -> "Not a valid Element: " + element + " " + e.getMessage());
		}
	}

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

	public boolean hasDamageColor() {
		return settings.damageColor != null;
	}

	public Color getDamageColor() {
		return settings.damageColor;
	}

	public PriorityFunction getPriorityFunction() {
		return this.settings.priority;
	}

	public boolean canBeAura() {
		return settings.canBeAura;
	}

	public DurationFunction getDurationFunction() {
		return settings.duration;
	}

	public @Nullable DecayFunction getDecayFunction() {
		return settings.decayRate;
	}

	public TickFunction getTickFunction() {
		return this.settings.tickFunction;
	}

	public RefreshMode getRefreshMode() {
		return settings.refreshMode;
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
				.withColor(JavaScriptUtil.nullishCoalesing(this.getDamageColor(), Colors.PHYSICAL).asARGB())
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
		private Color damageColor;
		private PriorityFunction priority = PriorityFunction.NONE;
		private DurationFunction duration = DurationFunction.BASE;
		private @Nullable DecayFunction decayRate = null;
		private RefreshMode refreshMode = RefreshMode.STANDARD;
		private boolean canBeAura = true;
		private boolean decayInheritance = true;
		private boolean bypassesCooldown = false;
		private boolean hasAuraTax = true;
		private TickFunction tickFunction = TickFunction.NONE;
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
		 * Sets the texture of the element.
		 * 
		 * @param texture The texture of the element.
		 */
		public ElementSettings texture(Identifier texture) {
			this.texture = texture;

			return this;
		}

		/**
		 * Sets the damage color of the element.
		 * 
		 * @param damageColor The damage color of the element.
		 */
		public ElementSettings damageColor(Color damageColor) {
			this.damageColor = damageColor;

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
		 * @param durationFunction The duration function of the element.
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
		 * @param decayFunction The decay function of the element.
		 */
		public ElementSettings decayRate(@NotNull DecayFunction decayFunction) {
			this.decayRate = decayFunction;

			return this;
		}

		/**
		 * Sets the mode controlling how this element is refreshed.
		 *
		 * @param refreshMode The refresh mode of the element.
		 */
		public ElementSettings refreshMode(@NotNull RefreshMode refreshMode) {
			this.refreshMode = refreshMode;

			return this;
		}

		/**
		 * Sets if the element can be an Aura Element.
		 * 
		 * @param aura If the element can be an Aura Element.
		 */
		public ElementSettings canBeAura(boolean aura) {
			this.canBeAura = aura;

			return this;
		}

		/**
		 * Sets if the element has <a href="https://genshin-impact.fandom.com/wiki/Elemental_Gauge_Theory#Decay_Rate_Inheritance">decay rate inheritance</a>.
		 * 
		 * @param decayInheritance If the element has decay rate inheritance.
		 */
		public ElementSettings decayInheritance(boolean decayInheritance) {
			this.decayInheritance = decayInheritance;

			return this;
		}

		/**
		 * Sets if the Elemental Application tied to this element is tied to can bypass <a href="https://genshin-impact.fandom.com/wiki/Internal_Cooldown">Internal Cooldown</a>.
		 * 
		 * @param bypassesCooldown If the Elemental Application tied to this element can bypass Internal Cooldown.
		 */
		public ElementSettings bypassesCooldown(boolean bypassesCooldown) {
			this.bypassesCooldown = bypassesCooldown;

			return this;
		}

		/**
		 * Sets if the element, when applied as an Aura Element, would have its Gauge Units
		 * deducted by the <a href="https://genshin-impact.fandom.com/wiki/Elemental_Gauge_Theory#Aura_Tax">Aura Tax</a>.
		 * 
		 * @param auraTax If the element's Gauge Units should be deducted by the Aura Tax.
		 */
		public ElementSettings hasAuraTax(boolean auraTax) {
			this.hasAuraTax = auraTax;

			return this;
		}

		/**
		 * Sets the function that runs per tick when this element is applied.
		 *
		 * @param tickFunction The tick function of the element.
		 */
		public ElementSettings tick(@NotNull TickFunction tickFunction) {
			this.tickFunction = tickFunction;

			return this;
		}

		/**
		 * Links this element using the provided {@code elementLink}.
		 *
		 * <p>Upon linking, if the element provided has its elemental gauge reduced and it does not
		 * originate from the gauge decay, the reduction will be <i>synced</i> to the elemental 
		 * gauge units of this element, if it exists.
		 *
		 * <p>Do note that linking isn't a <i>recursive</i> operation, i.e. Element A linked to 
		 * Element B and Element B linked to Element C will not sync the gauge reduction on Element
		 * A, B and C, only Element A and B.
		 *
		 * <p>In addition, the elemental gauge reduction caused by gauge decay may be optionally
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
		 * <p>This renders particles on the entity per tick while the element is applied.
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
			return application != null && Optional.ofNullable(ElementComponent.KEY.get(application.getOwner()).getElementalApplication(Element.FREEZE)).map(ElementalApplication::getAppliedAt).orElse(-1L) <= application.getAppliedAt()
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
		 * @param application The elemental application to get the decay rate of.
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

	@FunctionalInterface
	public static interface TickFunction {
		public static final TickFunction NONE = application -> {};

		public static final TickFunction ELECTRO_CHARGED = application -> {
			final LivingEntity owner = application.getOwner();
			final ElementComponent component = ElementComponent.KEY.get(owner);

			if (owner.getWorld().isClient || owner.isDead() || !ElementalReactions.ELECTRO_CHARGED.isTriggerable(owner))
				return;

			ElementalReactions.ELECTRO_CHARGED.trigger(owner, component.getElectroChargedOrigin());

			ElementComponent.sync(owner);
		};

		public static final TickFunction BURNING = application -> {
			final LivingEntity owner = application.getOwner();
			final ElementComponent component = ElementComponent.KEY.get(owner);

			if (!component.hasElementalApplication(Element.DENDRO) && !component.hasElementalApplication(Element.QUICKEN))
				component.clearElementalApplication(Element.BURNING);

			if (owner.getWorld().isClient || !component.hasElementalApplication(Element.BURNING) || component.isBurningOnCD())
				return;

			for (final LivingEntity target : ElementalReaction.getEntitiesInAoE(owner, 1, t -> !ElementComponent.KEY.get(t).isBurningOnCD())) {
				final float damage = ElementalReactions.BURNING.getReactionStrength(component.getBurningOrigin(), owner.getWorld());
				final ElementalDamageSource source = new ElementalDamageSource(
					owner
						.getDamageSources()
						.create(SevenElementsDamageTypes.BURNING, owner, component.getBurningOrigin()),
					ElementalApplication.builder()
						.element(Element.PYRO)
						.gaugeUnits(1),
					target == owner
						? InternalCooldownContext.ofNone()
						: InternalCooldownContext.ofType(owner, "seven-elements:reactions/burning", AbstractBurningElementalReaction.BURNING_PYRO_ICD)
				).shouldApplyDMGBonus(false);

				target.damage(source, damage);
				target.setOnFire(true);
				target.setFireTicks(target.getFireTicks() + 5);

				ElementComponent.KEY.get(target).resetBurningCD();
			}
		};

		public void tick(ElementalApplication application);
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
				return current.getGaugeUnits() >= reapplied.getGaugeUnits()
					? current.getInitialGauge()
					: current.getCurrentGauge();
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

			if (count == 0) this.addSingleParticle(entity, pos);
			else this.addMultipleParticles(entity, pos);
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
