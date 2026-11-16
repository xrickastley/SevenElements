package io.github.xrickastley.sevenelements.util;

import java.util.function.Function;
import java.util.function.Supplier;

public final class Suppliers {
	public static <A, B> Supplier<B> map(Supplier<A> supplier, Function<A, B> fn1) {
		return () -> fn1.apply(supplier.get());
	}

	public static <A, B, C> Supplier<C> map(Supplier<A> supplier, Function<A, B> fn1, Function<B, C> fn2) {
		return () -> fn2.apply(fn1.apply(supplier.get()));
	}

	public static <A, B, C, D> Supplier<D> map(Supplier<A> supplier, Function<A, B> fn1, Function<B, C> fn2, Function<C, D> fn3) {
		return () -> fn3.apply(fn2.apply(fn1.apply(supplier.get())));
	}
}
