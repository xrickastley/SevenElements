package io.github.xrickastley.sevenelements.attribute;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import io.github.xrickastley.sevenelements.element.ElementalAttribute;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.Predicates;
import io.github.xrickastley.sevenelements.util.functions.TriFunction;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.registry.entry.RegistryEntry;

public final class ElementalDamageModifier {
	public static final ElementalDamageModifier EMPTY = ElementalDamageModifier.builder().build();

	private final Multimap<ModifierType, Entry> entryMultimap;

	private ElementalDamageModifier(final Multimap<ModifierType, Entry> attributeMultimap) {
		this.entryMultimap = attributeMultimap;
	}

	public static final ElementalDamageModifier.Builder builder() {
		return new ElementalDamageModifier.Builder();
	}

	public static final ElementalDamageModifier.Builder baseBuilder(RegistryEntry<EntityAttribute> damageBonusAttribute, RegistryEntry<EntityAttribute> resistanceAttribute) {
		return new ElementalDamageModifier.Builder()
			.addAttribute(ModifierType.DMG_BONUS, damageBonusAttribute)
			.addAttribute(ModifierType.ELEVATION, SevenElementsAttributes.ELEVATION)
			.addAttribute(ModifierType.RES, resistanceAttribute, EntityContext.TARGET);
	}

	public float modifyDamage(LivingEntity target, ElementalDamageSource source, float amount) {
		if (!(source.getAttacker() instanceof final LivingEntity attacker))
			return amount;

		double damage = amount;

		for (final ModifierType modifierType : ModifierType.values())
			if (this.entryMultimap.containsKey(modifierType) && source.shouldApplyModifier(modifierType))
				damage = modifierType.applyModifier(attacker, target, source, this.entryMultimap.get(modifierType), damage);

		return (float) damage;
	}

	public static enum ModifierType {
		BASE_REACTION_COEFFICIENT {
			@Override
			protected double applyModifier(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries, double amount) {
				return amount * ModifierType.sumEntriesOptional(attacker, target, source, entries).orElse(1.0);
			}
		},
		REACTION_DMG_BONUS {
			@Override
			protected double applyModifier(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries, double amount) {
				return amount * ModifierType.sumEntriesOptional(attacker, target, source, entries).orElse(1.0);
			}
		},
		DMG_BONUS {
			@Override
			protected double applyModifier(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries, double amount) {
				return ModifierType.multiplicativeAttribute(attacker, target, source, entries, amount);
			}
		},
		ELEVATION {
			@Override
			protected double applyModifier(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries, double amount) {
				return ModifierType.multiplicativeAttribute(attacker, target, source, entries, amount);
			}
		},
		RES {
			@Override
			protected double applyModifier(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries, double amount) {
				final double resistance = ModifierType.sumEntries(attacker, target, source, entries) / 100;
				final double resMultiplier = resistance < 0
					? 1 - (resistance / 2)
					: 0 <= resistance && resistance < 0.75
						? 1 - resistance
						: 1 / ((4 * resistance) + 1);

				return amount * resMultiplier;
			}
		};

		private static double multiplicativeAttribute(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries, double amount) {
			return amount * (1 + (ModifierType.sumEntries(attacker, target, source, entries) / 100));
		}

		private static double sumEntries(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries) {
			return ModifierType.sumEntriesOptional(attacker, target, source, entries)
				.orElse(0.0);
		}

		private static Optional<Double> sumEntriesOptional(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries) {
			return entries
				.stream()
				.distinct()
				.filter(Predicates.with(Entry::canApplyEntry, attacker, target, source))
				.map(Functions.with(Entry::getModifierValue, attacker, target))
				.reduce(Double::sum);
		}

		protected abstract double applyModifier(LivingEntity attacker, LivingEntity target, ElementalDamageSource source, Collection<Entry> entries, double amount);
	}

	public static enum EntityContext {
		ATTACKER {
			@Override
			LivingEntity getEntity(LivingEntity attacker, LivingEntity target) {
				return attacker;
			}
		},
		TARGET {
			@Override
			LivingEntity getEntity(LivingEntity attacker, LivingEntity target) {
				return target;
			}
		};

		abstract LivingEntity getEntity(LivingEntity attacker, LivingEntity target);
	}

	public static final class Builder {
		private final ImmutableMultimap.Builder<ModifierType, Entry> attributeMultimap = ImmutableMultimap.builder();

		public Builder addAttribute(ModifierType type, RegistryEntry<EntityAttribute> attribute) {
			return this.addAttribute(type, attribute, EntityContext.ATTACKER);
		}

		public Builder addAttribute(ModifierType type, RegistryEntry<EntityAttribute> attribute, EntityContext context) {
			return this.addEntry(type, new AttributeEntry(attribute, context));
		}

		public Builder addAttribute(ModifierType type, ModifierCondition condition, RegistryEntry<EntityAttribute> attribute, EntityContext context) {
			return this.addEntry(type, new AttributeEntry(attribute, context, condition));
		}

		public Builder addProvided(ModifierType type, Function<LivingEntity, Double> provider) {
			return this.addProvided(type, provider, EntityContext.ATTACKER);
		}

		public Builder addProvided(ModifierType type, Function<LivingEntity, Double> provider, EntityContext context) {
			return this.addEntry(type, new ProvidedEntry(provider, context));
		}

		public Builder addProvided(ModifierType type, ModifierCondition condition, Function<LivingEntity, Double> provider, EntityContext context) {
			return this.addEntry(type, new ProvidedEntry(provider, context, condition));
		}

		public <E extends Entry, T> Builder addEntry(ModifierType type, TriFunction<T, EntityContext, ModifierCondition, E> entryFactory, T value) {
			return this.addEntry(type, entryFactory, value, EntityContext.ATTACKER);
		}

		public <E extends Entry, T> Builder addEntry(ModifierType type, TriFunction<T, EntityContext, ModifierCondition, E> entryFactory, T value, EntityContext context) {
			return this.addEntry(type, entryFactory, ModifierCondition.TRUE, value, context);
		}

		public <E extends Entry, T> Builder addEntry(ModifierType type, TriFunction<T, EntityContext, ModifierCondition, E> entryFactory, ModifierCondition condition, T value, EntityContext context) {
			this.attributeMultimap.put(type, entryFactory.apply(value, context, condition));

			return this;
		}

		public Builder addEntry(ModifierType type, Entry entry) {
			this.attributeMultimap.put(type, entry);

			return this;
		}

		public ElementalDamageModifier build() {
			return new ElementalDamageModifier(this.attributeMultimap.build());
		}
	}

	public static abstract class Entry {
		protected final EntityContext context;
		private final ModifierCondition condition;

		protected Entry(EntityContext context, ModifierCondition condition) {
			this.context = context;
			this.condition = condition;
		}

		public abstract double getModifierValue(LivingEntity attacker, LivingEntity target); 

		final boolean canApplyEntry(LivingEntity attacker, LivingEntity target, ElementalDamageSource source) {
			return this.condition.canApply(attacker, target, source);
		}
	}

	public static final class AttributeEntry extends Entry {
		private final RegistryEntry<EntityAttribute> attribute;

		public AttributeEntry(final RegistryEntry<EntityAttribute> attribute) {
			this(attribute, EntityContext.ATTACKER);
		}

		public AttributeEntry(final RegistryEntry<EntityAttribute> attribute, EntityContext context) {
			this(attribute, context, ModifierCondition.TRUE);
		}

		public AttributeEntry(final RegistryEntry<EntityAttribute> attribute, EntityContext context, ModifierCondition condition) {
			super(context, condition);

			this.attribute = attribute;
		}

		@Override
		public double getModifierValue(LivingEntity attacker, LivingEntity target) {
			return this.context.getEntity(attacker, target).getAttributeValue(this.attribute);
		}	
	}

	public static final class ProvidedEntry extends Entry {
		private final Function<LivingEntity, Double> provider;

		public ProvidedEntry(final Function<LivingEntity, Double> provider) {
			this(provider, EntityContext.ATTACKER);
		}

		public ProvidedEntry(final Function<LivingEntity, Double> provider, EntityContext context) {
			this(provider, context, ModifierCondition.TRUE);
		}

		public ProvidedEntry(final Function<LivingEntity, Double> provider, EntityContext context, ModifierCondition condition) {
			super(context, condition);

			this.provider = provider;
		}

		@Override
		public double getModifierValue(LivingEntity attacker, LivingEntity target) {
			return this.provider.apply(this.context.getEntity(attacker, target));
		}	
	}

	@FunctionalInterface 
	public static interface ModifierCondition {
		public static final ModifierCondition TRUE = (a, t, s) -> true;

		public boolean canApply(LivingEntity attacker, LivingEntity target, ElementalDamageSource source);

		public static ModifierCondition not(ModifierCondition condition) {
			return (a, t, s) -> !condition.canApply(a, t, s);
		}

		@SafeVarargs
		public static ModifierCondition or(ModifierCondition... conditions) {
			return (a, t, s) -> Stream.of(conditions).anyMatch(condition -> condition.canApply(a, t, s));
		}

		@SafeVarargs
		public static ModifierCondition and(ModifierCondition... conditions) {
			return (a, t, s) -> Stream.of(conditions).allMatch(condition -> condition.canApply(a, t, s));
		}

		public static ModifierCondition requireAttribute(ElementalAttribute attribute) {
			return (a, t, s) -> s.getElementalApplication().getAttributes().contains(attribute);
		}
	}
}
