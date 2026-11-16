package io.github.xrickastley.sevenelements.element;

import java.text.DecimalFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.entity.util.EntityUtils;
import io.github.xrickastley.sevenelements.events.ElementEvents;
import io.github.xrickastley.sevenelements.exception.ElementalApplicationOperationException;
import io.github.xrickastley.sevenelements.exception.ElementalApplicationOperationException.Operation;
import io.github.xrickastley.sevenelements.mixin.WorldAccessor;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.TextHelper;
import io.github.xrickastley.sevenelements.util.codecs.WorldCodecs;

import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import net.minecraft.world.entity.EntityLookup;

/**
 * A class representing an Elemental Application for an entity.
 */
public final class ElementalApplication {
	private static final int MAX_ORIGIN_TICKS = 200;
	private static final DecimalFormat GAUGE_UNIT_FORMAT = new DecimalFormat("0.0");

	public static final Codec<ElementalApplication> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		WorldCodecs.LIVING_ENTITY.fieldOf("Owner").forGetter(ElementalApplication::getOwner),
		Element.CODEC.fieldOf("Element").forGetter(ElementalApplication::getElement),
		Uuids.INT_STREAM_CODEC.fieldOf("UUID").forGetter(ElementalApplication::getUuid),
		Codec.BOOL.fieldOf("IsFromAttack").forGetter(i -> i.isFromAttack),
		Codec.BOOL.fieldOf("IsAura").forGetter(ElementalApplication::isAuraElement),
		ElementalAttribute.SET_CODEC.optionalFieldOf("Attributes", new ObjectLinkedOpenHashSet<>()).forGetter(ElementalApplication::getAttributeSet),
		CustomCodecs.ORIGIN_ENTITIES.fieldOf("Origins").forGetter(i -> i.originEntities),
		Codec.DOUBLE.fieldOf("GaugeUnits").forGetter(ElementalApplication::getGaugeUnits),
		Codec.DOUBLE.optionalFieldOf("CurrentGauge").forGetter(Functions.compose(ElementalApplication::getCurrentGauge, Optional::of)),
		Codec.LONG.optionalFieldOf("AppliedAt").forGetter(Functions.compose(ElementalApplication::getAppliedAt, Optional::of))
	).apply(instance, ElementalApplication::fromCodec));

	public static final Codec<List<ElementalApplication>> LIST_CODEC = Codec.list(ElementalApplication.CODEC);

	private final LivingEntity owner;
	private final Element element;
	private final UUID uuid;
	private final boolean isFromAttack;
	private final boolean isAura;
	private final Set<ElementalAttribute> attributes;
	private final Map<UUID, Long> originEntities;
	private double gaugeUnits;
	private double currentGauge;
	private final double initialDecayRate;
	private long appliedAt;

	ElementalApplication(LivingEntity owner, Element element, Set<ElementalAttribute> attributes, UUID uuid, double gaugeUnits, boolean isFromAttack) {
		this(owner, element, attributes, uuid, gaugeUnits, isFromAttack, false);
	}

	ElementalApplication(LivingEntity owner, Element element, Set<ElementalAttribute> attributes, UUID uuid, double gaugeUnits, boolean isFromAttack, boolean isAura) {
		this.owner = owner;
		this.element = element;
		this.isAura = isAura;
		this.isFromAttack = isFromAttack;
		this.uuid = uuid;

		ElementalApplication.validateAttributes(this, attributes, (a, i) -> a.validate(i.getElement()));
		this.attributes = new ObjectOpenHashSet<>(attributes);

		this.originEntities = new Object2LongOpenHashMap<>();
		this.gaugeUnits = gaugeUnits;
		this.currentGauge = this.getInitialGauge();
		this.initialDecayRate = this.element.getDurationFunction().getDecayRate(this);
		this.appliedAt = owner.getWorld().getTime();
	}

	/**
	 * Creates an elemental application.
	 * 
	 * @param owner The owner of the provided elemental application.
	 * @param element The element of this elemental application.
	 * @param gaugeUnits The amount of elemental gauge units this elemental application has.
	 */
	public static ElementalApplication create(LivingEntity owner, Element element, double gaugeUnits) {
		return ElementalApplication.create(owner, element, gaugeUnits, false);
	}

	/**
	 * Creates an elemental application.
	 * 
	 * @param owner The owner of the provided elemental application.
	 * @param element The element of this elemental application.
	 * @param gaugeUnits The amount of elemental gauge units this elemental application has.
	 * @param isFromAttack Whether this elemental application is from an elemental attack.
	 */
	public static ElementalApplication create(LivingEntity owner, Element element, double gaugeUnits, boolean isFromAttack) {
		return ElementalApplication.create(owner, element, gaugeUnits, isFromAttack, Set.of());
	}

	/**
	 * Creates an elemental application.
	 * 
	 * @param owner The owner of the provided elemental application.
	 * @param element The element of this elemental application.
	 * @param gaugeUnits The amount of elemental gauge units this elemental application has.
	 * @param isFromAttack Whether this elemental application is from an elemental attack.
	 */
	public static ElementalApplication create(LivingEntity owner, Element element, double gaugeUnits, boolean isFromAttack, Set<ElementalAttribute> attributes) {
		return new ElementalApplication(owner, element, Set.copyOf(attributes), UUID.randomUUID(), gaugeUnits, isFromAttack);
	}

	private static <T> void validateAttributes(T instance, Set<ElementalAttribute> attributes, BiConsumer<ElementalAttribute, T> validator) {
		final IllegalArgumentException aggregate = new IllegalArgumentException("One or more elemental attributes have conflicts!");
	
		for (final ElementalAttribute attribute : attributes) {
			final Set<ElementalAttribute> conflicts = attribute.getConflicts(attributes);
		
			if (!conflicts.isEmpty())
				aggregate.addSuppressed(
					new IllegalArgumentException("The elemental attribute '" + attribute.getId() + "' conflicts with other provided attributes: " + conflicts.stream().map(Functions.compose(ElementalAttribute::getId, Identifier::toString)).collect(Collectors.joining(", ")))
				);
			
			try {
				validator.accept(attribute, instance);
			} catch (Exception e) {
				aggregate.addSuppressed(e);
			}
		}
	
		if (aggregate.getSuppressed().length > 0)
			throw aggregate;
	}

	private static ElementalApplication fromCodec(LivingEntity owner, Element element, UUID uuid, boolean isAura, boolean isFromAttack, Set<ElementalAttribute> attributes, Map<UUID, Long> originEntities, double gaugeUnits, Optional<Double> currentGauge, Optional<Long> appliedAt) {
		final ElementalApplication application = new ElementalApplication(owner, element, attributes, uuid, gaugeUnits, isFromAttack, isAura);

		application.originEntities.clear();
		application.originEntities.putAll(originEntities);
		application.currentGauge = currentGauge.orElse(application.currentGauge);
		application.appliedAt = appliedAt.orElse(application.appliedAt);

		return application;
	}

	/**
	 * Creates a new elemental application builder.
	 *
	 * <p>A builder is used for creating an elemental application without a {@code LivingEntity} to
	 * "own" the elemental application as of the moment.
	 *
	 * <p>Once an entity exists, an instance of {@code ElementalApplication} may be created through
	 * {@link ElementalApplication.Builder#build(LivingEntity) Builder#build()}.
	 */
	public static Builder builder() {
		return new ElementalApplication.Builder();
	}

	/**
	 * {@return the {@code Element} of this elemental application}
	 */
	public final Element getElement() {
		return this.element;
	}

	/**
	 * {@return the priority of the {@code Element} held by this elemental application}
	 */
	public final int getElementPriority() {
		return this.element.getPriorityFunction().getPriority(this);
	}

	/**
	 * {@return the owner of this elemental application}
	 */
	public final LivingEntity getOwner() {
		return this.owner;
	}

	/**
	 * {@return the UUID of this elemental application}
	 */
	public final UUID getUuid() {
		return this.uuid;
	}

	/**
	 * {@return the set of entities that applied this element recently}
	 * 
	 * <p>This includes other entities when this element is <i>reapplied</i> by a different entity.
	 */
	public final Set<LivingEntity> getOriginEntities() {
		final EntityLookup<?> lookup = ((WorldAccessor) this.owner.getWorld()).invokeGetEntityLookup();

		return this.originEntities
			.keySet()
			.stream()
			.<LivingEntity>mapMulti((uuid, consumer) -> ClassInstanceUtil.ifInstanceOf(lookup.get(uuid), LivingEntity.class, consumer))
			.collect(Collectors.toCollection(ObjectOpenHashSet::new));
	}

	/**
	 * {@return the origin of this elemental application}
	 * 
	 * <p>This is the most recent living entity that applied the element, if one exists.
	 */
	public final @Nullable LivingEntity getOrigin() {
		return this.originEntities
			.entrySet()
			.stream()
			.max(Map.Entry.comparingByValue())
			.map(entry -> EntityUtils.getEntityFromUuid(this.owner.getWorld(), entry.getKey(), LivingEntity.class))
			.orElse(null);
	}

	/**
	 * {@return the maximum gauge units of this elemental application}
	 */
	public final double getGaugeUnits() {
		return this.gaugeUnits;
	}

	/**
	 * {@return the current gauge units of this elemental application}
	 */
	public final double getCurrentGauge() {
		return this.currentGauge;
	}

	/**
	 * {@return the initial gauge of this elemental application}
	 */
	public final double getInitialGauge() {
		return this.gaugeUnits * (this.isAura && this.isFromAttack && this.element.hasAuraTax() ? 0.8 : 1);
	}

	/**
	 * Gets the element's default decay rate in {@code Gauge Units/tick}.
	 */
	public final double getDefaultDecayRate() {
		final double decayRate = this.element.hasDecayInheritance()
			? this.initialDecayRate
			: this.element.getDurationFunction().getDecayRate(this);

		// s/GU -> ticks/GU -> GU/tick
		return 1.0 / (decayRate * 20);
	}

	/**
	 * Gets the current decay rate in {@code Gauge Units/tick}.
	 */
	public final double getDecayRate() {
		final Element.DecayFunction customDecay = this.element.getDecayFunction();

		return customDecay == null
			? this.getDefaultDecayRate()
			: customDecay.getCustomDecayRate(this);
	}

	/**
	 * {@return the time this elemental application has been applied for, in world time}
	 */
	public final long getAppliedAt() {
		return this.appliedAt;
	}

	/**
	 * {@return the number of ticks this elemental application has been applied for}
	 */
	public final int getAppliedForTicks() {
		return (int) (this.owner.getWorld().getTime() - this.appliedAt);
	}

	/**
	 * {@return the number of remaining ticks this elemental application will be applied for}
	 */
	public final int getRemainingTicks() {
		// GU/tick -> ticks/GU
		final double decayRate = 1 / this.getDecayRate();

		return (int) (decayRate * this.currentGauge);
	}

	public final Text getText() {
		return this.getText(GAUGE_UNIT_FORMAT);
	}

	public final Text getText(@Nullable String gaugeFormat) {
		return this.getText(ClassInstanceUtil.<String, DecimalFormat>mapOrNull(gaugeFormat, DecimalFormat::new));
	}

	public final Text getText(@Nullable DecimalFormat gaugeFormat) {
		gaugeFormat = JavaScriptUtil.nullishCoalesing(gaugeFormat, GAUGE_UNIT_FORMAT);

		return TextHelper.color(
			Text.translatable("formats.seven-elements.elemental_application.gauge_unit", gaugeFormat.format(this.currentGauge), this.element.getString()),
			this.element.getColor()
		);
	}

	/**
	 * Checks if the element in this elemental application is of the given {@code element}.
	 * @param element The {@code Element} to compare with this elemental application.
	 */
	public final boolean isOfElement(Element element) {
		return this.element == element;
	}

	/**
	 * Returns whether this elemental application is an aura element.
	 */
	public final boolean isAuraElement() {
		return this.isAura;
	}

	/**
	 * Returns whether this elemental application is empty, usually when the current gauge is 0.
	 */
	public final boolean isEmpty() {
		return this.currentGauge <= 0;
	}

	/**
	 * {@return whether this elemental application has the specified attribute}
	 * 
	 * @param attribute The attribute to check for.
	 */
	public final boolean hasAttribute(ElementalAttribute attribute) {
		return this.attributes.contains(attribute);
	}

	final Set<ElementalAttribute> getAttributeSet() {
		return Set.copyOf(this.attributes);
	}

	/**
	 * Adds an origin entity to this elemental application.
	 * @param origin The origin entity to add to this elemental application.
	 */
	@ApiStatus.Internal
	public final ElementalApplication addOriginEntity(LivingEntity origin) {
		if (origin != null)
			this.originEntities.put(origin.getUuid(), origin.getWorld().getTime());

		return this;
	}

	/**
	 * Clears the gauge units in this elemental application, effectively making it a 0U 
	 * application.
	 */
	public final void clearGauge() {
		this.currentGauge = 0;
	}

	/**
	 * Reduces the amount of gauge units in this elemental application, then returns the final 
	 * amount of gauge units reduced.
	 * 
	 * @param gaugeUnits The amount of gauge units to reduce.
	 * 
	 * @return The final amount of gauge units reduced.
	 */
	public final double reduceGauge(double gaugeUnits) {
		return this.reduceGauge(gaugeUnits, false);
	}

	private final double reduceGauge(double gaugeUnits, boolean isGaugeDecay) {
		final double previousValue = this.currentGauge;

		this.currentGauge = Math.max(this.currentGauge - gaugeUnits, 0);

		final double diff = previousValue - this.currentGauge;
		final ElementComponent component = ElementComponent.KEY.get(this.owner);

		Element.getLinkedElementsFor(this, isGaugeDecay)
			.map(component::getElementalApplication)
			.filter(Objects::nonNull)
			.forEach(application -> application.currentGauge = Math.max(application.currentGauge - diff, 0));

		return diff;
	}

	public final void tick() {
		this.reduceGauge(this.getDecayRate(), true);
		this.clearOriginEntities();
	}

	private final void clearOriginEntities() {
		if (this.originEntities.size() < 1)
			return;

		final Comparator<Map.Entry<UUID, Long>> comparator = Map.Entry.comparingByValue();
		final Iterator<Map.Entry<UUID, Long>> iterator = this.originEntities.entrySet().iterator();
		Map.Entry<UUID, Long> max = null;

		while (iterator.hasNext()) {
			final Map.Entry<UUID, Long> entry = iterator.next();

			if (max == null || comparator.compare(max, entry) > 0)
				max = entry;

			if (entry.getValue() + MAX_ORIGIN_TICKS < this.getOwner().getWorld().getTime())
				iterator.remove();
		}

		if (this.originEntities.isEmpty())
			this.originEntities.put(max.getKey(), max.getValue());
	}

	/**
	 * Reapplies this elemental application, given that {@code element} is the same element as this
	 * {@code ElementalApplication}.
	 * 
	 * @param element The element to reapply for this application.
	 * @param gaugeUnits The amount of Elemental Gauge Units to reapply.
	 */
	public final void reapply(Element element, double gaugeUnits) {
		this.reapply(ElementalApplication.create(this.owner, element, gaugeUnits));
	}

	/**
	 * Reapplies this elemental application, given that {@code application} has the same element as this one.
	 * @param application The elemental application to reapply using this application.
	 */
	public final void reapply(ElementalApplication application) {
		if (application.element != this.element) 
			throw new ElementalApplicationOperationException(Operation.REAPPLICATION_INVALID_ELEMENT, this, application);

		final Element.RefreshMode refreshMode = this.element.getRefreshMode();

		this.mergeOriginEntities(application.originEntities);

		if (!application.isEmpty())
			this.mergeAttributes(application.attributes);
		
		this.gaugeUnits = refreshMode.refreshGaugeUnits(this.gaugeUnits, application.gaugeUnits);
		this.currentGauge = refreshMode.refreshCurrentGauge(this, application);

		ElementEvents.REAPPLIED.invoker().onElementReapplied(this);

		ElementComponent.sync(this.owner);
	}

	private final void mergeAttributes(Set<ElementalAttribute> attributes) {
		for (final ElementalAttribute attribute : attributes)
			if (attribute.canApply(this)) this.attributes.add(attribute);
	}

	private final void mergeOriginEntities(Map<UUID, Long> originEntities) {
		final Map<UUID, Long> current = this.originEntities;
		final Map<UUID, Long> joining = new Object2ObjectLinkedOpenHashMap<>(originEntities);

		for (final Map.Entry<UUID, Long> entry : current.entrySet())
			current.merge(entry.getKey(), JavaScriptUtil.nullishCoalesing(joining.remove(entry.getKey()), Long.MIN_VALUE), Long::max);

		this.originEntities.putAll(joining);
	}

	/**
	 * {@return a new instance of this elemental application as an aura element}
	 */
	@ApiStatus.Internal
	public final ElementalApplication asAuraElement() {
		if (this.isAura)
			return this;

		final ElementalApplication auraApp = new ElementalApplication(this.owner, this.element, this.attributes, UUID.randomUUID(), this.gaugeUnits, this.isFromAttack, true);

		auraApp.originEntities.clear();
		auraApp.originEntities.putAll(this.originEntities);

		final double possibleAuraTax = auraApp.gaugeUnits - auraApp.getInitialGauge();
		auraApp.currentGauge = Math.max(0, this.currentGauge - possibleAuraTax);
		auraApp.appliedAt = this.appliedAt;		

		return auraApp;
	}

	/**
	 * {@return a copy of this elemental application with a different UUID}
	 */
	public final ElementalApplication copy() {
		final ElementalApplication copy = new ElementalApplication(this.owner, this.element, this.attributes, UUID.randomUUID(), this.gaugeUnits, this.isFromAttack, this.isAura);

		copy.originEntities.clear();
		copy.originEntities.putAll(this.originEntities);
		copy.currentGauge = this.currentGauge;
		copy.appliedAt = this.appliedAt;	

		return copy;
	}

	public final void updateFromData(ElementalApplication application) {
		if (!application.uuid.equals(this.uuid))
			throw new ElementalApplicationOperationException(Operation.INVALID_UUID_VALUES, this, application);

		if (application.element != this.element)
			throw new ElementalApplicationOperationException(Operation.REAPPLICATION_INVALID_ELEMENT, this, application);

		this.originEntities.clear();
		this.originEntities.putAll(application.originEntities);
		this.currentGauge = application.currentGauge;
		this.gaugeUnits = application.gaugeUnits;
		this.appliedAt = application.appliedAt;
	}

	@Override
	public final String toString() {
		return String.format(
			"%s@%s[element=%s, gaugeUnits=%2f, currentGauge=%.2f, isFromAttack=%b, isAura=%b]",
			this.getClass().getSimpleName(),
			Integer.toHexString(this.hashCode()),
			this.getElement().toString(),
			this.getGaugeUnits(),
			this.getCurrentGauge(),
			this.isFromAttack,
			this.isAura
		);
	}

	private static final class CustomCodecs {
		private static final Codec<Map<UUID, Long>> ORIGIN_ENTITIES
			 = Codec
			 	.list(OriginEntity.CODEC)
				.xmap(
					list -> list
						.stream()
						.collect(Collectors.toMap(
							OriginEntity::origin,
							OriginEntity::appliedAt,
							Long::max,
							Object2ObjectLinkedOpenHashMap::new
						)),
					map -> map
						.entrySet()
						.stream()
						.map(entry -> new OriginEntity(entry.getKey(), entry.getValue()))
						.toList()
				);

		private static final record OriginEntity(UUID origin, long appliedAt) {
			private static final Codec<OriginEntity> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Uuids.INT_STREAM_CODEC.fieldOf("Origin").forGetter(OriginEntity::origin),
				Codec.LONG.fieldOf("AppliedAt").forGetter(OriginEntity::appliedAt)
			).apply(instance, OriginEntity::new));
		}
	}

	public static sealed class Builder permits ImmutableBuilder {
		public static final Codec<ElementalApplication.Builder> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Element.CODEC.fieldOf("element").forGetter(i -> i.element),
			Codec.DOUBLE.fieldOf("gauge_units").forGetter(i -> i.gaugeUnits),
			Codec.BOOL.optionalFieldOf("from_attack", true).forGetter(i -> i.isFromAttack),
			ElementalAttribute.NON_ENTRY_REGISTRY_CODEC.listOf().xmap(Set::copyOf, List::copyOf).optionalFieldOf("attributes", Set.of()).forGetter(i -> i.attributes)
		).apply(instance, ElementalApplication.Builder::new));

		private Element element;
		private double gaugeUnits;
		private boolean isFromAttack;
		private Set<ElementalAttribute> attributes = new HashSet<>();

		private Builder() {}

		private Builder(Element element, double gaugeUnits, boolean isFromAttack, Set<ElementalAttribute> attributes) {
			this.element = element;
			this.gaugeUnits = gaugeUnits;
			this.isFromAttack = isFromAttack;
			this.attributes = new HashSet<>(attributes);
		}

		public static Text getText(Builder builder) {
			return getText(builder, GAUGE_UNIT_FORMAT);
		}

		public static Text getText(Builder builder, @Nullable String gaugeFormat) {
			return getText(builder, ClassInstanceUtil.<String, DecimalFormat>mapOrNull(gaugeFormat, DecimalFormat::new));
		}

		public static Text getText(Builder builder, @Nullable DecimalFormat gaugeFormat) {
			gaugeFormat = JavaScriptUtil.nullishCoalesing(gaugeFormat, GAUGE_UNIT_FORMAT);

			return TextHelper.color(
				Text.translatable("formats.seven-elements.elemental_application.gauge_unit", gaugeFormat.format(builder.gaugeUnits), builder.element.getString()),
				builder.element.getColor()
			);
		}

		public Element getElement() {
			return this.element;
		}

		public double getGaugeUnits() {
			return this.gaugeUnits;
		}

		public Set<ElementalAttribute> getAttributes() {
			return Collections.unmodifiableSet(this.attributes);
		}

		public Builder element(Element element) {
			this.element = element;

			return this;
		}

		public Builder isFromAttack() {
			return this.isFromAttack(true);
		}

		public Builder isFromAttack(boolean isFromAttack) {
			this.isFromAttack = isFromAttack;

			return this;
		}

		public Builder gaugeUnits(double gaugeUnits) {
			this.gaugeUnits = gaugeUnits;

			return this;
		}

		public Builder attributes(ElementalAttribute attribute) {
			this.attributes = Set.of(attribute);

			return this;
		}

		@SafeVarargs
		public final Builder attributes(ElementalAttribute... attributes) {
			Stream
				.of(attributes)
				.forEachOrdered(this::attributes);

			return this;
		}

		/**
		 * {@return a new, mutable copy of this elemental application builder instance}
		 */
		public final Builder copy() {
			return new Builder(this.element, this.gaugeUnits, this.isFromAttack, this.attributes);
		}

		/**
		 * {@return a new, mutable copy of this elemental application builder instance with its
		 * attributes overwritten with the provided parameters, if provided}
		 * 
		 * @param builder The elemental application builder to use in filling undefined attributes
		 * for the new elemental application builder.
		 */
		public final Builder fill(final ElementalApplication.Builder builder) {
			return this.fill(builder.element, builder.gaugeUnits, builder.isFromAttack, builder.attributes);
		}

		/**
		 * {@return a new, mutable copy of this elemental application builder instance with its
		 * attributes overwritten with the provided parameters, if provided}
		 * 
		 * @param element The element of the new elemental application builder.
		 * @param gaugeUnits The gauge units of the new elemental application builder.
		 * @param isFromAttack Whether the elemental application is from an attack.
		 * @param attributes The attributes of the new elemental application builder.
		 */
		public final Builder fill(final @Nullable Element element, final @Nullable Double gaugeUnits, final @Nullable Boolean isFromAttack, final @Nullable Set<ElementalAttribute> attributes) {
			return new Builder(
				JavaScriptUtil.nullishCoalesing(element, this.element),
				JavaScriptUtil.nullishCoalesing(gaugeUnits, this.gaugeUnits),
				JavaScriptUtil.nullishCoalesing(isFromAttack, this.isFromAttack),
				JavaScriptUtil.nullishCoalesing(attributes, this.attributes)
			);
		}

		/**
		 * {@return a new, immutable copy of this elemental application builder instance}
		 */
		public final Builder toImmutable() {
			return new ImmutableBuilder(this);
		}

		/**
		 * {@return a new, immutable copy of this elemental application builder instance with its
		 * attributes overwritten with the provided parameters, if provided}
		 * 
		 * @param builder The elemental application builder to use in filling undefined attributes
		 * for the new elemental application builder.
		 */
		public final Builder fillImmutable(final @Nullable ElementalApplication.Builder builder) {
			return this.fillImmutable(builder.element, builder.gaugeUnits, builder.isFromAttack, builder.attributes);
		}

		/**
		 * {@return a new, immutable copy of this elemental application builder instance with its
		 * attributes overwritten with the provided parameters, if provided}
		 * 
		 * @param element The element of the new elemental application builder.
		 * @param gaugeUnits The gauge units of the new elemental application builder.
		 * @param isFromAttack Whether the elemental application is from an attack.
		 * @param attributes The attributes of the new elemental application builder.
		 */
		public final Builder fillImmutable(final @Nullable Element element, final @Nullable Double gaugeUnits, final @Nullable Boolean isFromAttack, final @Nullable Set<ElementalAttribute> attributes) {
			return new ImmutableBuilder(
				JavaScriptUtil.nullishCoalesing(element, this.element),
				JavaScriptUtil.nullishCoalesing(gaugeUnits, this.gaugeUnits),
				JavaScriptUtil.nullishCoalesing(isFromAttack, this.isFromAttack),
				JavaScriptUtil.nullishCoalesing(attributes, this.attributes)
			);
		}

		/**
		 * {@return a new, unique elemental application for the provided owner}
		 * 
		 * @param owner The entity this elemental application builder will be applied to.
		 */
		public final ElementalApplication build(final LivingEntity owner) {
			Objects.requireNonNull(this.element, "The builder field \"element\" is required!");
			ElementalApplication.validateAttributes(this, this.attributes, (a, i) -> a.validate(i.getElement()));

			return new ElementalApplication(owner, this.element, this.attributes, UUID.randomUUID(), this.gaugeUnits, this.isFromAttack);
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj) return true;

			return obj instanceof final Builder builder
				&& this.element == builder.element
				&& this.isFromAttack == builder.isFromAttack
				&& this.gaugeUnits == builder.gaugeUnits;
		}

		@Override
		public int hashCode() {
			return Objects.hash(this.element, this.isFromAttack, this.gaugeUnits);
		}
	}

	private static final class ImmutableBuilder extends Builder {
		private ImmutableBuilder(Element element, double gaugeUnits, boolean isFromAttack, Set<ElementalAttribute> attributes) {
			super(element, gaugeUnits, isFromAttack, attributes);
		}

		private ImmutableBuilder(final ElementalApplication.Builder builder) {
			super(builder.element, builder.gaugeUnits, builder.isFromAttack, builder.attributes);
		}

		@Override
		public final Builder element(Element element) {
			throw new UnsupportedOperationException();
		}

		@Override
		public final Builder isFromAttack(boolean isAura) {
			throw new UnsupportedOperationException();
		}

		@Override
		public final Builder gaugeUnits(double gaugeUnits) {
			throw new UnsupportedOperationException();
		}

		@Override
		public final Builder attributes(ElementalAttribute attribute) {
			throw new UnsupportedOperationException();
		}
	}

	public static final class Partial {
		public static final Codec<ElementalApplication.Partial> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Element.CODEC.fieldOf("Element").forGetter(i -> i.element),
			Uuids.INT_STREAM_CODEC.fieldOf("UUID").forGetter(i -> i.uuid),
			Codec.BOOL.fieldOf("IsFromAttack").forGetter(i -> i.isFromAttack),
			Codec.BOOL.fieldOf("IsAura").forGetter(i -> i.isAura),
			ElementalAttribute.SET_CODEC.optionalFieldOf("Attributes", new ObjectLinkedOpenHashSet<>()).forGetter(i -> i.attributes),
			CustomCodecs.ORIGIN_ENTITIES.fieldOf("Origins").forGetter(i -> i.originEntities),
			Codec.DOUBLE.fieldOf("GaugeUnits").forGetter(i -> i.gaugeUnits),
			Codec.DOUBLE.optionalFieldOf("CurrentGauge").forGetter(i -> i.currentGauge),
			Codec.LONG.optionalFieldOf("AppliedAt").forGetter(i -> i.appliedAt)
		).apply(instance, ElementalApplication.Partial::new));

		public static final Codec<List<ElementalApplication.Partial>> LIST_CODEC = Codec.list(ElementalApplication.Partial.CODEC);

		private final Element element;
		private final UUID uuid;
		private final boolean isFromAttack;
		private final boolean isAura;
		private final Set<ElementalAttribute> attributes;
		private final Map<UUID, Long> originEntities;
		private final double gaugeUnits;
		private final Optional<Double> currentGauge;
		private final Optional<Long> appliedAt;

		private Partial(Element element, UUID uuid, boolean isAura, boolean isFromAttack, Set<ElementalAttribute> attributes, Map<UUID, Long> originEntities, double gaugeUnits, Optional<Double> currentGauge, Optional<Long> appliedAt) {
			this.element = element;
			this.uuid = uuid;
			this.isFromAttack = isFromAttack;
			this.isAura = isAura;
			this.attributes = attributes;
			this.originEntities = originEntities;
			this.gaugeUnits = gaugeUnits;
			this.currentGauge = currentGauge;
			this.appliedAt = appliedAt;
		}

		public ElementalApplication create(LivingEntity owner) {
			final ElementalApplication application = new ElementalApplication(owner, element, attributes, uuid, gaugeUnits, isFromAttack, isAura);

			application.originEntities.clear();
			application.originEntities.putAll(originEntities);
			application.currentGauge = currentGauge.orElse(application.currentGauge);
			application.appliedAt = appliedAt.orElse(application.appliedAt);

			return application;
		}
	}
}
