package io.github.xrickastley.sevenelements.command.argument;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class SevenElementsArgumentTypes {
	public static void register() {
		register("elements", ElementArgumentType.TYPE);
		register("internal_cooldown_tag", InternalCooldownTagType.TYPE);
	}

	public static void register(String path, SerializableArgument.Type<?> argumentType) {
		Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, SevenElements.identifier(path), argumentType);
	}
}
