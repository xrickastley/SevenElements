package io.github.xrickastley.sevenelements.util.serialization;

public interface Overwritable<T extends Overwritable<T>> {
	public void overwrite(T instance);
}
