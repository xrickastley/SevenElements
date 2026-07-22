package io.github.xrickastley.sevenelements.element;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import com.google.common.annotations.VisibleForTesting;

import io.github.xrickastley.sevenelements.component.ElementComponentImpl;
import io.github.xrickastley.sevenelements.events.ElementEvents;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;

import net.minecraft.entity.LivingEntity;

public final class ElementHolder {
	// The entity holding the element.
	private final LivingEntity owner;
	final Map<UUID, InternalCooldownHolder> internalCooldowns = new ConcurrentHashMap<>();
	private final Element element;
	private @Nullable ElementalApplication application;

	@ApiStatus.Internal
	public static ElementHolder of(final LivingEntity owner, final Element element) {
		return new ElementHolder(owner, element);
	}

	private ElementHolder(final LivingEntity owner, final Element element) {
		this(owner, element, null);
	}

	private ElementHolder(final LivingEntity owner, final Element element, ElementalApplication application) {
		this.owner = owner;
		this.element = element;
		this.application = this.shouldDoElements() ? application : null;
	}

	public boolean hasElementalApplication() {
		return application != null && !application.isEmpty();
	}

	public Element getElement() {
		return this.element;
	}

	public @Nullable ElementalApplication getElementalApplication() {
		return this.application;
	}

	public ElementalApplication getOrCreateElementalApplication(double gaugeUnits, boolean aura) {
		if (!this.shouldDoElements()) 
			throw new IllegalStateException("The Game Rule \"doElements\" is false! Check if you can apply elements through ElementHolder#shouldDoElements before calling this method!");

		if (this.application == null) 
			this.setElementalApplication(ElementalApplication.create(owner, element, gaugeUnits, aura));

		return this.application;
	}

	@VisibleForTesting
	public void setElementalApplication(@Nullable ElementalApplication application) {
		if (!this.shouldDoElements() || !ElementComponentImpl.canApplyElement(this.owner.getClass()))
			return;

		final @Nullable ElementalApplication prev = this.application;

		this.application = application;

		if (prev != null && (application == null || application.isEmpty())) {
			ElementEvents.REMOVED.invoker().onElementRemoved(prev);
		} else if ((prev == null || prev.isEmpty()) && this.application != null) {
			ElementEvents.APPLIED.invoker().onElementApplied(application);
		} else if (prev != null) {
			ElementEvents.REFRESHED.invoker().onElementRefreshed(application, prev);
		}
	}

	public void updateFromData(ElementalApplication application) {
		if (application.getElement() != this.element)
			return;

		if (this.application != null && this.application.getUuid().equals(application.getUuid()))
			this.application.updateFromData(application);
		else
			this.setElementalApplication(application);
	}

	public boolean shouldDoElements() {
		return owner.getWorld().getGameRules().getBoolean(SevenElementsGameRules.DO_ELEMENTS);
	}

	/**
	 * Checks if the element can be applied.
	 * @param element The element to test.
	 * @param icdContext The {@code InternalCooldownContext} of this {@code ElementalDamageSource}.
	 * This controls the Internal Cooldown of specific attacks, as Internal Cooldowns are different
	 * between contexts.
	 */
	public boolean canApplyElement(Element element, InternalCooldownContext icdContext) {
		return this.canApplyElement(element, icdContext, false);
	}

	/**
	 * Checks if the element can be applied.
	 * @param element The element to test.
	 * @param icdContext The {@code InternalCooldownContext} of this {@code ElementalDamageSource}.
	 * This controls the Internal Cooldown of specific attacks, as Internal Cooldowns are different
	 * between contexts.
	 * @param handleICD Whether the ICD should be handled.
	 */
	public boolean canApplyElement(Element element, InternalCooldownContext icdContext, boolean handleICD) {
		if (element.bypassesInternalCooldown()) return true;

		final InternalCooldown icdData = icdContext.getInternalCooldown(this);

		return handleICD
			? icdData.handleInternalCooldown()
			: icdData.isInInternalCooldown();
	}

	public LivingEntity getOwner() {
		return this.owner;
	}

	public void reset() {
		this.application = null;

		this.internalCooldowns
			.values()
			.forEach(InternalCooldownHolder::reset);
	}
}
