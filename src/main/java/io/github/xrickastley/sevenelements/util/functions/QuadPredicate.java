package io.github.xrickastley.sevenelements.util.functions;

/**
 * Represents a predicate (boolean-valued function) of four arguments.
 * This is the four-arity specialization of {@link java.util.function.Predicate Predicate}.
 *
 * <p>This is a <a href="package-summary.html">functional interface</a>
 * whose functional method is {@link #test(Object, Object, Object)}.
 *
 * @param <T> the type of the first argument to the predicate
 * @param <U> the type of the second argument the predicate
 * @param <V> the type of the third argument to the predicate
 * @param <W> the type of the fourth argument to the predicate
 *
 * @see java.util.function.Predicate
 */
@FunctionalInterface
public interface QuadPredicate<T, U, V, W> {
	/**
	 * Evaluates this predicate on the given arguments.
	 *
	 * @param t the first input argument
	 * @param u the second input argument
	 * @param v the third input argument
	 * @param w the fourth input argument
	 * @return {@code true} if the input arguments match the predicate,
	 * otherwise {@code false}
	 */
	boolean test(T t, U u, V v, W w);
}
