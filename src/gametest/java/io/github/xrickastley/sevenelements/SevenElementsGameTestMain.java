package io.github.xrickastley.sevenelements;

import com.mojang.brigadier.CommandDispatcher;

import io.github.xrickastley.sevenelements.command.BreakpointCommand;
import io.github.xrickastley.sevenelements.networking.PerformEntityBreakpointS2CPayload;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class SevenElementsGameTestMain implements ModInitializer {
	@Override
	public void onInitialize() {
		if (SharedConstants.IS_RUNNING_IN_IDE)
			CommandRegistrationCallback.EVENT.register(SevenElementsGameTestMain::onCommandRegistration);

		this.registerS2CPayloads();
	}

	private void registerS2CPayloads() {
		final PayloadTypeRegistry<RegistryFriendlyByteBuf> registry = PayloadTypeRegistry.clientboundPlay();

		registry.register(PerformEntityBreakpointS2CPayload.ID, PerformEntityBreakpointS2CPayload.CODEC);
	}

	private static void onCommandRegistration(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {
		BreakpointCommand.register(dispatcher);
	}
}
