package io.github.xrickastley.sevenelements;

import io.github.xrickastley.sevenelements.client.networking.SevenElementsGameTestPacketsS2C;

import net.fabricmc.api.ClientModInitializer;

public class SevenElementsGameTestClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SevenElementsGameTestPacketsS2C.register();
	}
}
