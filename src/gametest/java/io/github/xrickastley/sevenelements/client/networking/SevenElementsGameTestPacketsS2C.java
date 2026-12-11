package io.github.xrickastley.sevenelements.client.networking;

import io.github.xrickastley.sevenelements.networking.PerformEntityBreakpointS2CPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.world.World;

public class SevenElementsGameTestPacketsS2C {
	public static void register() {
		ClientPlayConnectionEvents.INIT.register(SevenElementsGameTestPacketsS2C::onPlayInit);
	}

	private static void onPlayInit(ClientPlayNetworkHandler handler, MinecraftClient client) {
		ClientPlayNetworking.registerGlobalReceiver(PerformEntityBreakpointS2CPayload.ID, SevenElementsGameTestPacketsS2C::onEntityBreakpoint);
	}

	private static void onEntityBreakpoint(PerformEntityBreakpointS2CPayload payload, Context context) {
		final World world = context.player().getEntityWorld();

		payload.getEntity(world);
	}
}
