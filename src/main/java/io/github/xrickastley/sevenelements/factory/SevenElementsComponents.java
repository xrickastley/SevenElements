package io.github.xrickastley.sevenelements.factory;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementalAttributeComponent;
import io.github.xrickastley.sevenelements.component.ElementalAttunementComponent;
import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;

import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class SevenElementsComponents {
	public static final ComponentType<ElementalAttributeComponent> ELEMENTAL_ATTRIBUTE_COMPONENT
		 = ComponentType.<ElementalAttributeComponent>builder()
		 	.codec(ElementalAttributeComponent.CODEC)
			.build();

	public static final ComponentType<ElementalAttunementComponent> ELEMENTAL_ATTUNEMENT_COMPONENT
		 = ComponentType.<ElementalAttunementComponent>builder()
		 	.codec(ElementalAttunementComponent.CODEC)
			.build();

	public static final ComponentType<ElementalInfusionComponent> ELEMENTAL_INFUSION_COMPONENT
		 = ComponentType.<ElementalInfusionComponent>builder()
		 	.codec(ElementalInfusionComponent.CODEC)
			.build();

	public static void register() {
		register("elemental_attribute", SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT);
		register("elemental_attunement", SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT);
		register("elemental_infusion", SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);
	}

	public static void register(String id, ComponentType<?> componentType) {
		Registry.register(Registries.DATA_COMPONENT_TYPE, SevenElements.identifier(id), componentType);
	}
}
