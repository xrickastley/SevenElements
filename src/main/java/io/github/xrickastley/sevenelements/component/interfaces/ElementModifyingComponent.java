package io.github.xrickastley.sevenelements.component.interfaces;

import java.util.Objects;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

/**
 * An interface for data components that modify the elemental application inflicted by the item
 * with the {@link ElementalInfusionComponent}.
 */
public interface ElementModifyingComponent extends Comparable<ElementModifyingComponent> {
	/**
	 * {@return the valid element modifying components for the provided {@code holder}}
	 *
	 * @param components The component holder to get valid element modifying components for.
	 */
	public static Stream<ElementModifyingComponent> getComponents(DataComponentGetter components) {
		final @Nullable ElementalInfusionComponent component = components.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);

		return component == null
			? Stream.empty()
			: BuiltInRegistries.DATA_COMPONENT_TYPE
				.stream()
				.filter(Predicates.map(components::get, Objects::nonNull))
				.<ElementModifyingComponent>mapMulti((type, mapper) ->
					ClassInstanceUtil.ifInstanceOf(components.get(type), ElementModifyingComponent.class, mapper)
				)
				.filter(Predicates.with(ElementModifyingComponent::shouldModify, component))
				.sorted();
	}

	/**
	 * {@return the symbol appended to the elemental infusion text, or {@code null} if there is
	 * none}
	 */
	public @Nullable Component getSymbol();

	/**
	 * {@return the order of this element modifying component}
	 *
	 * <p>The order of an element modifying component instance determines when it is applied. Order
	 * adheres to natural ordering, also known as ascending order or "least to greatest".
	 */
	default int getOrder() {
		return 0;
	}

	/**
	 * Modifies the provided elemental application builder and returns the same instance provided
	 * to this method.
	 *
	 * @param application The elemental application builder instance to modify.
	 */
	default ElementalApplication.Builder modifyApplication(ElementalApplication.Builder application) {
		return application;
	}

	/**
	 * {@return whether this {@code ElementModifyingComponent} should modify the provided
	 * {@link ElementalInfusionComponent}}
	 *
	 * <p>When {@code true} is returned, {@link #modifyApplication()} and {@link #getSymbol()} are
	 * called and their results are included.
	 *
	 * @param component The elemental infusion component to be modified.
	 */
	default boolean shouldModify(ElementalInfusionComponent component) {
		return true;
	}

	@Override
	default int compareTo(ElementModifyingComponent o) {
		return Integer.compare(this.getOrder(), o.getOrder());
	}
}
