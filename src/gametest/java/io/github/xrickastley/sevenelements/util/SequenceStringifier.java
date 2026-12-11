package io.github.xrickastley.sevenelements.util;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SequenceStringifier {
	private static final Map<Class<?>, Function<Object, Object>> STRINGIFIERS = new HashMap<>();

	private static <T> String stringifyElement(T element) {
		return SequenceStringifier.STRINGIFIERS
			.entrySet()
			.stream()
			.filter(entry -> entry.getKey().isInstance(element))
			.findFirst()
			.map(Map.Entry::getValue)
			.orElse(Function.identity())
			.apply(element)
			.toString();
	}

	public static <T> String stringify(T[] array) {
		return SequenceStringifier.stringify(Stream.of(array));
	}

	public static <T> String stringify(Collection<T> collection) {
		return SequenceStringifier.stringify(collection.stream());
	}

	public static <T> String stringify(Stream<T> stream) {
		return "[" + stream
			.map(SequenceStringifier::stringifyElement)
			.collect(Collectors.joining(", ")) + "]";
	}

	public static <T extends Object> void register(Class<T> objectClass, Function<T, Object> toParsableString) {
		SequenceStringifier.STRINGIFIERS.put(objectClass, ClassInstanceUtil.cast(toParsableString));
	}
}
