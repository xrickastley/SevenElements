package io.github.xrickastley.sevenelements.element;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;
import io.github.xrickastley.sevenelements.util.Color;
import io.github.xrickastley.sevenelements.util.Colors;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ElementalAttribute {
	public static final Codec<RegistryEntry<ElementalAttribute>> REGISTRY_CODEC
		 = SevenElementsRegistries.ELEMENTAL_ATTRIBUTE.getEntryCodec();

	public static final Codec<ElementalAttribute> NON_ENTRY_REGISTRY_CODEC
		 = ElementalAttribute.REGISTRY_CODEC.xmap(RegistryEntry::value, attribute -> attribute.registryEntry);

	private final RegistryEntry.Reference<ElementalAttribute> registryEntry = SevenElementsRegistries.ELEMENTAL_ATTRIBUTE.createEntry(this);

	private final Text name;
	private final Identifier id;
	private final @Nullable Text symbol;
	private final Color color;
	private final Set<Element> validElements;
	private final UnaryOperator<Style> styleModifier;
	private final Map<Element, UnaryOperator<Style>> elementStyleModifiers;
	private final Set<ElementalAttribute> conflicts;

	private ElementalAttribute(ElementalAttribute.Builder builder) {
		this.name = builder.name;
		this.id = builder.id;
		this.symbol = builder.symbol;
		this.color = builder.color;
		this.validElements = builder.validElements;
		this.styleModifier = builder.styleModifier;
		this.elementStyleModifiers = builder.elementStyleModifiers;
		this.conflicts = builder.conflicts;

		final Set<Element> invalidStyledElements = Sets.difference(this.elementStyleModifiers.keySet(), this.validElements);

		if (!invalidStyledElements.isEmpty())
			SevenElements.sublogger().warn("The provided elements: {} are styled but are invalid for this elemental attribute!", invalidStyledElements.stream().map(Element::getString).collect(Collectors.joining(", ")));
	}

	public static final ElementalAttribute.Builder builder(Text name, Identifier id) {
		return new ElementalAttribute.Builder(name, id);
	}

	public Text getName() {
		return this.name;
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

	public boolean hasConflicts(Set<ElementalAttribute> otherAttributes) {
		return !this.getConflicts(otherAttributes).isEmpty();
	}

	public Set<ElementalAttribute> getConflicts(Set<ElementalAttribute> otherAttributes) {
		return Sets.intersection(this.conflicts, otherAttributes);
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
		private Map<Element, UnaryOperator<Style>> elementStyleModifiers = new HashMap<>();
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

		@SafeVarargs
		public final Builder conflicts(ElementalAttribute... attributes) {
			this.conflicts = Set.of(attributes);

			return this;
		}

		public final ElementalAttribute build() {
			return new ElementalAttribute(this);
		}
	}
}
