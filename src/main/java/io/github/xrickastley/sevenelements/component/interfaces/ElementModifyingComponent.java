package io.github.xrickastley.sevenelements.component.interfaces;

import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.factory.SevenElementsComponents;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Functions;

import net.minecraft.component.ComponentHolder;
import net.minecraft.text.Text;

/**
 * An interface for data components that modify the elemental application inflicted by the item 
 * with the {@link ElementalInfusionComponent}.
 */
public interface ElementModifyingComponent extends Comparable<ElementModifyingComponent> {
	/**
	 * {@return the valid element modifying components for the provided {@code holder}}
	 * 
	 * @param holder The component holder to get valid element modifying components for.
	 */
	public static Stream<ElementModifyingComponent> getComponents(ComponentHolder holder) {
		final @Nullable ElementalInfusionComponent component = holder.get(SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);

		return component == null
			? Stream.empty()
			: holder
				.getComponents()
				.stream()
				.<ElementModifyingComponent>mapMulti((component2, mapper) ->
					ClassInstanceUtil.ifInstanceOf(component2.value(), ElementModifyingComponent.class, mapper)
				)
				.filter(Functions.withArgument(ElementModifyingComponent::shouldModify, component))
				.sorted();
	}

	/**
	 * {@return the symbol appended to the elemental infusion text, or {@code null} if there is 
	 * none}
	 */
	public @Nullable Text getSymbol();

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
