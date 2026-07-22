package io.github.xrickastley.sevenelements.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import io.github.xrickastley.sevenelements.networking.PerformEntityBreakpointS2CPayload;
import io.github.xrickastley.sevenelements.util.Util2;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class BreakpointCommand {
	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(
			CommandManager
				.literal("breakpoint")
				.then(
					literal("entity")
					.then(
						argument("entity", EntityArgumentType.entity())
						.executes(BreakpointCommand::breakpointEntity)
					)
				)
		);
	}

	private static int breakpointEntity(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		final Entity entity = Util2.pauseFor(() -> 
			EntityArgumentType.getEntity(context, "entity")
		);

		if (context.getSource().isExecutedByPlayer())
			ServerPlayNetworking.send(context.getSource().getPlayer(), new PerformEntityBreakpointS2CPayload(entity));

		return 1;
	}
}
