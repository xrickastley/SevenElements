package io.github.xrickastley.sevenelements.util;

import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

import io.github.xrickastley.sevenelements.util.functions.QuadPredicate;
import io.github.xrickastley.sevenelements.util.functions.TriPredicate;

public final class Predicates {
	public static <T> Predicate<T> not(Predicate<? super T> predicate) {
		return Predicate.not(predicate);
	}

	@SafeVarargs
	public static <T> Predicate<T> or(Predicate<? super T>... predicates) {
		return t -> Stream.of(predicates).anyMatch(p -> p.test(t));
	}

	@SafeVarargs
	public static <T> Predicate<T> and(Predicate<? super T>... predicates) {
		return t -> Stream.of(predicates).allMatch(p -> p.test(t));
	}

	public static <T> Predicate<T> from(Function<T, Boolean> fn) {
		return fn::apply;
	}

	public static <A, B> Predicate<A> map(Function<A, B> fn1, Predicate<B> predicate) {
		return a -> predicate.test(fn1.apply(a));
	}

	public static <A, B, C> Predicate<A> map(Function<A, B> fn1, Function<B, C> fn2, Predicate<C> predicate) {
		return a -> predicate.test(fn2.compose(fn1).apply(a));
	}

	public static <A, B, C, D> Predicate<A> map(Function<A, B> fn1, Function<B, C> fn2, Function<C, D> fn3, Predicate<D> predicate) {
		return a -> predicate.test(fn3.compose(fn2.compose(fn1)).apply(a));
	}
	
	public static <T, U> Predicate<T> with(BiPredicate<T, U> predicate, U value) {
		return t -> predicate.test(t, value);
	}

	public static <T, U, V> Predicate<T> with(TriPredicate<T, U, V> predicate, U u, V v) {
		return t -> predicate.test(t, u, v);
	}

	public static <T, U, V, W> Predicate<T> with(QuadPredicate<T, U, V, W> predicate, U u, V v, W w) {
		return t -> predicate.test(t, u, v, w);
	}
}
