package io.github.xrickastley.sevenelements.entity.data;

import io.github.xrickastley.sevenelements.element.Element;

import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;

public class SevenElementsTrackedDataHandlerRegistry {
	public static final TrackedDataHandler<Element> ELEMENT = TrackedDataHandler.ofEnum(Element.class);

	static {
		TrackedDataHandlerRegistry.register(ELEMENT);
	}
}
