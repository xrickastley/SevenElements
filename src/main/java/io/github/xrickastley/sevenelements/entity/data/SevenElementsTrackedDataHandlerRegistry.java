package io.github.xrickastley.sevenelements.entity.data;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.element.Element;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.minecraft.network.syncher.EntityDataSerializer;

public class SevenElementsTrackedDataHandlerRegistry {
	public static final EntityDataSerializer<Element> ELEMENT = EntityDataSerializer.forValueType(Element.PACKET_CODEC);

	public static void register() {
		FabricEntityDataRegistry.register(SevenElements.identifier("element"), SevenElementsTrackedDataHandlerRegistry.ELEMENT);
	}
}
