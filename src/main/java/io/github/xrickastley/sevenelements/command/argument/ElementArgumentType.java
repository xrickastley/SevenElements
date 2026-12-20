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
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

public class ElementArgumentType implements SerializableArgument.ContextFree<Element> {
	private static final ElementArgumentType INSTANCE = new ElementArgumentType();
	
	public static final SerializableArgument.Type<ElementArgumentType> TYPE = SerializableArgument.singletonType(ElementArgumentType.INSTANCE);

	public static ArgumentType<Element> element() {
		return ElementArgumentType.INSTANCE.toBrigadier();
	}

	public static Element getElement(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
		return context.getArgument(name, Element.class);
	}

	@Override
	public Type<? extends SerializableArgument.ContextFree<Element>> type() {
		return ElementArgumentType.TYPE;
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

	@Override
	public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
		return SuggestionContext.suggest(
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
