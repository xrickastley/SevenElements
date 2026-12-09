package io.github.xrickastley.sevenelements.util;

import java.time.Duration;
import java.time.Instant;

import io.github.xrickastley.sevenelements.SevenElements;

public final class Util2 {
	public static void pauseFor(Runnable runnable) {
		try {
			final Instant start = Instant.now();
			runnable.run();

			if (Duration.between(start, Instant.now()).toMillis() < 500)
				SevenElements.sublogger().warn("Did you remember to set a breakpoint here?");
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public static <T> T pauseFor(Supplier<T> supplier) {
		try {
			final Instant start = Instant.now();
			final T result = supplier.get();

			if (Duration.between(start, Instant.now()).toMillis() < 750)
				SevenElements.sublogger().warn("Did you remember to set a breakpoint here?");

			return result;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@FunctionalInterface
	public interface Runnable {
	    /**
	     * Runs this operation.
	     */
	    void run() throws Exception;
	}

	@FunctionalInterface
	public interface Supplier<T> {
	    /**
	     * Runs this operation.
	     */
	    T get() throws Exception;
	}
}
