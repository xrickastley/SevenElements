package io.github.xrickastley.sevenelements.component.cca;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.component.util.SyncAggregator;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementHolder;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.base.TickingElementalReaction;
import io.github.xrickastley.sevenelements.factory.SevenElementsSoundEvents;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.util.Array;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.serialization.Overwritable;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

public sealed interface ElementComponent
	extends AutoSyncedComponent, CommonTickingComponent
	permits ElementComponentImpl
{
	public static final ComponentKey<ElementComponent> KEY = ComponentRegistry.getOrCreate(SevenElements.identifier("elements"), ElementComponent.class);
	public static final Event<ElementalInfusionMethod> INFUSION_METHOD = EventFactory.createArrayBacked(ElementalInfusionMethod.class,
		infusionMethods -> source -> {
			Optional<ElementalDamageSource> result = Optional.empty();

			for (final ElementalInfusionMethod method : infusionMethods) {
				result = method.attemptInfusion(source);

				if (result.isPresent())
					break;
			}

			return result;
		}
	);

	/**
	 * Denies Elemental Applications for the specific entity class.
	 *
	 * <p>The provided entity class, and all its subclasses, cannot have elements applied to them,
	 * either by force or naturally.
	 *
	 * @param entityClass The entity to deny Elemental Applications for.
	 */
	public static <T extends LivingEntity> void denyElementsFor(Class<T> entityClass) {
		ElementComponentImpl.DENIED_ENTITIES.add(ClassInstanceUtil.cast(entityClass));
	}

	public static Identifier addInfusionMethod(Identifier id, ElementalInfusionMethod infusionMethod) {
		ElementComponent.INFUSION_METHOD.register(id, infusionMethod);

		return id;
	}

	public static ElementalDamageSource applyElementalInfusions(DamageSource source) {
		if (source instanceof final ElementalDamageSource eds && (eds.getElementalApplication().getElement() != Element.PHYSICAL || !eds.shouldInfuse())) return eds;

		return ElementComponent.INFUSION_METHOD
			.invoker()
			.attemptInfusion(source)
			.orElse(ElementalDamageSource.of(source));
	}

	public LivingEntity getOwner();

	@ApiStatus.Internal
	public ElementHolder getElementHolder(Element element);

	public @Nullable LastReaction getLastReaction();

	default boolean hasLastReaction() {
		return this.getLastReaction() != null
			&& this.getLastReaction().reaction() != null;
	}

	default boolean hasValidLastReaction() {
		return this.hasLastReaction()
			&& this.getLastReaction().time() + 10 >= this.getOwner().getEntityWorld().getTime();
	}

	public TickedReactionData.View getTickedReactionData(ElementalReaction reaction);

	public VerdantDew getVerdantDew();

	/**
	 * Gets the current decay time modifier for the Freeze aura.
	 *
	 * <p>Freeze is a special element: its decay is unique when done consectutively.
	 * <ul>
	 * 	<li>Freeze's gauge decay starts with its base rate: 0.4 GU/s</li>
	 * 	<li>For every second the entity is frozen, the gauge decay increases by 0.1 GU/s, hence 0.1 GU/s² acceleration</li>
	 * 	<li>When the entity is unfrozen, the gauge decay decreases by 0.2 GU/s until it is back at 0.4 GU/s, hence 0.2 GU/s² deceleration</li>
	 * </ul>
	 *
	 * By extending the Freeze formula, we get a generalized Freeze duration formula for consecutive
	 * Frozen reactions.
	 *
	 * <p>{@code sum(max(0, t_frozen_i - 2 t_unfrozen_i))}
	 *
	 * <p>{@code i} is a Frozen and unfrozen instance, and since we reset only when it is 0 due to
	 * being negative, we could drop the {@code sum()} function, as this behaves exactly like the
	 * mathematical model, given that we update the frozenTime and unfrozenTime accordingly.
	 *
	 * <p>Retrieved from: <a href="https://library.keqingmains.com/combat-mechanics/elemental-effects/transformative-reactions#frozen">https://library.keqingmains.com/combat-mechanics/elemental-effects/transformative-reactions#frozen</a>.
	 */
	public double getFreezeDecayTimeModifier();

	/**
	 * Grants this entity a Crystallize shield.
	 * @param element The element of this Crystallize shield.
	 * @param amount The amount of HP this shield has.
	 */
	public void setCrystallizeShield(Element element, double amount);

	/**
	 * Gets the current Crystallize Shield of this entity.
	 */
	public @Nullable CrystallizeShield.View getCrystallizeShield();

	/**
	 * Reduces the Crystallize shield and returns the effective amount of DMG reduced.
	 *
	 * @param source The {@code DamageSource}. If this isn't an instance of {@code ElementalDamageSource}, {@code 0} is returned.
	 * @param amount The amount of damage to be dealt to the entity.
	 */
	public float reduceCrystallizeShield(DamageSource source, float amount);

	/**
	 * Returns whether the Crystallize Shield has been reduced in the current tick.
	 */
	public boolean reducedCrystallizeShield();

	/**
	 * Checks if the element can be applied.
	 * @param element The element to check.
	 * @param internalCooldown The {@link InternalCooldownContext} of the Element to be applied.
	 */
	default boolean canApplyElement(Element element, InternalCooldownContext internalCooldown) {
		return this.canApplyElement(element, internalCooldown, false);
	}

	/**
	 * Checks if the element can be applied.
	 * @param element The element to check.
	 * @param internalCooldown The {@link InternalCooldownContext} of the Element to be applied.
	 * @param handleICD Whether the ICD should be handled. This will register a "hit" to the gauge sequence.
	 */
	public boolean canApplyElement(Element element, InternalCooldownContext internalCooldown, boolean handleICD);

	default List<ElementalReaction> addElementalApplication(Element element, InternalCooldownContext internalCooldown, double gaugeUnits) {
		return this.addElementalApplication(ElementalApplication.create(this.getOwner(), element, gaugeUnits, true), internalCooldown);
	}

	public List<ElementalReaction> addElementalApplication(ElementalApplication application, InternalCooldownContext internalCooldown);

	/**
	 * Adds an elemental application, directly.
	 *
	 * <p>This will <b>not</b> attempt to trigger reactions. Instead, it will create an aura
	 * element from the provided {@code application} and apply it. If an existing elemental
	 * application exists, it will be reapplied instead.
	 *
	 * <p>Use this method over {@link #addElementalApplication} <b>if</b> the elemental application
	 * in question is being applied as a result of an elemental reaction.
	 *
	 * @param application The elemental application to add.
	 * @return Whether the elemental application was applied.
	 */
	public boolean addElementalApplicationDirect(ElementalApplication application);

	/**
	 * Checks if this entity has a specified Elemental Application with the provided {@code element}.
	 * @param element The element to check.
	 * @return Whether the entity has the specified element applied.
	 */
	default boolean hasElementalApplication(Element element) {
		return this
			.getElementHolder(element)
			.hasApplication();
	}

	/**
	 * Reduces the amount of gauge units in a specified element, then returns the eventual amount of gauge units reduced.
	 * @param element The element to reduce the gauge units of.
	 * @param gaugeUnits The amount of gauge units to reduce.
	 * @return The eventual amount of gauge units reduced. If this value is lower than {@code gaugeUnits}, the current
	 * element had a current gauge value lesser than {@code gaugeUnits}. However, if this value is {@code -1.0}, the provided
	 * {@code element} was not found or did not exist.
	 *
	 * @see ElementalApplication#reduceGauge
	 */
	default double reduceElementalApplication(Element element, double gaugeUnits) {
		return Optional.ofNullable(this.getElementalApplication(element))
			.map(application -> application.reduceGauge(gaugeUnits))
			.orElse(-1.0);
	}

	/**
	 * Gets an Elemental Application with the specified {@code element}.
	 * @param element The {@code Element} to get an Elemental Application from.
	 * @return The {@code ElementalApplication}, if one exists for {@code element}.
	 */
	default ElementalApplication getElementalApplication(Element element) {
		return this
			.getElementHolder(element)
			.get();
	}

	/**
	 * Clears an element  from the entity.
	 * @param element The element of the elemental application to clear from the entity.
	 * @return Whether an existing elemental application was cleared.
	 */
	default boolean clearElementalApplication(Element element) {
		final boolean hadElement = this.hasElementalApplication(element);

		this.getElementHolder(element)
			.set(null);

		return hadElement;
	}

	/**
	 * Gets all currently applied elements as a {@link Array}.
	 */
	public Array<ElementalApplication> getAppliedElements();

	/**
	 * Applies an {@link ElementalDamageSource} to this entity, <i>possibly</i> triggering
	 * multiple {@link ElementalReaction}s. If no reactions were triggered, the list will be empty.
	 *
	 * @param source The {@code ElementalDamageSource} to apply to this entity.
	 * @return The triggered {@link ElementalReaction}s.
	 */
	public List<ElementalReaction> applyFromDamageSource(final ElementalDamageSource source);

	/**
	 * Gets the highest {@code priority} value from the currently applied Elements
	 * as an {@link Optional}.
	 *
	 * <p>If the {@code Optional} has no value, this means that there are no Elements
	 * currently applied.
	 */
	public Optional<Integer> getHighestElementPriority();

	/**
	 * Gets all currently prioritized applied elements as an {@link Array}.
	 *
	 * <p>If there are applied Elements with multiple priority values, the most
	 * prioritized one has to be consumed first before the others can be consumed.
	 *
	 * <p>Say that Element A has a priority of {@code 1}, while Element B has a priority
	 * of {@code 2}. Element A's application must be consumed entirely before Element B
	 * could be reacted with or reapplied.
	 */
	public Array<ElementalApplication> getPrioritizedElements();

	public static void sync(Entity entity) {
		if (entity.getEntityWorld().isClient()) return;

		SyncAggregator.syncFor(ElementComponent.KEY, entity);
	}



	@FunctionalInterface
	public interface ElementalInfusionMethod {
		/**
		 * Attempts to infuse the provided {@code DamageSource}, creating an
		 * {@code ElementalDamageSource}.
		 *
		 * <p>In the event that the infusion fails, an empty {@link Optional} must be returned.
		 * Otherwise, an {@link Optional} containing the resulting {@code ElementalDamageSource}
		 * must be returned.
		 *
		 * <p>When an infusion succeeds, that is, if an {@link Optional} containing the an
		 * {@code ElementalDamageSource} instance is returned, it is returned and all suceeding
		 * infusion methods are ignored.
		 *
		 * @param source The {@code DamageSource} to infuse.
		 * @return An {@link Optional} describing whether or not the damage source was successfully
		 * infused.
		 */
		public Optional<ElementalDamageSource> attemptInfusion(DamageSource source);
	}

	public static final class CrystallizeShield {
		private static final int MAX_TIME = 300;

		static final Codec<CrystallizeShield> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Element.CODEC.fieldOf("Element").forGetter(shield -> shield.element),
			Codec.DOUBLE.fieldOf("Amount").forGetter(shield -> shield.amount),
			Codec.LONG.fieldOf("AppliedAt").forGetter(shield -> shield.appliedAt),
			Codec.LONG.fieldOf("ReducedAt").forGetter(shield -> shield.reducedAt)
		).apply(instance, CrystallizeShield::new));

		private final Element element;
		private final long appliedAt;
		private double amount;
		private long reducedAt;

		CrystallizeShield(final Element element, final double amount, final long appliedAt) {
			this(element, amount, appliedAt, -1);
		}

		CrystallizeShield(final Element element, final double amount, final long appliedAt, final long reducedAt) {
			this.element = element;
			this.appliedAt = appliedAt;
			this.amount = amount;
			this.reducedAt = reducedAt;
		}

		float reduce(final ElementComponentImpl component, ElementalDamageSource source, float amount) {
			final double shieldStrength = 1 + (component.getOwner().getAttributeValue(SevenElementsAttributes.SHIELD_STRENGTH) / 100);
			// final double shieldStrength = 1 +
			final double elementBonus = this.element == Element.GEO
				? 1.5 // 150% "effectiveness"
				: source.getElementalApplication().getElement() == this.element
					? 2.5 // 250% "effectiveness"
					: 1; // No "effectiveness"

			final double dmgTakenByShield = Math.min(this.amount * elementBonus * shieldStrength, amount);
			// Use Math.max to guarantee >= 0 in case of FP errors.
			this.amount = Math.max(this.amount - (dmgTakenByShield / (elementBonus * shieldStrength)), 0);

			if (dmgTakenByShield > 0)
				this.reducedAt = component.getOwner().getEntityWorld().getTime();

			return (float) dmgTakenByShield;
		}

		boolean isEmpty() {
			return this.amount <= 0 || this.element == null;
		}

		void tick(final ElementComponentImpl component) {
			if (component.crystallizeShield == null || (this.appliedAt + CrystallizeShield.MAX_TIME >= component.getOwner().getEntityWorld().getTime() && !this.isEmpty())) return;

			component.crystallizeShield = null;
			component
				.getOwner()
				.getEntityWorld()
				.playSound(null, component.getOwner().getBlockPos(), SevenElementsSoundEvents.CRYSTALLIZE_SHIELD_BREAK, SoundCategory.PLAYERS, 1.0f, 1.0f);

			ElementComponent.sync(component.getOwner());
		}

		long reducedAt() {
			return this.reducedAt;
		}

		public static final class View {
			private final Element element;
			private final double amount;

			View(CrystallizeShield shield) {
				this.element = shield.element;
				this.amount = shield.amount;
			}

			public final Element element() {
				return this.element;
			}

			public final double amount() {
				return this.amount;
			}
		}
	}

	public static final class VerdantDew implements Overwritable<VerdantDew> {
		private static final int MAX_DURATION = 50;
		private static final int MAX_PROGRESS = 50;
		public static final int MAX_VERDANT_DEW = 3;

		static final Codec<VerdantDew> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("Duration").forGetter(i -> i.duration),
			Codec.INT.fieldOf("Progress").forGetter(i -> i.progress),
			Codec.INT.fieldOf("Amount").forGetter(i -> i.amount)
		).apply(instance, VerdantDew::new));

		private int duration;
		private int progress;
		private int amount;
		private int prevAmount;

		VerdantDew() {}

		private VerdantDew(int duration, int progress, int amount) {
			this.duration = duration;
			this.progress = progress;
			this.amount = amount;
		}

		public int getAmount() {
			return this.amount;
		}

		public boolean consume() {
			if (this.amount < 1)
				return false;

			this.amount -= 1;

			return true;
		}

		public double getAmountProgress(float delta) {
			return Math.min(this.amount + ((this.progress + (this.duration > 0 ? delta : 0)) / (double) VerdantDew.MAX_PROGRESS), 3);
		}

		public void resetDuration() {
			this.duration = VerdantDew.MAX_DURATION;
		}

		void tick(ElementComponentImpl component) {
			if (this.amount >= VerdantDew.MAX_VERDANT_DEW && (this.duration > 0 || this.progress > 0)) {
				this.duration = 0;
				this.progress = 0;
			}

			if (this.prevAmount != this.amount)
				ElementComponent.KEY.sync(component.getOwner());

			if (this.duration <= 0 || this.amount >= VerdantDew.MAX_VERDANT_DEW)
				return;

			this.duration--;
			this.progress++;

			if (this.progress >= VerdantDew.MAX_PROGRESS) {
				this.amount++;
				this.progress -= VerdantDew.MAX_PROGRESS;
			}

			this.prevAmount = this.amount;
		}

		@Override
		public void overwrite(VerdantDew instance) {
			this.duration = instance.duration;
			this.progress = instance.progress;
			this.amount = instance.amount;
			this.prevAmount = instance.amount;
		}
	}

	public static final class LastReaction {
		private final ElementalReaction reaction;
		private final long time;

		static final Codec<LastReaction> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			SevenElementsRegistries.ELEMENTAL_REACTION.getCodec().fieldOf("Id").forGetter(LastReaction::reaction),
			Codec.LONG.fieldOf("Time").forGetter(LastReaction::time)
		).apply(instance, LastReaction::new));

		LastReaction(ElementalReaction reaction, long time) {
			this.reaction = reaction;
			this.time = time;
		}

		public final ElementalReaction reaction() {
			return this.reaction;
		}

		public final long time() {
			return this.time;
		}
	}

	public static final class TickedReactionData {
		private @Nullable LivingEntity origin;
		private long cooldownEnd;

		static final Codec<TickedReactionData> CODEC = Codec.LONG.xmap(TickedReactionData::new, reactionData -> reactionData.cooldownEnd);

		private TickedReactionData(long cooldownEnd) {
			this(null, cooldownEnd);
		}

		private TickedReactionData(@Nullable LivingEntity origin, long cooldownEnd) {
			this.origin = origin;
			this.cooldownEnd = cooldownEnd;
		}

		static TickedReactionData empty() {
			return new TickedReactionData(null, -1);
		}

		public static final class View {
			private final TickedReactionData data;
			private final TickingElementalReaction reaction;
			private final ElementComponentImpl component;

			View(TickedReactionData data, TickingElementalReaction reaction, ElementComponentImpl component) {
				this.data = data;
				this.reaction = reaction;
				this.component = component;
			}

			public final boolean isOnCooldown() {
				return component.getOwner().getEntityWorld().getTime() < this.data.cooldownEnd;
			}

			public final void triggerCooldown() {
				this.data.cooldownEnd = component.getOwner().getEntityWorld().getTime() + reaction.getCooldown();
			}

			public final void clearCooldown() {
				this.data.cooldownEnd = -1;
			}

			public final void setOrigin(@Nullable LivingEntity origin) {
				this.data.origin = origin;
			}

			public final void setOrRetainOrigin(@Nullable LivingEntity origin) {
				this.data.origin = JavaScriptUtil.nullishCoalesing(this.data.origin, origin);
			}

			public final @Nullable LivingEntity getOrigin() {
				return this.data.origin;
			}
		}
	}

	public static final class InfusionMethods {
		public static final Identifier BY_DAMAGE_TYPE_PHASE
			 = ElementComponent.addInfusionMethod(
				SevenElements.identifier("by_damage_type"),
				source -> Element.getElementsWithTags()
					.filter(element -> source.isIn(element.getDamageTag()))
					.findFirst()
					.map(element -> new ElementalDamageSource(
							source,
							ElementalApplication.builder()
								.element(element)
								.gaugeUnits(1.0),
							source.getAttacker() instanceof final LivingEntity attacker
								? InternalCooldownContext.ofDefault(attacker, "seven-elements:damage_infusion")
								: InternalCooldownContext.ofNone()
						)
					)
			);

		public static final Identifier BY_ENTITY_TYPE_PHASE
			 = ElementComponent.addInfusionMethod(
				SevenElements.identifier("by_entity_type"),
				source -> source.getAttacker() instanceof final LivingEntity attacker
					? Element.getElementsWithTags()
						.filter(element -> attacker.getType().isIn(element.getEntityTag()))
						.findFirst()
						.map(element -> new ElementalDamageSource(
							source,
							ElementalApplication.builder()
								.element(element)
								.gaugeUnits(1.0),
							InternalCooldownContext.ofDefault(attacker, "seven-elements:mob_attack")
						))
					: Optional.empty()
			);

		public static final Identifier BY_PROJECTILE_PHASE
			 = ElementComponent.addInfusionMethod(
				SevenElements.identifier("by_projectile"),
				source -> !source.isDirect() && source.getSource() instanceof final ProjectileEntity projectile
					? projectile.sevenelements$attemptInfusion(source)
					: Optional.empty() // Projectiles are indirect DMG sources.
			);

		static {
			ElementComponent.INFUSION_METHOD.addPhaseOrdering(InfusionMethods.BY_DAMAGE_TYPE_PHASE, InfusionMethods.BY_ENTITY_TYPE_PHASE);
			ElementComponent.INFUSION_METHOD.addPhaseOrdering(InfusionMethods.BY_ENTITY_TYPE_PHASE, InfusionMethods.BY_PROJECTILE_PHASE);
		}
	}
}
