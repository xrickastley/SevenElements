package io.github.xrickastley.sevenelements;

import com.mojang.brigadier.CommandDispatcher;

import io.github.xrickastley.sevenelements.command.BreakpointCommand;
import io.github.xrickastley.sevenelements.networking.PerformEntityBreakpointS2CPayload;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.SharedConstants;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public class SevenElementsGameTestMain implements ModInitializer {
	@Override
	public void onInitialize() {
		if (SharedConstants.isDevelopment)
			CommandRegistrationCallback.EVENT.register(SevenElementsGameTestMain::onCommandRegistration);

		this.registerS2CPayloads();
	}

	private void registerS2CPayloads() {
		final PayloadTypeRegistry<RegistryByteBuf> registry = PayloadTypeRegistry.playS2C();

		registry.register(PerformEntityBreakpointS2CPayload.ID, PerformEntityBreakpointS2CPayload.CODEC);
	}

	private static void onCommandRegistration(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {
		BreakpointCommand.register(dispatcher);
	}
}
