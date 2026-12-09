package io.github.xrickastley.sevenelements.component.cca;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementHolder;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.base.TickingElementalReaction;
import io.github.xrickastley.sevenelements.events.ElementEvents;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;
import io.github.xrickastley.sevenelements.factory.SevenElementsSoundEvents;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.util.Array;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataSerializer;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;
import io.github.xrickastley.sevenelements.util.serialization.OpsContext;
import io.github.xrickastley.sevenelements.util.serialization.Overwritable;
import io.github.xrickastley.sevenelements.util.serialization.SerializationContext;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class ElementComponentImpl implements ElementComponent {
	static final Set<Class<LivingEntity>> DENIED_ENTITIES = new HashSet<>();

	private final LivingEntity owner;
	private final Map<Element, ElementHolder> elementHolders;
	private final Map<Identifier, Integer> mechanicPityHolder;
	private final Map<Identifier, TickedReactionData> tickedReactionData;
	private final FreezeDecayHandler freezeDecayHandler;
	private final VerdantDew verdantDew;
	@Nullable LastReaction lastReaction = null;
	@Nullable CrystallizeShield crystallizeShield = null;
	Map<ElementalReaction, ElementalReaction> triggeredReactions = null;

	public ElementComponentImpl(LivingEntity owner) {
		this.owner = owner;
		this.elementHolders = new ConcurrentHashMap<>();
		this.mechanicPityHolder = new ConcurrentHashMap<>();
		this.tickedReactionData = new ConcurrentHashMap<>();
		this.verdantDew = new VerdantDew();
		this.freezeDecayHandler = new FreezeDecayHandler();

		for (final Element element : Element.values())
			elementHolders.put(element, ElementHolder.of(owner, element));
	}

	@ApiStatus.Internal
	public static <T extends LivingEntity> boolean canApplyElement(Class<T> entityClass) {
		return ElementComponentImpl.DENIED_ENTITIES
			.stream()
			.noneMatch(c -> c.isAssignableFrom(entityClass));
	}

	@Override
	public TickedReactionData.View getTickedReactionData(ElementalReaction reaction) {
		if (!(reaction instanceof final TickingElementalReaction tickingReaction))
			throw new IllegalArgumentException("The provided reaction must be an instance of TickingElementalReaction!");

		final TickedReactionData data = this.tickedReactionData.computeIfAbsent(tickingReaction.getDataKey(), r -> TickedReactionData.empty());

		return new TickedReactionData.View(data, tickingReaction, this);
	}

	@Override
	public VerdantDew getVerdantDew() {
		return this.verdantDew;
	}

	@Override
	public double getFreezeDecayTimeModifier() {
		return this.freezeDecayHandler.getDecayTimeModifier();
	}

	@Override
	public void setCrystallizeShield(Element element, double amount) {
		this.crystallizeShield = new CrystallizeShield(element, amount, this.owner.getWorld().getTime());

		ElementComponent.sync(owner);
	}

	@Override
	public @Nullable CrystallizeShield.View getCrystallizeShield() {
		return ClassInstanceUtil.mapOrNull(this.crystallizeShield, CrystallizeShield.View::new);
	}

	@Override
	public float reduceCrystallizeShield(DamageSource source, float amount) {
		if (this.crystallizeShield == null) return 0;

		final ElementalDamageSource eds = JavaScriptUtil.nullishCoalesing(
			ClassInstanceUtil.castOrNull(source, ElementalDamageSource.class),
			ElementalDamageSource.of(source)
		);

		final float reduced = this.crystallizeShield.reduce(this, eds, amount);

		if (this.crystallizeShield == null || this.crystallizeShield.isEmpty()) {
			this.owner.getWorld()
				.playSound(null, this.owner.getBlockPos(), SevenElementsSoundEvents.CRYSTALLIZE_SHIELD_BREAK, SoundCategory.PLAYERS, 1.0f, 1.0f);
		}

		return reduced;
	}

	@Override
	public boolean reducedCrystallizeShield() {
		return this.crystallizeShield != null
			&& this.crystallizeShield.reducedAt() == this.owner.getWorld().getTime();
	}

	@Override
	public LivingEntity getOwner() {
		return this.owner;
	}

	@Override
	public ElementHolder getElementHolder(Element element) {
		return this.elementHolders.computeIfAbsent(element, e -> ElementHolder.of(owner, e));
	}

	@Override
	public @Nullable LastReaction getLastReaction() {
		return this.lastReaction;
	}

	@ApiStatus.Internal
	public void setLastReaction(ElementalReaction reaction) {
		this.lastReaction = new LastReaction(reaction, this.owner.getWorld().getTime());
	}

	@Override
	public boolean canApplyElement(Element element, InternalCooldownContext icdContext, boolean handleICD) {
		if (element.bypassesInternalCooldown() || !icdContext.hasInternalCooldown()) return true;

		return this.getElementHolder(element).canApplyElement(element, icdContext, true)
			&& ElementComponentImpl.DENIED_ENTITIES.stream().noneMatch(c -> c.isInstance(owner));
	}

	@Override
	public List<ElementalReaction> addElementalApplication(ElementalApplication application, InternalCooldownContext icdContext) {
		// Only do this on the server || Only do this when doElements is true.
		if (!(application.getOwner().getWorld() instanceof final ServerWorld world)
			|| !world.getGameRules().getBoolean(SevenElementsGameRules.DO_ELEMENTS)) return Collections.emptyList();

		// The elemental application is empty (excludes Physical).
		if (application.getElement() != Element.PHYSICAL && application.isEmpty()) return Collections.emptyList();

		application.addContributor(icdContext.getOrigin());

		// The Element is still in ICD.
		if (!this.canApplyElement(application.getElement(), icdContext, true))
			application.clearGauge();

		final Set<ElementalReaction> triggeredReactions = this.triggerReactions(application, icdContext.getOrigin());

		ElementComponent.sync(owner);

		return List.copyOf(triggeredReactions);
	}

	@Override
	public boolean addElementalApplicationDirect(ElementalApplication application) {
		application = application.asAuraElement();

		if (
			!(application.getOwner().getWorld() instanceof final ServerWorld world)
			|| !world.getGameRules().getBoolean(SevenElementsGameRules.DO_ELEMENTS)
			|| application.isEmpty()
		) return false;

		final ElementHolder holder = this.getElementHolder(application.getElement());

		if (holder.hasApplication())
			holder.get().reapply(application);
		else
			holder.set(application);

		return true;
	}

	@Override
	public Array<ElementalApplication> getAppliedElements() {
		return new Array<>(
			elementHolders
				.values()
				.stream()
				.map(ElementHolder::get)
				.filter(application -> application != null && !application.isEmpty())
		);
	}

	@Override
	public List<ElementalReaction> applyFromDamageSource(ElementalDamageSource source) {
		return this.addElementalApplication(source.getElementalApplication().build(this.owner), source.getInternalCooldown());
	}

	@Override
	public void writeToNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registry) {
		final DataWriteView writeView = new DataSerializer<>(tag, SerializationContext.NBT)
			.addOpsContext(OpsContext.REGISTRY, registry)
			.addOpsContext(OpsContext.WORLD, this.owner.getWorld())
			.writer();

		writeView.put("AppliedElements", this.getAppliedElements(), Codec.list(ElementalApplication.CODEC));
		writeView.put("TickedReactionData", this.tickedReactionData, CustomCodecs.TICKED_REACTION_DATA);
		writeView.put("FreezeDecay", this.freezeDecayHandler, FreezeDecayHandler.CODEC);
		writeView.putNullable("LastReaction", this.lastReaction, LastReaction.CODEC);
		writeView.putNullable("CrystallizeShield", crystallizeShield, CrystallizeShield.CODEC);
		writeView.put("PityHolders", this.mechanicPityHolder, CustomCodecs.MECHANIC_PITY_HOLDER);
		writeView.put("VerdantDew", this.verdantDew, VerdantDew.CODEC);
	}

	@Override
	public void readFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registry) {
		final DataReadView readView = new DataSerializer<>(tag, SerializationContext.NBT)
			.addOpsContext(OpsContext.REGISTRY, registry)
			.addOpsContext(OpsContext.WORLD, this.owner.getWorld())
			.reader();

		final List<ElementalApplication> applications = readView.get("AppliedElements", ElementalApplication.Partial.LIST_CODEC)
			.stream()
			.map(Functions.with(ElementalApplication.Partial::create, this.owner))
			.collect(Collectors.toCollection(ObjectArrayList::new));

		final Set<Element> currentElements = this.elementHolders
			.values()
			.stream()
			.filter(ElementHolder::hasApplication)
			.map(ElementHolder::getElement)
			.collect(Collectors.toCollection(HashSet::new));

		final Set<Element> newElements = new HashSet<>();

		for (final ElementalApplication application : applications) {
			this.getElementHolder(application.getElement())
				.updateFromData(application);

			newElements.add(application.getElement());
		}

		Sets.difference(currentElements, newElements)
			.stream()
			.forEach(element -> this.getElementHolder(element).set(null));

		readView.overwrite("TickedReactionData", CustomCodecs.TICKED_REACTION_DATA, this.tickedReactionData);
		readView.overwrite("FreezeDecay", FreezeDecayHandler.CODEC, this.freezeDecayHandler);
		this.lastReaction = readView.getNullable("LastReaction", LastReaction.CODEC);
		this.crystallizeShield = readView.getNullable("CrystallizeShield", CrystallizeShield.CODEC);
		readView.overwrite("PityHolders", CustomCodecs.MECHANIC_PITY_HOLDER, this.mechanicPityHolder);
		readView.overwrite("VerdantDew", VerdantDew.CODEC, this.verdantDew);
 	}

	@Override
	public void tick() {
		TickingElementalReaction.tickAllFor(this.owner);

		this.elementHolders
			.values()
			.forEach(ElementHolder::tick);

		this.removeConsumedElements();

		if (this.crystallizeShield != null)
			crystallizeShield.tick(this);

		this.freezeDecayHandler.tick(this);
		this.verdantDew.tick(this);
	}

	private void removeConsumedElements() {
		final boolean hasRemovedElements = elementHolders
			.values()
			.stream()
			.anyMatch(ElementHolder::hasEmptyApplication);

		if (hasRemovedElements)
			ElementComponent.sync(owner);
	}

	@Override
	public Optional<Integer> getHighestElementPriority() {
		return this
			.getAppliedElements()
			.stream()
			// element with highest priority is the minimum element (first)
			.min(Element.PriorityFunction.createComparator())
			.map(ElementalApplication::getElementPriority);
	}

	@Override
	public Array<ElementalApplication> getPrioritizedElements() {
		final Optional<Integer> priority = this.getHighestElementPriority();

		return priority
			.map(integer -> new Array<>(
				this.getAppliedElements()
					.filter(application -> !application.isEmpty() && application.getElementPriority() == integer)
			))
			.orElseGet(Array::new);
	}

	private Stream<ElementalReaction> getTriggerableReactions(int priority, ElementalApplication triggeringElement) {
		final Array<Element> validElements = this.getPrioritizedElements()
			.map(ElementalApplication::getElement);

		return SevenElementsRegistries.ELEMENTAL_REACTION
			.streamEntries()
			.map(Reference::value)
			.filter(reaction -> reaction.isTriggerable(owner) && reaction.hasAnyElement(validElements) && reaction.getHighestElementPriority(this.owner) >= priority)
			.sorted(ElementalReaction.getComparator(triggeringElement));
	}

	/**
	 * Triggers all possible Elemental Reactions.
	 *
	 * <p>Elemental Reactions adhere to the rules of Element priority, where only triggerable
	 * reactions containing elements with the highest priority are considered.
	 *
	 * <h3>Triggering a Reaction</h3>
	 *
	 * When an element is already applied to this entity and another element is applied, an
	 * Elemental Reaction may be triggered.
	 *
	 * <p>Each registered Elemental Reaction is filtered based on the priorities of the elements
	 * participating in that reaction, where reactions only containing elements with the same
	 * priority are considered.
	 *
	 * <p>After that, the candidate reactions are once again sorted based on the currently applied
	 * element's priority. The reaction with the highest priority for the currently applied
	 * element will be the triggered reaction.
	 *
	 * <h3>Triggering Multiple Reactions</h3>
	 *
	 * After a reaction is triggered, an attempt to find another reaction that can be triggered is
	 * made. If a triggerable reaction is found, it is then triggered and the cycle repeats.
	 *
	 * <h3>Priority Upgrade</h3>
	 *
	 * After a reaction is triggered, an attempt to upgrade the priority is made, so long as the
	 * previous reaction allows it, where the newer priority must be lesser than the previous one.
	 *
	 * <p>This happens before an attempt to find another reaction is made.
	 *
	 * <h3>Applying as an Aura Element</h3>
	 *
	 * Normally, the triggering element is removed when at least one reaction has been triggered.
	 * However, the triggering element can be applied as an aura element afterward if all
	 * participating reactions have {@link ElementalReaction#shouldApplyResultAsAura() ElementalReaction#shouldApplyResultAsAura}
	 * enabled.
	 *
	 * @param application The {@link ElementalApplication} to apply to this entity.
	 * @param origin The origin of the {@link ElementalApplication}.
	 */
	private Set<ElementalReaction> triggerReactions(ElementalApplication application, @Nullable LivingEntity origin) {
		Optional<Integer> optionalPriority = this.getHighestElementPriority();
		final ElementHolder holder = this.getElementHolder(application.getElement());

		if (application.getElement() == Element.PHYSICAL)
			optionalPriority = Optional.of(Element.PHYSICAL.getPriorityFunction().getPriority(application));

		// No element (no priority = no element)? Apply it as an Elemental Aura.
		if (optionalPriority.isEmpty()) {
			if (holder.getElement().canBeAura())
				holder.set(application.asAuraElement());

			return Collections.emptySet();
		}

		int priority = optionalPriority.get();

		holder.setTemporary(application);

		Optional<ElementalReaction> optional = this
			.getTriggerableReactions(priority, application)
			.filter(r -> this.triggeredReactions == null || !this.triggeredReactions.containsKey(r.getReactionKey()))
			.findFirst();

		boolean applyElementAsAura = true;
		boolean setTriggeredReactions = false;

		if (this.triggeredReactions == null) {
			this.triggeredReactions = new LinkedHashMap<>();
			setTriggeredReactions = true;
		}

		while (optional.isPresent() && (application.getCurrentGauge() > 0 || optional.get().isTriggerable(owner))) {
			final ElementalReaction reaction = optional.get();

			this.triggeredReactions.put(reaction.getReactionKey(), reaction);

			reaction.trigger(owner, origin);

			applyElementAsAura = applyElementAsAura && reaction.shouldApplyResultAsAura();

			if (reaction.shouldEndReactionTrigger()) break;

			if (!reaction.shouldPreventPriorityUpgrade())
				priority = Math.min(priority, this.getHighestElementPriority().orElse(Integer.MAX_VALUE));

			optional = this
				.getTriggerableReactions(priority, application)
				.filter(r -> !this.triggeredReactions.containsKey(r.getReactionKey()) && !reaction.preventsReaction(r))
				.findFirst();
		}

		final Optional<ElementalReaction> firstReaction = this.triggeredReactions.values().stream().findFirst();

		firstReaction.ifPresent(reaction -> this.lastReaction = new LastReaction(reaction, this.owner.getWorld().getTime()));

		final boolean canBeAura = holder.getElement().canBeAura();
		final boolean hasTriggeredReactions = !this.triggeredReactions.isEmpty();

		if (canBeAura && !application.isEmpty() && (!hasTriggeredReactions || applyElementAsAura)) {
			holder.setOrReapply(application.asAuraElement());
		} else {
			holder.setTemporary(null);
		}

		final Set<ElementalReaction> triggeredReactions = new LinkedHashSet<>(this.triggeredReactions.values());

		if (setTriggeredReactions)
			this.triggeredReactions = null;

		return triggeredReactions;
	}



	@ApiStatus.Internal
	public void resetPityCounter(Identifier id) {
		this.mechanicPityHolder.remove(id);
	}

	@ApiStatus.Internal
	public void incrementPityCounter(Identifier id) {
		this.incrementPityCounter(id, 1);
	}

	@ApiStatus.Internal
	public void incrementPityCounter(Identifier id, int increment) {
		this.mechanicPityHolder.merge(id, increment, Integer::sum);
	}

	@ApiStatus.Internal
	public double getChanceFromPityCounter(Identifier id, double baseChance, int pityStart, double chancePerPity) {
		final int pity = this.mechanicPityHolder.getOrDefault(id, 0);

		return baseChance + Math.max(pity - pityStart, 0) * chancePerPity;
	}



	private static final class CustomCodecs {
		private static final Codec<Map<Identifier, Integer>> MECHANIC_PITY_HOLDER = Codec.unboundedMap(Identifier.CODEC, Codec.INT);

		private static final Codec<Map<Identifier, TickedReactionData>> TICKED_REACTION_DATA = Codec.unboundedMap(Identifier.CODEC, TickedReactionData.CODEC);
	}

	private static final class FreezeDecayHandler implements Overwritable<FreezeDecayHandler> {
		private static final Codec<FreezeDecayHandler> BACKWARDS_COMPATIBLE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BOOL.fieldOf("FreezeReapplied").forGetter(handler -> handler.isFreezeReapplied),
			Codec.LONG.fieldOf("FreezeReappliedAt").forGetter(handler -> handler.freezeReappliedAt),
			Codec.INT.fieldOf("FreezeTicks").forGetter(handler -> handler.freezeTicks),
			Codec.INT.fieldOf("UnfreezeTicks").forGetter(handler -> handler.unfreezeTicks)
		).apply(instance, FreezeDecayHandler::new));

		private static final Codec<FreezeDecayHandler> CODEC = Codec.withAlternative(
			RecordCodecBuilder.create(instance -> instance.group(
				Codec.BOOL.fieldOf("IsFreezeReapplied").forGetter(handler -> handler.isFreezeReapplied),
				Codec.LONG.fieldOf("FreezeReappliedAt").forGetter(handler -> handler.freezeReappliedAt),
				Codec.INT.fieldOf("FreezeTicks").forGetter(handler -> handler.freezeTicks),
				Codec.INT.fieldOf("UnfreezeTicks").forGetter(handler -> handler.unfreezeTicks)
			).apply(instance, FreezeDecayHandler::new)),
			FreezeDecayHandler.BACKWARDS_COMPATIBLE_CODEC
		);

		private boolean isFreezeReapplied = false;
		private long freezeReappliedAt;
		private int freezeTicks;
		private int unfreezeTicks;

		private FreezeDecayHandler() {}

		private FreezeDecayHandler(boolean isFreezeReapplied, long freezeReappliedAt, int freezeTicks, int unfreezeTicks) {
			this.isFreezeReapplied = isFreezeReapplied;
			this.freezeReappliedAt = freezeReappliedAt;
			this.freezeTicks = freezeTicks;
			this.unfreezeTicks = unfreezeTicks;
		}

		@Override
		public void overwrite(FreezeDecayHandler instance) {
			this.isFreezeReapplied = instance.isFreezeReapplied;
			this.freezeReappliedAt = instance.freezeReappliedAt;
			this.freezeTicks = instance.freezeTicks;
			this.unfreezeTicks = instance.unfreezeTicks;
		}

		private double getDecayTimeModifier() {
			return Math.max(0, freezeTicks - (2 * unfreezeTicks)) / 20.0;
		}

		private void tick(final ElementComponentImpl component) {
			if (!this.isFreezeReapplied) return;

			if (component.hasElementalApplication(Element.FREEZE)) {
				freezeTicks++;
			} else {
				unfreezeTicks++;
			}

			if (freezeTicks - (2 * unfreezeTicks) > 0) return;
			// do once 0

			this.isFreezeReapplied = false;
			this.freezeReappliedAt = 0;
			this.freezeTicks = 0;
			this.unfreezeTicks = 0;

			ElementComponent.sync(component.owner);
		}

		static {
			ElementEvents.REAPPLIED.register(application -> {
				if (application.isOfElement(Element.FREEZE)) return;

				final ElementComponentImpl component = (ElementComponentImpl) ElementComponent.KEY.get(application.getOwner());

				component.freezeDecayHandler.freezeReappliedAt = component.owner.getWorld().getTime();
				component.freezeDecayHandler.isFreezeReapplied = true;
			});
		}
	}

	static {
		ElementComponent.denyElementsFor(ArmorStandEntity.class);
	}
}
