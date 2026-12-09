package io.github.xrickastley.sevenelements.component.interfaces;

import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.element.ElementalApplication;

import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;

/**
 * An interface for data components that modify the elemental application inflicted by the item
 * with the {@link ElementalInfusionComponent}.
 */
public interface ElementModifyingComponent extends Comparable<ElementModifyingComponent> {
	public static void register(ComponentKey<? extends ElementModifyingComponent> key) {
		ElementModifyingComponentImpl.addComponent(key);
	}

	/**
	 * {@return the valid element modifying components for the provided {@code holder}}
	 *
	 * @param stack The component holder to get valid element modifying components for.
	 */
	public static Stream<? extends ElementModifyingComponent> getComponents(ItemStack stack) {
		return ElementModifyingComponentImpl.getComponentsOf(stack);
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
