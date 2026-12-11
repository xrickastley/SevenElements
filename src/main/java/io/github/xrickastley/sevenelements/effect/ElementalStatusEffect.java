package io.github.xrickastley.sevenelements.effect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.events.ElementEvents.ElementApplied;
import io.github.xrickastley.sevenelements.events.ElementEvents.ElementReapplied;
import io.github.xrickastley.sevenelements.events.ElementEvents.ElementRefreshed;
import io.github.xrickastley.sevenelements.events.ElementEvents.ElementRemoved;
import io.github.xrickastley.sevenelements.events.ElementEvents;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Consumers;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * A special subclass of {@link MobEffect} that is tied to an {@link Element}.
 *
 * <p>This subclass of {@link MobEffect} will persist on the entity it is inflicted on so long
 * as its corresponding element is applied onto the entity.
 */
public abstract sealed class ElementalStatusEffect
	extends MobEffect
	permits CryoStatusEffect, FrozenStatusEffect
{
	private static final Map<Element, ElementalStatusEffect> ELEMENT_EFFECTS = new HashMap<>();
	private final Element element;

	ElementalStatusEffect(MobEffectCategory category, int color, Element element) {
		super(category, color);

		if (ELEMENT_EFFECTS.containsKey(element))
			throw new IllegalArgumentException("An ElementalStatusEffect for the provided element: " + element + " already exists: " + ELEMENT_EFFECTS.get(element).getClass().getName());

		this.element = element;

		ElementalStatusEffect.ELEMENT_EFFECTS.put(element, this);
	}

	public static @Nullable ElementalStatusEffect getEffectForElement(Element element) {
		return ElementalStatusEffect.ELEMENT_EFFECTS.get(element);
	}

	public static @Nullable Holder<MobEffect> getEntryForElement(Element element) {
		return ClassInstanceUtil.mapOrNull(
			ElementalStatusEffect.ELEMENT_EFFECTS.get(element),
			BuiltInRegistries.MOB_EFFECT::wrapAsHolder
		);
	}

	public static List<Holder<MobEffect>> getElementEffects() {
		return ElementalStatusEffect.ELEMENT_EFFECTS
			.values()
			.stream()
			.map(BuiltInRegistries.MOB_EFFECT::wrapAsHolder)
			.toList();
	}

	public static Optional<ElementalStatusEffect> asElementEffect(Holder<MobEffect> effect) {
		return Optional.ofNullable(ClassInstanceUtil.castOrNull(effect.value(), ElementalStatusEffect.class));
	}

	public static void applyPossibleStatusEffect(ElementalApplication application) {
		ClassInstanceUtil.ifPresentMapped(
			application.getElement(),
			ElementalStatusEffect::getEffectForElement,
			Consumers.with(ElementalStatusEffect::applyStatusEffect, application)
		);
	}

	public static boolean isElementalEffect(Holder<MobEffect> effect) {
		return effect.value() instanceof ElementalStatusEffect;
	}

	public Element getElement() {
		return element;
	}

	public void applyStatusEffect(ElementalApplication application) {
		if (application.getElement() != this.element) return;

		application.getOwner().addEffect(
			new MobEffectInstance(
				BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this),
				application.getRemainingTicks(),
				0,
				true,
				false,
				true
			)
		);
	}

	static {
		ElementEvents.APPLIED.register(Handler.INSTANCE);
		ElementEvents.REAPPLIED.register(Handler.INSTANCE);
		ElementEvents.REFRESHED.register(Handler.INSTANCE);
		ElementEvents.REMOVED.register(Handler.INSTANCE);
	}

	private static class Handler implements ElementApplied, ElementReapplied, ElementRefreshed, ElementRemoved {
		private static final Handler INSTANCE = new Handler();

		@Override
		public void onElementApplied(ElementalApplication application) {
			this.applyPossibleEffect(application);
		}

		@Override
		public void onElementReapplied(ElementalApplication application) {
			this.applyPossibleEffect(application);
		}

		@Override
		public void onElementRefreshed(ElementalApplication current, ElementalApplication previous) {
			this.applyPossibleEffect(current);
		}

		@Override
		public void onElementRemoved(ElementalApplication application) {
			if (application.getOwner() instanceof final ServerPlayer player && player.connection == null) return;

			ClassInstanceUtil.ifPresentMapped(application.getElement(), ElementalStatusEffect::getEffectForElement, Consumers.map(BuiltInRegistries.MOB_EFFECT::wrapAsHolder, application.getOwner()::removeEffect));
		}

		private void applyPossibleEffect(ElementalApplication application) {
			if (application.getOwner() instanceof final ServerPlayer player && player.connection == null) return;

			ElementalStatusEffect.applyPossibleStatusEffect(application);
		}
	}
}
