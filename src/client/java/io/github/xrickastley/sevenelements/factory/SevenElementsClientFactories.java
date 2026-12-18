package io.github.xrickastley.sevenelements.factory;

import io.github.xrickastley.sevenelements.gui.screen.SevenElementsMenuScreens;
import io.github.xrickastley.sevenelements.renderer.entity.SevenElementsEntityRenderers;

public class SevenElementsClientFactories {
	public static void registerAll() {
		SevenElementsEntityRenderers.register();
		SevenElementsMenuScreens.register();
	}
}
