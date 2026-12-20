package io.github.xrickastley.sevenelements.element.reaction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.advancement.criterion.SevenElementsCriteria;
import io.github.xrickastley.sevenelements.annotation.Sealed;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.element.reaction.base.AdditiveElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.base.AmplifyingElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.base.ModifiesReactionStrength;
import io.github.xrickastley.sevenelements.events.ReactionTriggerContext;
import io.github.xrickastley.sevenelements.events.ReactionTriggered;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;
import io.github.xrickastley.sevenelements.factory.SevenElementsSoundEvents;
import io.github.xrickastley.sevenelements.networking.ShowElementalReactionS2CPayload;
import io.github.xrickastley.sevenelements.registry.SevenElementsEntityTypeTags;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Consumers;
import io.github.xrickastley.sevenelements.util.CritMultiplierContext;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.Predicates;
import io.github.xrickastley.sevenelements.util.TextHelper;

import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public abstract class ElementalReaction {
	private final RegistryEntry.Reference<ElementalReaction> registryEntry = SevenElementsRegistries.ELEMENTAL_REACTION.createEntry(this);

	protected final Identifier id;
	protected final @Nullable Text text;
	protected final Type type;
	protected final double reactionConsumption;
	protected final ReactionCoefficientProvider reactionCoefficient;
	protected final ReactionElement auraElement;
	protected final ReactionElement triggeringElement;
	protected final Set<RegistryEntry<EntityAttribute>> reactionBonusAttributes;
	protected final ElementalReaction reactionKey;
	protected final int priority;
	protected final boolean reversible;
	protected final boolean applyResultAsAura;
	protected final boolean endsReactionTrigger;
	protected final boolean preventsPriorityUpgrade;
	protected final boolean allowsDoubleAura;
	protected final Set<Identifier> preventsReactionsAfter;
	protected final List<Element> reactionDisplayOrder;
	protected final ReactionPredicate condition;

	protected ElementalReaction(Settings settings) {
		if (settings.triggeringElement.isEmpty() || settings.triggeringElement.get().element() == null)
			throw new IllegalArgumentException("A triggering element must be specified for an elemental reaction!");

		this.id = settings.id;
		this.text = settings.text;

		this.type = settings.type.orElse(Type.TRANSFORMATIVE);
		this.reactionConsumption = settings.reactionConsumption.orElse(1.0);
		this.reactionCoefficient = settings.reactionCoefficient.orElse(new ReactionCoefficientProvider(1.0));
		this.auraElement = settings.auraElement.orElse(null);
		this.triggeringElement = settings.triggeringElement.get();
		this.reactionBonusAttributes = settings.reactionBonusAttributes.orElseGet(Set::of);
		this.reactionKey = settings.reactionKey.orElse(this);
		this.priority = settings.priority.orElse(0);
		this.reversible = settings.reversible.orElse(false);
		this.applyResultAsAura = settings.applyResultAsAura.orElse(false);
		this.endsReactionTrigger = settings.endsReactionTrigger.orElse(false);
		this.preventsPriorityUpgrade = settings.preventsPriorityUpgrade.orElse(false);
		this.allowsDoubleAura = settings.allowDoubleAura.orElse(false);
		this.preventsReactionsAfter = settings.preventsReactionsAfter.orElseGet(Set::of);
		this.reactionDisplayOrder = settings.reactionDisplayOrder.orElseGet(this::generateReactionDisplayOrder);
		this.condition = settings.condition.orElse((a, b) -> true);
	}

	public static float getLevelMultiplier(ServerWorld world) {
		return (float) world
			.getGameRules()
			.getValue(SevenElementsGameRules.LEVEL_MULTIPLIER)
			.floatValue();
	}

	public static float getLevelMultiplier(World world) {
		return world instanceof final ServerWorld serverWorld
			? ElementalReaction.getLevelMultiplier(serverWorld)
			: 1;
	}

	/** @deprecated Use {@link AoEContext} instead. */
	@Deprecated(forRemoval = true)
	public static List<Entity> getEntitiesInAoE(Entity target, double radius) {
		return ElementalReaction.getEntitiesInAoE(target, radius, e -> true);
	}

	/** @deprecated Use {@link AoEContext} instead. */
	@Deprecated(forRemoval = true)
	public static List<Entity> getEntitiesInAoE(Entity target, double radius, Predicate<? super Entity> filter) {
		return ElementalReaction.getEntitiesInAoE(target.getLerpedPos(1f), target.getEntityWorld(), radius, filter);
	}

	/** @deprecated Use {@link AoEContext} instead. */
	@Deprecated(forRemoval = true)
	public static List<Entity> getEntitiesInAoE(Vec3d pos, World world, double radius, Predicate<? super Entity> filter) {
		return ElementalReaction.getEntitiesInAoE(Entity.class, pos, world, radius, filter);
	}

	public static <E extends Entity> List<E> getEntitiesInAoE(Class<E> entityClass, Vec3d pos, World world, double radius, Predicate<? super E> filter) {
		final List<E> targets = world.getNonSpectatingEntities(entityClass, Box.of(pos, radius * 2, radius * 2, radius * 2));

		targets.removeIf(entity -> entity.squaredDistanceTo(pos) >= radius * radius || !filter.test(ClassInstanceUtil.cast(entity)));

		return targets;
	}

	public static AoEContext<Entity> createAoEContext() {
		return ElementalReaction.createAoEContext(Entity.class);
	}

	public static <E extends Entity> AoEContext<E> createAoEContext(Class<E> entityClass) {
		return new AoEContext<>(entityClass);
	}

	public static Comparator<ElementalReaction> getComparator(ElementalApplication triggeringElement) {
		return Comparator
			.<ElementalReaction>comparingInt(reaction -> reaction.getElementPriority(triggeringElement))
			.thenComparing(Comparator.<ElementalReaction>comparingInt(reaction -> reaction.getReactionPriority()).reversed());
	}

	public static boolean isValidTarget(Entity entity) {
		return entity instanceof final LivingEntity livingEntity
			&& !livingEntity.isDead()
			&& !livingEntity.getType().isIn(SevenElementsEntityTypeTags.IGNORED_TARGETS)
			&& !livingEntity.isInCreativeMode();
	}

	@SafeVarargs
	public static final SpecialReactionStrengthContext getIndirectSpecialMultiReactionStrength(Set<? extends LivingEntity> contributors, World world, ElementalReaction mainReaction, ElementalReaction... otherReactions) {
		final Iterator<Double> dmgMultiplierIt = List.of(0.6, 0.3, 0.05, 0.05).iterator();

		return contributors
			.stream()
			.map(origin -> getSingleIndirectSpecialMultiReactionStrength(origin, world, mainReaction, otherReactions))
			.sorted(Comparator.reverseOrder())
			.limit(4)
			.map(context -> context.applyMultiplier(dmgMultiplierIt.next()))
			.reduce((a, b) -> new SpecialReactionStrengthContext(a.strength + b.strength, a.isCrit))
			.orElse(getSingleIndirectSpecialMultiReactionStrength(null, world, mainReaction, otherReactions));
	}

	private static final SpecialReactionStrengthContext getSingleIndirectSpecialMultiReactionStrength(LivingEntity origin, World world, ElementalReaction mainReaction, ElementalReaction... otherReactions) {
		final CritMultiplierContext critContext = CritMultiplierContext.create(origin);
		final double bonusReactionMultiplier = 1 + mainReaction.type.getElementalMasteryBonus(origin)
			+ mainReaction.getReactionBonus(origin)
			+ Stream.of(otherReactions)
				.reduce(0.0, (acc, reaction) -> acc + reaction.getReactionBonus(origin), Double::sum);

		return new SpecialReactionStrengthContext(
			mainReaction.getReactionCoefficient(world, origin) * ElementalReaction.getLevelMultiplier(world)
				* bonusReactionMultiplier
				* critContext.multiplier(),
			critContext.isCrit()
		);
	}

	private static void onRegistryEntryAdd(int rawId, Identifier id, ElementalReaction reaction) {
		if (!reaction.getId().equals(id))
			throw new IllegalArgumentException("The elemental reaction '" + id + "' must have its registry id and set id equal! Registry ID: '" + id + "', Set ID: '" + reaction.getId() + "'");
	}

	private List<Element> generateReactionDisplayOrder() {
		final List<Element> displayOrder = new ArrayList<>();

		ClassInstanceUtil.ifPresentMapped(this.auraElement, ReactionElement::element, displayOrder::add);
		ClassInstanceUtil.ifPresentMapped(this.triggeringElement, ReactionElement::element, displayOrder::add);

		return List.copyOf(displayOrder);
	}

	public boolean hasElement(Element element) {
		return element == this.auraElement.element || element == this.triggeringElement.element;
	}

	public boolean hasAnyElement(Collection<Element> elements) {
		return this.hasAnyElement(elements.stream());
	}

	public boolean hasAnyElement(Stream<Element> elements) {
		return elements.anyMatch(this::hasElement);
	}

	public final Element getAuraElement() {
		return auraElement.element;
	}

	public final Element getTriggeringElement() {
		return triggeringElement.element;
	}

	public final int getHighestElementPriority(final LivingEntity target) {
		final ElementComponent component = ElementComponent.KEY.get(target);
		final Function<ReactionElement, Integer> getElementPriority = Functions.with(ReactionElement::getElementPriority, component);

		return Math.max(
			ClassInstanceUtil.compute(this.auraElement, getElementPriority, Integer.MIN_VALUE),
			ClassInstanceUtil.compute(this.triggeringElement, getElementPriority, Integer.MIN_VALUE)
		);
	}

	public final @Nullable Text getText() {
		return text;
	}

	public final double getReactionCoefficient() {
		return this.reactionCoefficient.get(null, null);
	}

	public final double getReactionCoefficient(Entity origin) {
		return this.reactionCoefficient.get(ClassInstanceUtil.mapOrNull(origin, Entity::getEntityWorld), origin);
	}

	public final double getReactionCoefficient(World world, Entity origin) {
		return this.reactionCoefficient.get(world, origin);
	}

	public final double getBonusReactionMultiplier(@Nullable Entity origin) {
		return 1 + this.type.getElementalMasteryBonus(origin) + this.getReactionBonus(origin);
	}

	private final double getReactionBonus(@Nullable Entity origin) {
		if (!(origin instanceof final LivingEntity entity))
			return 0.0;

		return this.reactionBonusAttributes
			.stream()
			.map(attribute -> entity.getAttributeValue(attribute) / 100)
			.reduce(Double::sum)
			.orElse(0.0);
	}

	public final float getReactionStrength(@NotNull Entity origin) {
		return this.getReactionStrength(origin.getEntityWorld(), origin);
	}

	public final float getReactionStrength(World world) {
		return this.getReactionStrength(world, null);
	}

	@Sealed({ AdditiveElementalReaction.class, AmplifyingElementalReaction.class })
	public final float getReactionStrength(World world, @Nullable Entity origin) {
		return this instanceof final ModifiesReactionStrength reaction
			? reaction.getCustomReactionStrength(world, origin)
			: (float) (this.getReactionCoefficient(world, origin) * ElementalReaction.getLevelMultiplier(world)
			* this.getBonusReactionMultiplier(origin));
	}

	public final SpecialReactionStrengthContext getIndirectSpecialReactionStrength(Set<? extends LivingEntity> contributors, World world) {
		final Iterator<Double> dmgMultiplierIt = List.of(0.6, 0.3, 0.05, 0.05).iterator();

		return contributors
			.stream()
			.map(origin -> this.getSingleIndirectSpecialReactionStrength(origin, world))
			.sorted(Comparator.reverseOrder())
			.limit(4)
			.map(context -> context.applyMultiplier(dmgMultiplierIt.next()))
			.reduce((a, b) -> new SpecialReactionStrengthContext(a.strength + b.strength, a.isCrit))
			.orElse(this.getSingleIndirectSpecialReactionStrength(null, world));
	}

	private final SpecialReactionStrengthContext getSingleIndirectSpecialReactionStrength(LivingEntity origin, World world) {
		final CritMultiplierContext critContext = CritMultiplierContext.create(origin);

		return new SpecialReactionStrengthContext(
			this.getReactionCoefficient(world, origin) * ElementalReaction.getLevelMultiplier(world)
				* this.getBonusReactionMultiplier(origin)
				* critContext.multiplier(),
			critContext.isCrit()
		);
	}

	public final ElementalReaction getReactionKey() {
		return this.reactionKey;
	}

	public final List<Element> getReactionDisplayOrder() {
		return this.reactionDisplayOrder;
	}

	public final boolean shouldApplyResultAsAura() {
		return this.applyResultAsAura;
	}

	public final boolean shouldEndReactionTrigger() {
		return this.endsReactionTrigger;
	}

	public final boolean shouldPreventPriorityUpgrade() {
		return this.preventsPriorityUpgrade;
	}

	public final boolean preventsReaction(ElementalReaction reaction) {
		return this.preventsReaction(reaction.getId());
	}

	public final boolean preventsReaction(Identifier reactionId) {
		return this.preventsReactionsAfter.contains(reactionId);
	}

	/**
	 * Gets the priority of this Elemental Reaction.
	 * @param application The applied Elemental Application, which should be the triggering element.
	 * @return The priority of this Elemental Reaction.
	 */
	public final int getElementPriority(ElementalApplication application) {
		return getElementPriority(application.getElement());
	}

	/**
	 * Gets the priority of this Elemental Reaction.
	 * @param triggeringElement The applied element, also known as the triggering element.
	 * @return The priority of this Elemental Reaction.
	 */
	public final int getElementPriority(Element triggeringElement) {
		return triggeringElement.equals(this.triggeringElement.element)
			? this.triggeringElement.priority.orElse(Integer.MAX_VALUE)
			: triggeringElement.equals(this.auraElement.element) && this.reversible
				? this.auraElement.priority.orElse(Integer.MAX_VALUE)
				: Integer.MAX_VALUE;
	}

	public final int getReactionPriority() {
		return this.priority;
	}

	public final Identifier getId() {
		return id;
	}

	public final RegistryEntry.Reference<ElementalReaction> getRegistryEntry() {
		return this.registryEntry;
	}

	public final boolean idEquals(ElementalReaction reaction) {
		return this.id.equals(reaction.getId());
	}

	/**
	 * {@return whether this elemental reaction is in {@code tag}}
	 */
	public final boolean isIn(TagKey<ElementalReaction> tag) {
		return this.registryEntry.isIn(tag);
	}

	public final boolean isIn(RegistryEntryList<ElementalReaction> registryEntryList) {
		return registryEntryList.contains(this.registryEntry);
	}

	public boolean isTriggerable(Entity entity) {
		return entity instanceof final LivingEntity livingEntity
			&& this.isTriggerable(livingEntity);
	}

	public boolean isTriggerable(LivingEntity entity) {
		final ElementComponent component = ElementComponent.KEY.get(entity);

		final ElementalApplication auraElement = component.getElementalApplication(this.auraElement.element);
		final ElementalApplication trigElement = component.getElementalApplication(this.triggeringElement.element);

		return auraElement != null
			&& trigElement != null
			&& !auraElement.isEmpty()
			&& !trigElement.isEmpty()
			&& (
				(auraElement.isAuraElement() && (!trigElement.isAuraElement() || this.allowsDoubleAura))
				|| (reversible && (!auraElement.isAuraElement() || this.allowsDoubleAura) && trigElement.isAuraElement())
			)
			&& this.condition.test(auraElement, trigElement);
	}

	public final boolean trigger(LivingEntity entity) {
		return this.trigger(entity, null);
	}

	public final boolean trigger(LivingEntity entity, @Nullable LivingEntity origin) {
		if (!this.isTriggerable(entity)) return false;

		final ApplicationContext context = this.getElementalApplications(ElementComponent.KEY.get(entity));

		final ElementalApplication auraElement = context.auraElement;
		final ElementalApplication triggeringElement = context.triggeringElement;

		final double reducedGauge = this.reduceElementalGauges(auraElement, triggeringElement);

		if (origin instanceof final ServerPlayerEntity player)
			SevenElementsCriteria.REACTION_TRIGGERED.trigger(player, this, triggeringElement.getElement());

		ReactionTriggered.EVENT
			.invoker()
			.onReactionTriggered(new ReactionTriggerContext(this, auraElement, triggeringElement, reducedGauge, entity, origin));

		this.onReaction(entity, auraElement, triggeringElement, reducedGauge, origin);
		this.displayReaction(entity);

		entity
			.getEntityWorld()
			.playSound(null, entity.getBlockPos(), SevenElementsSoundEvents.REACTION, SoundCategory.PLAYERS, 1.0f, 1.0f);

		return true;
	}

	/**
	 * {@return a pair containing elemental application instances representing the aura element and
	 * triggering element, respectively}
	 *
	 * <p>The implementation <b>must</b> guarantee that the right-hand side of the pair: the
	 * triggering element, is not {@code null}, as it is used for the
	 * {@link SevenElementsCriteria#REACTION_TRIGGERED} advancement criterion.
	 *
	 * @param component The element component of the target.
	 */
	protected ApplicationContext getElementalApplications(final ElementComponent component) {
		ElementalApplication auraElement = component.getElementalApplication(this.auraElement.element);
		ElementalApplication triggeringElement = component.getElementalApplication(this.triggeringElement.element);

		if (triggeringElement.isAuraElement() && !auraElement.isAuraElement()) {
			ElementalApplication a = triggeringElement;
			triggeringElement = auraElement;
			auraElement = a;
		}

		return new ApplicationContext(auraElement, triggeringElement);
	}

	/**
	 * {@return the highest amount of elemental gauge units reduced from both elemental
	 * applications}
	 *
	 * @param auraElement The aura element.
	 * @param triggeringElement The triggering element.
	 */
	protected double reduceElementalGauges(final ElementalApplication auraElement, final @NotNull ElementalApplication triggeringElement) {
		final double reducedGauge = auraElement.reduceGauge(reactionConsumption * triggeringElement.getCurrentGauge());
		triggeringElement.reduceGauge(reducedGauge);

		return reducedGauge;
	}

	protected final Set<LivingEntity> getContributors(final @Nullable LivingEntity origin, final ElementalApplication auraElement, final ElementalApplication triggeringElement) {
		final Set<LivingEntity> contributors = new LinkedHashSet<>();

		if (origin != null)
			contributors.add(origin);

		ClassInstanceUtil.ifPresentMapped(auraElement, ElementalApplication::getContributors, contributors::addAll);
		ClassInstanceUtil.ifPresentMapped(triggeringElement, ElementalApplication::getContributors, contributors::addAll);

		return contributors;
	}

	/**
	 * The function to execute after the Elemental Reaction has been triggered, executed after both
	 * elements have reacted and have been reduced.
	 *
	 * @param target The {@code LivingEntity} this Elemental Reaction was triggered on.
	 * @param auraElement The aura element that triggered this reaction.
	 * @param triggeringElement The triggering element that reacted with the aura element.
	 * @param reducedGauge The gauge units reduced from both Elements.
	 * @param origin The {@code LivingEntity} that triggered this Elemental Reaction.
	 */
	protected abstract void onReaction(LivingEntity target, ElementalApplication auraElement, ElementalApplication triggeringElement, double reducedGauge, @Nullable LivingEntity origin);

	protected final void displayReaction(LivingEntity target) {
		if (target.getEntityWorld().isClient()) return;

		final Vec3d pos = TextHelper.getRandomTextPosFor(target);
		final ShowElementalReactionS2CPayload packet = new ShowElementalReactionS2CPayload(pos, this);

		if (target instanceof final ServerPlayerEntity serverPlayer) ServerPlayNetworking.send(serverPlayer, packet);

		for (final ServerPlayerEntity otherPlayer : PlayerLookup.tracking(target)) {
			if (otherPlayer.getId() == target.getId()) continue;

			ServerPlayNetworking.send(otherPlayer, packet);
		}
	}

	public static final class Settings {
		private final Identifier id;
		private final @Nullable Text text;
		private Optional<Type> type = Optional.empty();
		private Optional<Double> reactionConsumption = Optional.empty();
		private Optional<ReactionCoefficientProvider> reactionCoefficient = Optional.empty();
		private Optional<ReactionElement> auraElement = Optional.empty();
		private Optional<ReactionElement> triggeringElement = Optional.empty();
		private Optional<Set<RegistryEntry<EntityAttribute>>> reactionBonusAttributes = Optional.empty();
		private Optional<Integer> priority = Optional.empty();
		private Optional<Boolean> reversible = Optional.empty();
		private Optional<Boolean> applyResultAsAura = Optional.empty();
		private Optional<Boolean> endsReactionTrigger = Optional.empty();
		private Optional<Boolean> preventsPriorityUpgrade = Optional.empty();
		private Optional<Boolean> allowDoubleAura = Optional.empty();
		private Optional<ElementalReaction> reactionKey = Optional.empty();
		private Optional<Set<Identifier>> preventsReactionsAfter = Optional.empty();
		private Optional<List<Element>> reactionDisplayOrder = Optional.empty();
		private Optional<ReactionPredicate> condition = Optional.empty();

		/**
		 * @deprecated `name` has been removed. Use the new constructor.
		 */
		@Deprecated(forRemoval = true)
		public Settings(String name, Identifier id, @Nullable Text text) {
			this(id, text);
		}

		public Settings(Identifier id, @Nullable Text text) {
			this.id = id;
			this.text = text;
		}

		/**
		 * Sets the type of the Elemental Reaction.
		 *
		 * <p>This is an enum that dictates how the Elemental Mastery attribute will affect the
		 * reaction.
		 *
		 * @param type The type of the Elemental Reaction.
		 */
		public Settings type(ElementalReaction.Type type) {
			if (this.type.isEmpty())
				this.type = Optional.of(type);

			return this;
		}

		/**
		 * Sets the gauge consumption of the Elemental Reaction.
		 *
		 * <p>This is a multiplier that dictates how many gauge units are consumed from both the
		 * aura and triggering elements.
		 *
		 * @param reactionConsumption The gauge consumption of the Elemental Reaction.
		 */
		public Settings reactionConsumption(double reactionConsumption) {
			if (this.reactionConsumption.isEmpty())
				this.reactionConsumption = Optional.of(reactionConsumption);

			return this;
		}

		/**
		 * Sets the reaction coefficient of the Elemental Reaction.
		 *
		 * <p>This is a multiplier that dictates how <i>strong</i> the effects of a reaction are.
		 *
		 * @param reactionCoefficient The reaction coefficient of the Elemental Reaction.
		 */
		public Settings reactionCoefficient(double reactionCoefficient) {
			return this.reactionCoefficient(new ReactionCoefficientProvider(reactionCoefficient));
		}

		/**
		 * Sets the reaction coefficient of the Elemental Reaction.
		 *
		 * <p>This is a multiplier that dictates how <i>strong</i> the effects of a reaction are.
		 *
		 * @param coefficientProvider The reaction coefficient of the Elemental Reaction.
		 */
		public Settings reactionCoefficient(ReactionCoefficientProvider coefficientProvider) {
			if (this.reactionCoefficient.isEmpty())
				this.reactionCoefficient = Optional.of(coefficientProvider);

			return this;
		}

		/**
		 * Sets the aura element of the Elemental Reaction.
		 *
		 * <p>This is the element that <b>must</b> be applied onto the entity in order for the
		 * reaction to be triggered by applying the triggering element onto the entity.
		 *
		 * @param element The aura element of the elemental reaction.
		 */
		public Settings auraElement(Element element) {
			return this.auraElement(element, OptionalInt.empty());
		}

		/**
		 * Sets the aura element of the Elemental Reaction.
		 *
		 * <p>This is the element that <b>must</b> be applied onto the entity in order for the
		 * reaction to be triggered by applying the triggering element onto the entity.
		 *
		 * <p>However, when the elemental reaction is considered "reversible" through
		 * {@link Settings#reversible(boolean) Settings#reversible()}, the aura element may be
		 * considered as the triggering element, and the triggering element may be considered as
		 * the Aura Element.
		 *
		 * @param element The aura element of the elemental reaction.
		 * @param priority The priority of this reaction triggering when {@code element} is the
		 * triggering element, only applied when {@code reversible} is {@code true}. Elemental
		 * priority uses natural ordering, also known as ascending order or "least to greatest".
		 */
		public Settings auraElement(Element element, int priority) {
			return this.auraElement(element, OptionalInt.of(priority));
		}

		private Settings auraElement(Element element, OptionalInt priority) {
			if (this.auraElement.isEmpty())
				this.auraElement = Optional.of(new ReactionElement(element, priority));

			return this;
		}

		public Settings triggeringElement(Element element) {
			return this.triggeringElement(element, OptionalInt.empty());
		}

		/**
		 * Sets the triggering element of the Elemental Reaction.
		 *
		 * <p>This is the element that <b>must</b> be applied onto the entity with the specified
		 * aura element in order for the reaction to be triggered.
		 *
		 * <p>However, when the elemental reaction is considered "reversible" through
		 * {@link Settings#reversible(boolean) Settings#reversible()}, the triggering element may
		 * be considered as the aura element, and the aura element may be considered as the
		 * triggering element.
		 *
		 * @param element The triggering element of the elemental reaction.
		 * @param priority The priority of this reaction triggering when {@code element} is the
		 * triggering element. Elemental priority uses natural ordering, also known as ascending
		 * order or "least to greatest".
		 */
		public Settings triggeringElement(Element element, int priority) {
			return this.triggeringElement(element, OptionalInt.of(priority));
		}

		private Settings triggeringElement(Element element, OptionalInt priority) {
			if (this.triggeringElement.isEmpty())
				this.triggeringElement = Optional.of(new ReactionElement(element, priority));

			return this;
		}

		/**
		 * Sets the entity attributes that serve as the DMG Bonus% multipliers of the Elemental
		 * Reaction.
		 *
		 * <p>Note that the attributes <b>must</b> be represented in percent rather than decimal,
		 * i.e. 100% = x1.00, 120% = x1.20.
		 *
		 * @param attributes The entity attributes that serve as the DMG Bonus% multipliers of the
		 * elemental reaction.
		 */
		@SafeVarargs
		public final Settings reactionBonusAttributes(RegistryEntry<EntityAttribute>... attributes) {
			if (this.reactionBonusAttributes.isEmpty())
				this.reactionBonusAttributes = Optional.of(Set.of(attributes));

			return this;
		}

		/**
		 * Sets the key of this reaction.
		 *
		 * <p>Reactions are grouped under the same key: if a reaction with a specified key
		 * {@code k} is triggered, all other reactions with the same key cannot be triggered.
		 *
		 * <p>When unspecified, the key will be the instance of the elemental reaction itself.
		 *
		 * @param key The key for this elemental reaction.
		 */
		public Settings reactionKey(ElementalReaction key) {
			if (this.reactionKey.isEmpty())
				this.reactionKey = Optional.of(key);

			return this;
		}

		/**
		 * Sets the priority of this elemental reaction.
		 *
		 * <p>This is a separate priority from elemental priority, and is <b>only</b> applied when
		 * two elemental reactions have the same elemental priority.
		 *
		 * <p>This setting has a default value of {@code 0}, which applies to most elemental
		 * reactions. Reaction priority uses reverse ordering, also known as descending order or
		 * "greatest to least".
		 *
		 * @param priority The priority of this elemental reaction against other reactions with the
		 * same elemental priority.
		 */
		public Settings reactionPriority(int priority) {
			if (this.priority.isEmpty())
				this.priority = Optional.of(priority);

			return this;
		}

		/**
		 * Sets the display order when this reaction is displayed.
		 *
		 * <p>This <b>must</b> contain <b>only</b> the Aura and Triggering element, as an
		 * {@code IllegalArgumentException} will be thrown when a different unexpected
		 * {@code Element} is added instead.
		 *
		 * @param displayOrder The order of the elements when this reaction is displayed.
		 */
		public Settings reactionDisplayOrder(Element... displayOrder) {
			if (this.reactionDisplayOrder.isPresent())
				return this;

			final Set<Element> onlyElements = new HashSet<>();
			final Consumer<ReactionElement> add = Consumers.map(ReactionElement::element, onlyElements::add);

			this.auraElement.ifPresent(add);
			this.triggeringElement.ifPresent(add);

			if (onlyElements.isEmpty())
				throw new IllegalStateException("No aura or triggering element can be displayed!");

			final String invalidElements = Stream.of(displayOrder)
				.filter(Predicate.not(onlyElements::contains))
				.map(Element::toString)
				.collect(Collectors.joining(", "));

			if (!invalidElements.isBlank())
				throw new IllegalArgumentException("The elements: " + invalidElements + " are not permitted as part of the reaction display order!");

			this.reactionDisplayOrder = Optional.of(List.of(displayOrder));

			return this;
		}

		/**
		 * Sets the Elemental Reaction as reversible.
		 *
		 * <p>For reversible reactions, the <b>Triggering Element</b> can be considered as an
		 * <b>Aura Element</b>.
		 */
		public Settings reversible() {
			return this.reversible(true);
		}

		/**
		 * Sets whether or not the Elemental Reaction is reversible.
		 *
		 * <p>When this is {@code true}, the <b>Triggering Element</b> can be considered as an
		 * <b>Aura Element</b>.
		 *
		 * @param reversible Whether the Elemental Reaction is reversible.
		 */
		public Settings reversible(boolean reversible) {
			if (this.reversible.isEmpty())
				this.reversible = Optional.of(reversible);

			return this;
		}

		/**
		 * Sets that the triggering element can be applied as an aura after all reactions have been
		 * triggered.
		 *
		 * <p>Once all possible Elemental Reactions have been triggered, the triggering element may
		 * have some Gauge Units left. This setting allows for the remaining Gauge Units to be
		 * applied as an Elemental Aura.
		 *
		 * <p>If multiple Elemental Reactions are triggered, all triggered Elemental Reactions must
		 * have this setting set to {@code true} for the Gauge Units from the triggering element to
		 * be applied as an Elemental Aura.
		 *
		 * <p>Do note that this setting will not affect Elemental Applications with {@link Type#DURATION},
		 * as those are always applied as an Aura Element after possible reactions.
		 */
		public Settings applyResultAsAura() {
			return this.applyResultAsAura(true);
		}

		/**
		 * Sets whether the triggering element can be applied as an aura after all reactions have
		 * been triggered.
		 *
		 * <p>Once all possible Elemental Reactions have been triggered, the triggering element may
		 * have some Gauge Units left. This setting allows for the remaining Gauge Units to be
		 * applied as an Elemental Aura.
		 *
		 * <p>If multiple Elemental Reactions are triggered, all triggered Elemental Reactions must
		 * have this setting set to {@code true} for the Gauge Units from the triggering element to
		 * be applied as an Elemental Aura.
		 *
		 * <p>Do note that this setting will not affect Elemental Applications with {@link Type#DURATION},
		 * as those are always applied as an Aura Element after possible reactions.
		 *
		 * @param applyResultAsAura Whether the remaining Gauge Units from the triggering
		 * element are applied as an Elemental Aura.
		 */
		public Settings applyResultAsAura(boolean applyResultAsAura) {
			if (this.applyResultAsAura.isEmpty())
				this.applyResultAsAura = Optional.of(applyResultAsAura);

			return this;
		}

		/**
		 * Sets that triggering this reaction should prevent other reactions from triggering
		 * after.
		 *
		 * <p>Once a reaction is triggered, an attempt to trigger another is made. This will
		 * prevent any other reaction to be triggered after triggering this reaction.
		 */
		public Settings endsReactionTrigger() {
			return this.endsReactionTrigger(true);
		}

		/**
		 * Sets whether triggering this reaction should prevent other reactions from triggering
		 * after.
		 *
		 * <p>Once a reaction is triggered, an attempt to trigger another is made. This setting
		 * controls whether other reactions are to be triggered after triggering this reaction.
		 *
		 * @param endsReactionTrigger Whether reactions can be triggered after this reaction.
		 */
		public Settings endsReactionTrigger(boolean endsReactionTrigger) {
			if (this.endsReactionTrigger.isEmpty())
				this.endsReactionTrigger = Optional.of(endsReactionTrigger);

			return this;
		}

		/**
		 * Sets that this reaction prevents the element priority upgrade.
		 *
		 * <p>Once a reaction is triggered, an attempt to trigger another is made. If no reactions
		 * were found, an attempt to upgrade the "element priority" is done. This setting denies
		 * that attempt after triggering this reaction.
		 *
		 * <p>However, the attempt to upgrade the priority will only be denied <b>once</b> after
		 * this reaction. Succeeding reactions <b>must</b> also have this property enabled in order
		 * for the upgrade to be <i>fully</i> denied.
		 */
		public Settings preventsPriorityUpgrade() {
			return this.preventsPriorityUpgrade(true);
		}

		/**
		 * Sets whether this reaction prevents the element priority upgrade.
		 *
		 * <p>Once a reaction is triggered, an attempt to trigger another is made. If no reactions
		 * were found, an attempt to upgrade the "element priority" is done. This setting denies
		 * that attempt after triggering this reaction.
		 *
		 * <p>However, the attempt to upgrade the priority will only be denied <b>once</b> after
		 * this reaction. Succeeding reactions <b>must</b> also have this property enabled in order
		 * for the upgrade to be <i>fully</i> denied.
		 *
		 * @param preventsPriorityUpgrade Whether the element priority can be upgraded after
		 * this reaction.
		 */
		public Settings preventsPriorityUpgrade(boolean preventsPriorityUpgrade) {
			if (this.preventsPriorityUpgrade.isEmpty())
				this.preventsPriorityUpgrade = Optional.of(preventsPriorityUpgrade);

			return this;
		}

		/**
		 * Sets that this reaction allows a double aura.
		 *
		 * <p>When triggering an elemental reaction, one element must be an aura element, and the
		 * other element must be a non-aura element. This setting allows both elements to be aura
		 * elements.
		 */
		public Settings allowDoubleAura() {
			return this.allowDoubleAura(true);
		}

		/**
		 * Sets whether this reaction allows a double aura.
		 *
		 * <p>When triggering an elemental reaction, one element must be an aura element, and the
		 * other element must be a non-aura element. This setting allows both elements to be aura
		 * elements.
		 *
		 * @param allowDoubleAura Whether the reaction can be triggered by two aura elements.
		 */
		public Settings allowDoubleAura(boolean allowDoubleAura) {
			if (this.allowDoubleAura.isEmpty())
				this.allowDoubleAura = Optional.of(allowDoubleAura);

			return this;
		}

		/**
		 * Sets the other reactions that cannot be triggered <b>directly after</b> this reaction.
		 *
		 * <p>This setting denies the specified reactions from triggering <b>directly after</b>
		 * this reaction.
		 *
		 * @param reactions The reactions to prevent from triggering <b>directly after</b> this reaction.
		 */
		public Settings preventsReactionsAfter(Identifier ...reactions) {
			if (this.preventsReactionsAfter.isEmpty())
				this.preventsReactionsAfter = Optional.of(Set.of(reactions));

			return this;
		}

		/**
		 * Sets the extra condition required for this reaction to be triggered.
		 *
		 * @param condition The extra condition for this elemental reaction.
		 */
		public Settings condition(ReactionPredicate condition) {
			if (this.condition.isEmpty())
				this.condition = Optional.of(condition);

			return this;
		}

		public Element getAuraElement() {
			return this.auraElement.get().element();
		}

		public Element getTriggeringElement() {
			return this.triggeringElement.get().element();
		}
	}

	public static record SpecialReactionStrengthContext(float strength, boolean isCrit) implements Comparable<SpecialReactionStrengthContext> {
		SpecialReactionStrengthContext(double strength, boolean isCrit) {
			this((float) strength, isCrit);
		}

		public SpecialReactionStrengthContext applyMultiplier(double multiplier) {
			return new SpecialReactionStrengthContext(this.strength * multiplier, isCrit);
		}

		@Override
		public int compareTo(SpecialReactionStrengthContext o) {
			return Float.compare(this.strength, o.strength);
		}
	}

	protected static class ReactionCoefficientProvider {
		private final double base;
		private final @Nullable BiFunction<World, Entity, Double> customProvider;

		protected ReactionCoefficientProvider(double base) {
			this(base, null);
		}

		protected ReactionCoefficientProvider(double base, @Nullable BiFunction<World, Entity, Double> customProvider) {
			this.base = base;
			this.customProvider = customProvider;
		}

		/**
		 * Gets the reaction coefficient.
		 *
		 * <p>If {@code world} and {@code origin} are both supplied, gets the custom reaction
		 * coefficient, whose value may vary.
		 *
		 * <p>Otherwise, gets the base reaction coefficient, which is the "standard" reaction
		 * coefficient of the elemental reaction.
		 *
		 * @param world The world this elemental reaction is triggered in.
		 * @param origin The origin of this elemental reaction.
		 * @return
		 */
		public double get(@Nullable World world, @Nullable Entity origin) {
			return this.customProvider != null && (world == null || origin == null)
				? this.customProvider.apply(world, origin)
				: this.base;
		}
	}

	protected static record ReactionElement(Element element, OptionalInt priority) {
		ReactionElement(Element element) {
			this(element, OptionalInt.empty());
		}

		int getElementPriority(ElementComponent component) {
			return this.element
				.getPriorityFunction()
				.getPriority(component.getElementalApplication(this.element));
		}
	}

	protected static enum Type {
		TRANSFORMATIVE(16, 2000),
		AMPLIFYING(2.78, 1400),
		ADDITIVE(5, 1200),
		SPECIAL(6, 2000),
		SHIELD(4.44, 1400);

		private final double scale;
		private final double halfMax;

		private Type(double scale, double halfMax) {
			this.scale = scale;
			this.halfMax = halfMax;
		}

		public double getElementalMasteryBonus(@Nullable Entity entity) {
			return entity instanceof final LivingEntity livingEntity
				? this.getElementalMasteryBonus(livingEntity.getAttributeValue(SevenElementsAttributes.ELEMENTAL_MASTERY))
				: 0;
		}

		public double getElementalMasteryBonus(double elementalMastery) {
			return this.getElementalMasteryBonus((int) Math.floor(elementalMastery));
		}

		public double getElementalMasteryBonus(int elementalMastery) {
			return scale * (elementalMastery / (elementalMastery + this.halfMax));
		}
	}

	protected static final class ReactionPredicates {
		@SafeVarargs
		public static final ReactionPredicate and(ReactionPredicate... predicates) {
			return (a, b) -> Stream.of(predicates).allMatch(predicate -> predicate.test(a, b));
		}

		@SafeVarargs
		public static final ReactionPredicate or(ReactionPredicate... predicates) {
			return (a, b) -> Stream.of(predicates).anyMatch(predicate -> predicate.test(a, b));
		}

		public static final ReactionPredicate not(ReactionPredicate predicate) {
			return (a, b) -> !predicate.test(a, b);
		}

		public static final ReactionPredicate andOfBoth(Predicate<ElementalApplication> predicate) {
			return (a, b) -> predicate.test(a) && predicate.test(b);
		}

		public static final ReactionPredicate anyOfBoth(Predicate<ElementalApplication> predicate) {
			return (a, b) -> predicate.test(a) || predicate.test(b);
		}

		public static final ReactionPredicate hasAttribute(ElementalAttribute attribute) {
			return ReactionPredicates.anyOfBoth(application -> application != null && application.hasAttribute(attribute));
		}
	}

	protected static record ApplicationContext(@Nullable ElementalApplication auraElement, @NotNull ElementalApplication triggeringElement) {
		public static ApplicationContext fromElements(ElementComponent component, @Nullable ReactionElement auraElement, @NotNull ReactionElement triggeringElement) {
			return ApplicationContext.fromElements(
				component,
				ClassInstanceUtil.mapOrNull(auraElement, ReactionElement::element),
				triggeringElement.element
			);
		}

		public static ApplicationContext fromElements(ElementComponent component, @Nullable Element auraElement, @NotNull Element triggeringElement) {
			return new ApplicationContext(
				ClassInstanceUtil.mapOrNull(auraElement, component::getElementalApplication),
				component.getElementalApplication(triggeringElement)
			);
		}

		public static ApplicationContext withDefaulted(ElementComponent component, @Nullable ReactionElement auraElement, @NotNull ReactionElement triggeringElement) {
			return ApplicationContext.withDefaulted(
				component,
				ClassInstanceUtil.mapOrNull(auraElement, ReactionElement::element),
				triggeringElement.element
			);
		}

		public static ApplicationContext withDefaulted(ElementComponent component, @Nullable Element auraElement, @NotNull Element triggeringElement) {
			return new ApplicationContext(
				ClassInstanceUtil.mapOrNull(auraElement, component::getElementalApplication),
				ClassInstanceUtil.computeIfAbsent(
					component.getElementalApplication(triggeringElement),
					() -> ElementalApplication.create(component.getOwner(), triggeringElement, 0.0)
				)
			);
		}
	}

	public interface ReactionPredicate {
		public boolean test(ElementalApplication aura, ElementalApplication trigger);
	}

	public static final class AoEContext<E extends Entity> implements Iterable<E> {
		private final Class<E> entityClass;
		private Vec3d pos;
		private World world;
		private OptionalDouble radius;
		private final List<Predicate<? super E>> filters;
		private @Nullable Entity origin;
		private final Set<Entity> ignored;
		private boolean considerTeammates;
		private final List<Comparator<? super E>> comparators;
		private boolean onlyValid = false;

		private AoEContext(final Class<E> entityClass) {
			this.entityClass = entityClass;
			this.filters = new ObjectArrayList<>();
			this.ignored = new ObjectOpenHashSet<>();
			this.comparators = new ObjectArrayList<>();
		}

		public static AoEContext<Entity> create() {
			return new AoEContext<>(Entity.class);
		}

		public static <E extends Entity> AoEContext<E> of(Class<E> entityClass) {
			return new AoEContext<>(entityClass);
		}

		public final AoEContext<E> at(Entity target) {
			this.pos = target.getLerpedPos(1f);
			this.world = target.getEntityWorld();

			return this;
		}

		public final AoEContext<E> at(Vec3d pos) {
			this.pos = pos;

			return this;
		}

		public final AoEContext<E> world(World world) {
			this.world = world;

			return this;
		}

		public final AoEContext<E> radius(double radius) {
			this.radius = OptionalDouble.of(radius);

			return this;
		}

		public final AoEContext<E> filter(Predicate<? super E> filter) {
			this.filters.add(filter);

			return this;
		}

		@SafeVarargs
		public final AoEContext<E> filters(Predicate<? super E>... filters) {
			this.filters.addAll(List.of(filters));

			return this;
		}

		public final AoEContext<E> ignored(@Nullable Entity origin) {
			return this.ignored(origin, List.of());
		}

		public final AoEContext<E> ignored(@Nullable Entity origin, Collection<? extends Entity> ignored) {
			return this.ignored(origin, ignored, true);
		}

		public final AoEContext<E> ignored(@Nullable Entity origin, Collection<? extends Entity> ignored, boolean considerTeammates) {
			this.origin = origin;
			this.ignored.addAll(ignored);
			this.considerTeammates = considerTeammates;

			if (this.origin != null)
				this.ignored.add(this.origin);

			return this;
		}

		@SafeVarargs
		public final AoEContext<E> prioritize(Comparator<? super E>... comparators) {
			this.comparators.addAll(List.of(comparators));

			return this;
		}

		@SafeVarargs
		public final AoEContext<E> of(Entity target, double radius, Predicate<? super E>... filters) {
			this.at(target);
			this.radius = OptionalDouble.of(radius);
			return this.filters(filters);
		}

		@SafeVarargs
		public final AoEContext<E> of(Vec3d pos, World world, double radius, Predicate<? super E>... filters) {
			this.pos = pos;
			this.world = world;
			this.radius = OptionalDouble.of(radius);
			return this.filters(filters);
		}

		public final AoEContext<E> onlyValid() {
			return this.onlyValid(true);
		}

		public final AoEContext<E> onlyValid(boolean onlyValid) {
			this.onlyValid = onlyValid;

			return this;
		}

		public Stream<E> stream() {
			Objects.requireNonNull(this.pos);
			Objects.requireNonNull(this.world);
			Objects.requireNonNull(this.radius);

			final double radius = this.radius.orElseThrow(IllegalStateException::new);

			return world
				.getNonSpectatingEntities(entityClass, Box.of(pos, radius * 2, radius * 2, radius * 2))
				.stream()
				.distinct()
				.filter(
					entity ->
						entity != this.origin
						&& entity.squaredDistanceTo(pos) <= radius * radius
						&& this.filters.stream().allMatch(Predicates.with(Predicate::test, entity))
						&& (!this.onlyValid || ElementalReaction.isValidTarget(entity))
				)
				.sorted(this.comparator());
		}

		@Override
		public Iterator<E> iterator() {
			return this.stream().iterator();
		}

		public List<E> get() {
			return this.stream().collect(Collectors.toCollection(ArrayList::new));
		}

		private Comparator<E> comparator() {
			final Comparator<E> baseComparator = Comparator
				.<E>comparingInt(e -> this.toInt(!this.ignored.contains(e)))
				.thenComparingInt(e -> this.toInt(this.considerTeammates && this.ignored.stream().noneMatch(e2 -> e2.isTeammate(e))));

			return this.comparators
				.stream()
				.reduce(baseComparator, (bc, c) -> bc.thenComparing(c.reversed()), Comparator::thenComparing)
				.reversed();
		}

		private int toInt(boolean b) {
			return b ? 1 : 0;
		}
	}

	static {
		RegistryEntryAddedCallback
			.event(SevenElementsRegistries.ELEMENTAL_REACTION)
			.register(ElementalReaction::onRegistryEntryAdd);
	}
}
