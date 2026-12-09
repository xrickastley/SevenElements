package io.github.xrickastley.sevenelements.util;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import io.github.xrickastley.sevenelements.util.functions.QuadConsumer;
import io.github.xrickastley.sevenelements.util.functions.TriConsumer;

public final class Consumers {
	@SafeVarargs
	public static <T> Consumer<T> ordered(Consumer<? super T>... consumers) {
		return t -> Stream.of(consumers).forEach(p -> p.accept(t));
	}

	public static <T, R> Consumer<T> from(Function<T, R> fn) {
		return fn::apply;
	}

	public static <T, R> Runnable runnable(Consumer<T> consumer, T value) {
		return () -> consumer.accept(value);
	}

	public static <A, B> Consumer<A> map(Function<A, B> fn1, Consumer<B> consumer) {
		return a -> consumer.accept(fn1.apply(a));
	}

	public static <A, B, C> Consumer<A> map(Function<A, B> fn1, Function<B, C> fn2, Consumer<C> consumer) {
		return a -> consumer.accept(fn2.compose(fn1).apply(a));
	}

	public static <A, B, C, D> Consumer<A> map(Function<A, B> fn1, Function<B, C> fn2, Function<C, D> fn3, Consumer<D> consumer) {
		return a -> consumer.accept(fn3.compose(fn2.compose(fn1)).apply(a));
	}

	public static <T, U> Consumer<T> with(BiConsumer<T, U> consumer, U value) {
		return t -> consumer.accept(t, value);
	}

	public static <T, U, V> Consumer<T> with(TriConsumer<T, U, V> consumer, U u, V v) {
		return t -> consumer.accept(t, u, v);
	}

	public static <T, U, V, W> Consumer<T> with(QuadConsumer<T, U, V, W> consumer, U u, V v, W w) {
		return t -> consumer.accept(t, u, v, w);
	}
}
