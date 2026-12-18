package io.github.xrickastley.sevenelements.gui.screen;

import java.util.Objects;

import io.github.xrickastley.sevenelements.gui.screen.ingame.ElementalInfusionScreen;
import io.github.xrickastley.sevenelements.screen.SevenElementsScreenHandlers;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class SevenElementsMenuScreens {
	public static void register() {
		register(SevenElementsScreenHandlers.ELEMENTAL_INFUSION_SCREEN_HANDLER, ElementalInfusionScreen::new);
	}

	private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(final MenuType<? extends M> type, final MenuScreens.ScreenConstructor<M, U> factory) {
		Registry.register(BuiltInClientRegistries.MENU_SCREEN, SevenElementsMenuScreens.menuTypeKey(type), factory);
	}

	private static ResourceKey<MenuScreens.ScreenConstructor<?, ?>> menuTypeKey(final MenuType<?> type) {
		return ResourceKey.create(ClientRegistries.MENU_SCREEN, Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type), () -> "Unregistered menu type: " + type));
	}
}
