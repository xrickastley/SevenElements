package io.github.xrickastley.sevenelements;

import com.mojang.brigadier.CommandDispatcher;

import io.github.xrickastley.sevenelements.command.BreakpointCommand;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.SharedConstants;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public class SevenElementsGameTestMain implements ModInitializer {
	@Override
	public void onInitialize() {
		if (SharedConstants.isDevelopment)
			CommandRegistrationCallback.EVENT.register(SevenElementsGameTestMain::onCommandRegistration);
	}

	private static void onCommandRegistration(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {
		BreakpointCommand.register(dispatcher);
	}
}
