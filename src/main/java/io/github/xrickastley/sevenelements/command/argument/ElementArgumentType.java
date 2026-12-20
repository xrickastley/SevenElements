package io.github.xrickastley.sevenelements.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.util.Functions;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;

public class ElementArgumentType implements ArgumentType<Element> {
	public static ElementArgumentType element() {
		return new ElementArgumentType();
	}

	public static Element getElement(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
		return context.getArgument(name, Element.class);
	}

	@Override
	public Element parse(final StringReader stringReader) throws CommandSyntaxException {
		final String string = stringReader.readUnquotedString();

		try {
			return Element.valueOf(string.toUpperCase());
		} catch (Exception e) {
			throw CommandSyntaxException.BUILT_IN_EXCEPTIONS
				.dispatcherUnknownArgument()
				.createWithContext(stringReader);
		}
	}

	public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
		return SharedSuggestionProvider.suggest(
			ElementArgumentType.map(Element.values(), Functions.map(Element::toString, String::toLowerCase)),
			builder
		);
	}

	public Collection<String> getExamples() {
		return ElementArgumentType.map(Element.values(), Functions.map(Element::toString, String::toLowerCase));
	}

	private static <T, R> List<R> map(T[] array, Function<T, R> mapper) {
		final List<R> result = new ArrayList<>();

		for (final T element : array) result.add(mapper.apply(element));

		return result;
	}
}
