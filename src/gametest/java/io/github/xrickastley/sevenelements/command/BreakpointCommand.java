package io.github.xrickastley.sevenelements.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import io.github.xrickastley.sevenelements.networking.PerformEntityBreakpointS2CPayload;
import io.github.xrickastley.sevenelements.util.Util2;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.Entity;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class BreakpointCommand {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
			Commands
				.literal("breakpoint")
				.then(
					literal("entity")
					.then(
						argument("entity", EntityArgument.entity())
						.executes(BreakpointCommand::breakpointEntity)
					)
				)
		);
	}

	private static int breakpointEntity(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final Entity entity = Util2.pauseFor(() ->
			EntityArgument.getEntity(context, "entity")
		);

		if (context.getSource().isPlayer())
			ServerPlayNetworking.send(context.getSource().getPlayer(), new PerformEntityBreakpointS2CPayload(entity));

		return 1;
	}
}
