package io.github.xrickastley.sevenelements.element;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.cca.ElementComponentImpl;
import io.github.xrickastley.sevenelements.events.ElementEvents;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public final class ElementHolder {
	// The entity holding the element.
	private final LivingEntity owner;
	final Map<UUID, InternalCooldownHolder> internalCooldowns = new ConcurrentHashMap<>();
	private final Element element;
	private @Nullable ElementalApplication prev;
	private final ElementalApplicationStack applicationStack;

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
		this.applicationStack = new ElementalApplicationStack();

		if (this.shouldDoElements())
			this.applicationStack.set(application, false);
	}

	public boolean hasApplication() {
		return !this.applicationStack.isEmpty() && !this.applicationStack.get().isEmpty();
	}

	public boolean hasEmptyApplication() {
		return !this.applicationStack.isEmpty() && this.applicationStack.get().isEmpty();
	}

	public Element getElement() {
		return this.element;
	}

	public @Nullable ElementalApplication get() {
		return this.applicationStack.get();
	}

	public ElementalApplication getOrCreate(double gaugeUnits, boolean aura) {
		if (!this.shouldDoElements())
			throw new IllegalStateException("The Game Rule \"doElements\" is false! Check if you can apply elements through ElementHolder#shouldDoElements before calling this method!");

		if (this.applicationStack.isEmpty())
			this.set(ElementalApplication.create(owner, element, gaugeUnits, aura));

		return this.applicationStack.get();
	}

	/**
	 * Sets a temporary elemental application to this element holder.
	 *
	 * <p>This will allow the elemental application to be properly exposed to elemental reactions.
	 * However, you <b>must</b>, on the same tick, either remove the temporary elemental
	 * application or apply it as an aura element.
	 *
	 * <p>If you fail to do so, the temporary elemental application will be applied as an aura
	 * element on the next tick.
	 *
	 * @param application The elemental application to set to this element holder.
	 * @throws IllegalArgumentException if the elemental application isn't an aura element.
	 */
	public void setTemporary(@Nullable ElementalApplication application) {
		this.set(application, true);
	}

	/**
	 * Sets an elemental application to this element holder.
	 *
	 * @param application The elemental application to set to this element holder.
	 * @throws IllegalArgumentException if the elemental application isn't an aura element.
	 */
	public void set(@Nullable ElementalApplication application) {
		this.set(application, false);
	}

	private void set(@Nullable ElementalApplication application, boolean temporary) {
		if (!this.shouldDoElements() || !ElementComponentImpl.canApplyElement(this.owner.getClass()))
			return;

		if (application != null && !application.isAuraElement() && !temporary)
			throw new IllegalArgumentException("The provided elemental application must be an aura element! Use setTemporary() instead to temporarily expose the elemental application for elemental reactions!");

		this.applicationStack.set(application, temporary);

		if (temporary)
			return;

		if (prev != null && (application == null || application.isEmpty())) {
			ElementEvents.REMOVED.invoker().onElementRemoved(prev);
		} else if ((prev == null || prev.isEmpty()) && this.applicationStack.getApplication() != null) {
			ElementEvents.APPLIED.invoker().onElementApplied(application);
		} else if (prev != null) {
			ElementEvents.REFRESHED.invoker().onElementRefreshed(application, prev);
		}

		this.prev = this.applicationStack.getApplication();
	}

	/**
	 * Sets an elemental application to this element holder, or reapplies the element if it already
	 * exists.
	 *
	 * @param application The elemental application to set to or refresh in this element holder.
	 */
	public void setOrReapply(ElementalApplication application) {
		if (application == null || this.applicationStack.getApplication() == null) {
			this.set(application);
		} else {
			this.applicationStack.getApplication().reapply(application);
			this.setTemporary(null);
		}
	}

	public void updateFromData(ElementalApplication application) {
		if (application.getElement() != this.element)
			return;

		if (this.applicationStack.getApplication() != null && this.applicationStack.getApplication().getUuid().equals(application.getUuid()))
			this.applicationStack.getApplication().updateFromData(application);
		else
			this.set(application.asAuraElement());
	}

	public boolean shouldDoElements() {
		return !(owner.getEntityWorld() instanceof final ServerWorld world)
			|| world.getGameRules().getBoolean(SevenElementsGameRules.DO_ELEMENTS);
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
		this.applicationStack.clear();

		this.internalCooldowns
			.values()
			.forEach(InternalCooldownHolder::reset);
	}

	public void tick() {
		if (this.applicationStack.hasTemporary()) {
			SevenElements.sublogger().warn("Unremoved temporary elemental application! It will automatically be set as an aura element!");

			if (this.element.canBeAura())
				this.applicationStack.shiftTemporary();
		}

		if (this.applicationStack.get() == null)
			return;

		this.applicationStack.get().tick();

		if (this.applicationStack.get().isEmpty())
			this.set(null);
	}

	private static final class ElementalApplicationStack {
		private @Nullable ElementalApplication temporary;
		private @Nullable ElementalApplication application;

		public boolean isEmpty() {
			return this.get() == null;
		}

		public boolean hasTemporary() {
			return this.temporary != null;
		}

		public @Nullable ElementalApplication get() {
			return JavaScriptUtil.nullishCoalesing(this.temporary, this.application);
		}

		public @Nullable ElementalApplication getApplication() {
			return this.application;
		}

		public void set(ElementalApplication application, boolean isTemporary) {
			if (isTemporary) {
				this.temporary = application;
			} else {
				this.temporary = null;
				this.application = application;
			}
		}

		public void clear() {
			this.temporary = null;
			this.application = null;
		}

		public @Nullable ElementalApplication popTemporary() {
			final @Nullable ElementalApplication temp = this.temporary;

			this.temporary = null;

			return temp;
		}

		public void shiftTemporary() {
			this.set(this.popTemporary().asAuraElement(), false);
		}
	}
}
