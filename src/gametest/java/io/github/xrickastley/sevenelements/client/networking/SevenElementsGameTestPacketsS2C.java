package io.github.xrickastley.sevenelements.client.networking;

import io.github.xrickastley.sevenelements.networking.PerformEntityBreakpointS2CPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.level.Level;

public class SevenElementsGameTestPacketsS2C {
	public static void register() {
		ClientPlayConnectionEvents.INIT.register(SevenElementsGameTestPacketsS2C::onPlayInit);
	}

	private static void onPlayInit(ClientPacketListener handler, Minecraft client) {
		ClientPlayNetworking.registerGlobalReceiver(PerformEntityBreakpointS2CPayload.ID, SevenElementsGameTestPacketsS2C::onEntityBreakpoint);
	}

	private static void onEntityBreakpoint(PerformEntityBreakpointS2CPayload payload, Context context) {
		final Level world = context.player().level();

		payload.getEntity(world);
	}
}
