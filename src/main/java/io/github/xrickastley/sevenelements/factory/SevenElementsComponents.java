package io.github.xrickastley.sevenelements.factory;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.ElementalAttributeComponent;
import io.github.xrickastley.sevenelements.component.ElementalAttunementComponent;
import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;

import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;

public class SevenElementsComponents {
	public static final DataComponentType<ElementalAttributeComponent> ELEMENTAL_ATTRIBUTE_COMPONENT
		 = DataComponentType.<ElementalAttributeComponent>builder()
		 	.persistent(ElementalAttributeComponent.CODEC)
			.build();

	public static final DataComponentType<ElementalAttunementComponent> ELEMENTAL_ATTUNEMENT_COMPONENT
		 = DataComponentType.<ElementalAttunementComponent>builder()
		 	.persistent(ElementalAttunementComponent.CODEC)
			.build();

	public static final DataComponentType<ElementalInfusionComponent> ELEMENTAL_INFUSION_COMPONENT
		 = DataComponentType.<ElementalInfusionComponent>builder()
		 	.persistent(ElementalInfusionComponent.CODEC)
			.build();

	public static void register() {
		register("elemental_attribute", SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT);
		register("elemental_attunement", SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT);
		register("elemental_infusion", SevenElementsComponents.ELEMENTAL_INFUSION_COMPONENT);
	}

	public static void register(String id, DataComponentType<?> componentType) {
		Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, SevenElements.identifier(id), componentType);
	}

	static {
		ItemComponentTooltipProviderRegistry.addAfter(DataComponents.TRIM, SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT);
		ItemComponentTooltipProviderRegistry.addAfter(SevenElementsComponents.ELEMENTAL_ATTRIBUTE_COMPONENT, SevenElementsComponents.ELEMENTAL_ATTUNEMENT_COMPONENT);
	}
}
