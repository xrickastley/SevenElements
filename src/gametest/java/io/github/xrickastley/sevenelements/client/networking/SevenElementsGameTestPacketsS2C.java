package io.github.xrickastley.sevenelements.client.networking;

import io.github.xrickastley.sevenelements.networking.PerformEntityBreakpointS2CPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.world.World;

public class SevenElementsGameTestPacketsS2C {
	public static void register() {
		ClientPlayConnectionEvents.INIT.register(SevenElementsGameTestPacketsS2C::onPlayInit);
	}

	private static void onPlayInit(ClientPlayNetworkHandler handler, MinecraftClient client) {
		ClientPlayNetworking.registerReceiver(PerformEntityBreakpointS2CPayload.ID.Type(), SevenElementsGameTestPacketsS2C::onEntityBreakpoint);
	}

	private static void onEntityBreakpoint(PerformEntityBreakpointS2CPayload payload, ClientPlayerEntity player, PacketSender sender) {
		final World world = player.getWorld();

		payload.getEntity(world);
	}
}
