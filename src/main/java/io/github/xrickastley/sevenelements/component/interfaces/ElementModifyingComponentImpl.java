package io.github.xrickastley.sevenelements.component.interfaces;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.item.ItemStack;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;

public class ElementModifyingComponentImpl {
	private static final List<ComponentKey<? extends ElementModifyingComponent>> COMPONENTS = new ArrayList<>();

	public static void addComponent(ComponentKey<? extends ElementModifyingComponent> key) {
		ElementModifyingComponentImpl.COMPONENTS.add(key);
	}

	static Stream<? extends ElementModifyingComponent> getComponentsOf(ItemStack stack) {
		final @Nullable ElementalInfusionComponent component = ElementalInfusionComponent.get(stack);

		return component == null
			? Stream.empty()
			: ElementModifyingComponentImpl.COMPONENTS
				.stream()
				.<ElementModifyingComponent>mapMulti((key, consumer) -> ClassInstanceUtil.ifPresentMapped(stack, key::get, consumer))
				.filter(Predicates.with(ElementModifyingComponent::shouldModify, component))
				.sorted();
	}
}
