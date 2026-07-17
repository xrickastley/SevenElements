package io.github.xrickastley.sevenelements.element;

import com.google.common.base.Predicates;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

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
			.priority(2)
			.decayInheritance(false)
			.particleRenderer(new ParticleRenderer(ParticleTypes.FLAME, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.025, 2))
	),
	HYDRO(
		SevenElements.identifier("hydro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/hydro.png"))
			.damageColor(Colors.HYDRO)
			.priority(2)
			.tick(TickFunction.ELECTRO_CHARGED)
			.particleRenderer(new ParticleRenderer(ParticleTypes.FALLING_WATER, new Vec3d(0, 0.75, 0), new Vec3d(0.25, 0.25, 0.25), 0.025, 2))
	),
	ANEMO(
		SevenElements.identifier("anemo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/anemo.png"))
			.damageColor(Colors.ANEMO)
			.priority(2)
			.canBeAura(false)
	),
	ELECTRO(
		SevenElements.identifier("electro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/electro.png"))
			.damageColor(Colors.ELECTRO)
			.priority(2)
			.tick(TickFunction.ELECTRO_CHARGED)
	),
	DENDRO(
		SevenElements.identifier("dendro"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/dendro.png"))
			.damageColor(Colors.DENDRO)
			.priority(2)
			.decayRate(DecayFunction.CONSUMED_BY_BURNING)
			.particleRenderer(new ParticleRenderer(SevenElementsParticleTypes.TINTED_LEAVES, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.01, 2, "{color: [0, 1, 0, 1]}"))
	),
	CRYO(
		SevenElements.identifier("cryo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/cryo.png"))
			.damageColor(Colors.CRYO)
			.priority(2)
			.particleRenderer(new ParticleRenderer(ParticleTypes.SNOWFLAKE, new Vec3d(0, 0.75, 0), new Vec3d(0.125, 0.250, 0.125), 0.01, 2))
	),
	GEO(
		SevenElements.identifier("geo"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/geo.png"))
			.damageColor(Colors.GEO)
			.priority(2)
			.canBeAura(false)
	),
	FREEZE(
		SevenElements.identifier("freeze"),
		ElementSettings.create()
			.texture(SevenElements.identifier("textures/element/cryo.png"))
			.damageColor(Color.fromRGBAHex("#b4ffff"))
			.priority(2)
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
			.priority(1)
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
			.priority(2)
			.duration(DurationFunction.QUICKEN)
			.decayRate(DecayFunction.CONSUMED_BY_BURNING)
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

	public int getPriority() {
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

	void reduceLinkedElements(double reduction, ElementalApplication application, boolean isGaugeDecay) {
		final ElementComponent component = ElementComponent.KEY.get(application.getOwner());

		if (component == null) return;

		for (final Link link : application.getElement().linkedElements) {
			if (!component.hasElementalApplication(link.linkToElement)) continue;

			if (isGaugeDecay && !link.linkDecay.test(application)) continue;

			component.getElementalApplication(link.linkToElement).reduceGauge(reduction, false);
		}
	}

	/**
	 * A class used in creating data for Elements, instead of multiple overloaded constructors.
	 */
	private static class ElementSettings {
		private Identifier texture;
		private Color damageColor;
		private int priority;
		private DurationFunction duration = DurationFunction.BASE;
		private @Nullable DecayFunction decayRate = null;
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
		 * Controls the priority of this element over the others.
		 *
		 * <p>An element's <b>priority</b> dictates when it can be applied, reapplied, reacted
		 * with or when it is rendered on top of the entity. Element priority uses natural
		 * ordering, also known as ascending order or "least to greatest".
		 *
		 * <p>For more information, you may refer to the methods that use Element priority.
		 *
		 * @param priority The priority of this element.
		 * 
		 * @see ElementComponent#getPrioritizedElements() ElementComponent#getPrioritizedElements
		 * @see ElementComponentImpl#triggerReactions(ElementalApplication, net.minecraft.entity.LivingEntity) ElementComponentImpl#triggerReactions
		 * @see ElementComponentImpl#attemptReapply(ElementalApplication) ElementComponentImpl#attemptReapply
		 */
		public ElementSettings priority(int priority) {
			this.priority = priority;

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
			// SevenElements.sublogger().info("Element ({}) - Total Duration: {} | Initial Gauge: {}", application.getElement(), this.getTotalDuration(application), application.getInitialGauge());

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

			if (owner.getWorld().isClient || !component.hasElementalApplication(Element.BURNING) || component.isBurningOnCD())
				return;

			if (!component.hasElementalApplication(Element.DENDRO) && !component.hasElementalApplication(Element.QUICKEN)) {
				component
					.getElementHolder(Element.BURNING)
					.setElementalApplication(null);

				return;
			}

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
