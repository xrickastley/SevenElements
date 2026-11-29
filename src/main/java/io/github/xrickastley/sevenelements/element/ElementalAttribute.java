package io.github.xrickastley.sevenelements.element;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.util.Color;
import io.github.xrickastley.sevenelements.util.Colors;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.TextHelper;
import io.github.xrickastley.sevenelements.util.codecs.SevenElementsCodecs;

import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ElementalAttribute {
	public static final Codec<RegistryEntry<ElementalAttribute>> REGISTRY_CODEC
		 = SevenElementsRegistries.ELEMENTAL_ATTRIBUTE.getEntryCodec();

	public static final Codec<ElementalAttribute> NON_ENTRY_REGISTRY_CODEC
		 = ElementalAttribute.REGISTRY_CODEC.xmap(RegistryEntry::value, attribute -> attribute.registryEntry);

	public static final Codec<Set<ElementalAttribute>> SET_CODEC
		 = SevenElementsCodecs.set(ElementalAttribute.NON_ENTRY_REGISTRY_CODEC);

	private final RegistryEntry.Reference<ElementalAttribute> registryEntry = SevenElementsRegistries.ELEMENTAL_ATTRIBUTE.createEntry(this);

	private final Text name;
	private final Identifier id;
	private final @Nullable Text symbol;
	private final Color color;
	private final Set<Element> validElements;
	private final UnaryOperator<Style> styleModifier;
	private final Map<Element, UnaryOperator<Style>> elementStyleModifiers;
	private final ElementAttributeModifierContainer elementAttributeModifiers;
	private final Map<Element, Double> elementDamageMultipliers;
	private final Map<Element, UnaryOperator<ElementalApplication.Builder>> elementalApplicationModifiers;
	private final Set<ElementalAttribute> conflicts;

	private ElementalAttribute(ElementalAttribute.Builder builder) {
		this.checkValidity(builder.elementStyleModifiers.keySet(), builder.validElements, "are styled");
		this.checkValidity(builder.attributeModifiers.getElements(), builder.validElements, "are attributed");
		this.checkValidity(builder.elementDamageMultipliers.keySet(), builder.validElements, "modify damage");
		this.checkValidity(builder.elementalApplicationModifiers.keySet(), builder.validElements, "modify the elemental application");

		this.name = builder.name;
		this.id = builder.id;
		this.symbol = builder.symbol;
		this.color = builder.color;
		this.validElements = builder.validElements;
		this.styleModifier = builder.styleModifier;
		this.elementStyleModifiers = Map.copyOf(builder.elementStyleModifiers);
		this.elementAttributeModifiers = builder.attributeModifiers.build(this.validElements);
		this.elementDamageMultipliers = Map.copyOf(builder.elementDamageMultipliers);
		this.elementalApplicationModifiers = Map.copyOf(builder.elementalApplicationModifiers);
		this.conflicts = builder.conflicts;
	}

	private void checkValidity(Set<Element> added, Set<Element> valid, String method) {
		final Set<Element> invalidElements = Sets.difference(Set.copyOf(added), Set.copyOf(valid));

		if (!invalidElements.isEmpty())
			SevenElements.sublogger().warn("The provided elements: {} {} but are invalid for this elemental attribute!", invalidElements.stream().map(Element::getString).collect(Collectors.joining(", ")), method);
	}

	public static final ElementalAttribute.Builder builder(Text name, Identifier id) {
		return new ElementalAttribute.Builder(name, id);
	}

	private static void onRegistryEntryAdd(int rawId, Identifier id, ElementalAttribute attribute) {
		if (!attribute.getId().equals(id))
			throw new IllegalArgumentException("The elemental attribute '" + attribute.getName() + "' must have its registry id and set id equal! Registry ID: '" + id + "', Set ID: '" + attribute.getId() + "'");
	}

	public Text getName() {
		return this.name;
	}

	public Text getStyledName() {
		return TextHelper.color(
			TextHelper.join(
				JavaScriptUtil.nullishCoalesing(this.symbol.copy().append(" "), Text.empty()),
				this.name
			),
			this.color
		);
	}

	public Identifier getId() {
		return this.id;
	}

	public @Nullable Text getSymbol() {
		return this.symbol;
	}

	public Color getColor() {
		return this.color;
	}

	public Style applyStyle(Style style, Element element) {
		return this.elementStyleModifiers
			.getOrDefault(element, UnaryOperator.identity())
			.apply(this.styleModifier.apply(style));
	}

	public Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> getElementAttributeModifiers(Element element) {
		return this.elementAttributeModifiers.getAttributeModifiersFor(element);
	}

	public boolean hasConflicts(Set<ElementalAttribute> otherAttributes) {
		return !this.getConflicts(otherAttributes).isEmpty();
	}

	public Set<ElementalAttribute> getConflicts(Set<ElementalAttribute> otherAttributes) {
		return Sets.intersection(this.conflicts, otherAttributes);
	}

	public float modifyBaseDamage(ElementalDamageSource source, float damage) {
		return (float) (damage * this.elementDamageMultipliers.getOrDefault(source.getElementalApplication().getElement(), 1.0));
	}

	public ElementalApplication.Builder modifyApplication(ElementalApplication.Builder application) {
		return this.elementalApplicationModifiers
			.getOrDefault(application.getElement(), UnaryOperator.identity())
			.apply(application);
	}

	public boolean canApply(ElementalApplication application) {
		return !this.hasConflicts(application.getAttributeSet()) && this.validElements.contains(application.getElement());
	}

	public boolean canApply(ElementalApplication.Builder application) {
		return !this.hasConflicts(application.getAttributes()) && this.validElements.contains(application.getElement());
	}

	void validate(Element element) {
		if (!this.validElements.contains(element))
			throw new IllegalArgumentException("The '" + element.getString() + "' element is invalid for the '" + this.getId() + "' elemental attribute");
	}

	public static final class Builder {
		private final Text name;
		private final Identifier id;
		private Text symbol;
		private Color color = Colors.WHITE;
		private Set<Element> validElements = Set.of();
		private UnaryOperator<Style> styleModifier = UnaryOperator.identity();
		private Map<Element, UnaryOperator<Style>> elementStyleModifiers = new Object2ObjectOpenHashMap<>();
		private ElementAttributeModifierContainer.Builder attributeModifiers = new ElementAttributeModifierContainer.Builder();
		private Map<Element, Double> elementDamageMultipliers = new Object2DoubleOpenHashMap<>();
		private Map<Element, UnaryOperator<ElementalApplication.Builder>> elementalApplicationModifiers = new Object2ObjectOpenHashMap<>();
		private Set<ElementalAttribute> conflicts = Set.of();

		Builder(Text name, Identifier id) {
			this.name = name;
			this.id = id;
		}

		public final Builder symbol(Text symbol) {
			this.symbol = symbol;

			return this;
		}

		public final Builder color(Color color) {
			this.color = color;

			return this;
		}

		@SafeVarargs
		public final Builder validElements(Element... elements) {
			this.validElements = Set.of(elements);

			return this;
		}

		public final Builder styleModifier(UnaryOperator<Style> styleModifier) {
			this.styleModifier = styleModifier;

			return this;
		}

		@SafeVarargs
		public final Builder styleModifiers(UnaryOperator<Style>... styleModifiers) {
			this.styleModifier = Stream.of(styleModifiers)
				.reduce(UnaryOperator.identity(), (a, b) -> s -> b.apply(a.apply(s)));

			return this;
		}

		public final Builder elementStyleModifier(Element element, UnaryOperator<Style> styleModifier) {
			this.elementStyleModifiers.put(element, styleModifier);

			return this;
		}

		public final Builder attributeModifier(RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier modifier) {
			this.attributeModifiers.addForAll(attribute, modifier);

			return this;
		}

		public final Builder attributeModifier(Set<Element> elements, RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier modifier) {
			this.attributeModifiers.add(elements, attribute, modifier);

			return this;
		}

		public final Builder damageMultiplier(Set<Element> elements, double dmgMultiplier) {
			for (final Element element : elements)
				this.elementDamageMultipliers.put(element, dmgMultiplier);

			return this;
		}

		public final Builder elementModifiers(Set<Element> elements, UnaryOperator<ElementalApplication.Builder> applicationModifier) {
			for (final Element element : elements)
				this.elementalApplicationModifiers.put(element, applicationModifier);

			return this;
		}

		@SafeVarargs
		public final Builder conflicts(ElementalAttribute... attributes) {
			this.conflicts = Set.of(attributes);

			return this;
		}

		public final ElementalAttribute build() {
			return new ElementalAttribute(this);
		}
	}

	private static final class ElementAttributeModifierContainer {
		private final Map<Element, ElementAttributeModifiers> elementAttributeModifiers;

		private ElementAttributeModifierContainer(ElementAttributeModifierContainer.Builder builder, Set<Element> elements) {
			final ImmutableMap.Builder<Element, ElementAttributeModifiers> map = ImmutableMap.builder();

			for (final Map.Entry<Element, ElementAttributeModifiers.Builder> entry : builder.elementAttributeModifiers.entrySet())
				map.put(entry.getKey(), entry.getValue().merge(builder.allAttributeModifiers).build());

			final Set<Element> unset = Sets.difference(Set.copyOf(elements), Set.copyOf(builder.elementAttributeModifiers.keySet()));

			for (final Element unsetElement : unset)
				map.put(unsetElement, builder.allAttributeModifiers.build());

			this.elementAttributeModifiers = map.build();
		}

		private Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> getAttributeModifiersFor(Element element) {
			return this.elementAttributeModifiers
				.getOrDefault(element, ElementAttributeModifiers.EMPTY)
				.getAttributeModifiers();
		}

		private static final class Builder {
			private final Map<Element, ElementAttributeModifiers.Builder> elementAttributeModifiers = new HashMap<>();
			private final ElementAttributeModifiers.Builder allAttributeModifiers = new ElementAttributeModifiers.Builder();

			private final void add(Set<Element> elements, RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier modifier) {
				for (final Element element : elements) {
					this.elementAttributeModifiers
						.computeIfAbsent(element, e -> new ElementAttributeModifiers.Builder())
						.add(attribute, modifier);
				}
			}

			private final void addForAll(RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier modifier) {
				this.allAttributeModifiers.add(attribute, modifier);
			}

			private final Set<Element> getElements() {
				return Set.copyOf(this.elementAttributeModifiers.keySet());
			}

			private final ElementAttributeModifierContainer build(Set<Element> validElements) {
				return new ElementAttributeModifierContainer(this, validElements);
			}
		}
	}
	
	private static final class ElementAttributeModifiers {
		private static final ElementAttributeModifiers EMPTY = new ElementAttributeModifiers.Builder().build();

		private final Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> attributeModifiers;

		private ElementAttributeModifiers(ElementAttributeModifiers.Builder builder) {
			this.attributeModifiers = builder.attributeModifiers.build();
		}

		private Multimap<RegistryEntry<EntityAttribute>, EntityAttributeModifier> getAttributeModifiers() {
			return this.attributeModifiers;
		}

		private static final class Builder {
			private final ImmutableMultimap.Builder<RegistryEntry<EntityAttribute>, EntityAttributeModifier> attributeModifiers = ImmutableSetMultimap.builder();

			private final Builder add(RegistryEntry<EntityAttribute> attribute, EntityAttributeModifier modifier) {
				this.attributeModifiers.put(attribute, modifier);

				return this;
			}

			private final Builder merge(ElementAttributeModifiers.Builder other) {
				this.attributeModifiers.putAll(other.attributeModifiers.build());

				return this;
			}

			private final ElementAttributeModifiers build() {
				return new ElementAttributeModifiers(this);
			}
		}
	}

	static {
		RegistryEntryAddedCallback
			.event(SevenElementsRegistries.ELEMENTAL_ATTRIBUTE)
			.register(ElementalAttribute::onRegistryEntryAdd);
	}
}
