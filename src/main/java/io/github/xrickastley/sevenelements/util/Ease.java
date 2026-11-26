package io.github.xrickastley.sevenelements.util;

import net.minecraft.util.math.MathHelper;

@FunctionalInterface
public interface Ease {
	public static final Ease LINEAR			= (x -> x);
	public static final Ease IN_SINE		= (x -> 1 - Math.cos((x * Math.PI) / 2));
	public static final Ease OUT_SINE		= (x -> Math.sin((x * Math.PI) / 2));
	public static final Ease IN_OUT_SINE	= (x -> -(Math.cos(Math.PI * x) - 1) / 2);
	public static final Ease IN_QUAD		= (x -> x * x);
	public static final Ease OUT_QUAD		= (x -> 1 - Math.pow(1 - x, 2));
	public static final Ease IN_OUT_QUAD	= (x -> x < 0.5 ? 2 * x * x : 1 - Math.pow(-2 * x + 2, 2) / 2);
	public static final Ease IN_CUBIC		= (x -> x * x * x);
	public static final Ease OUT_CUBIC		= (x -> 1 - Math.pow(1 - x, 3));
	public static final Ease IN_OUT_CUBIC	= (x -> x < 0.5 ? 4 * x * x * x : 1 - Math.pow(-2 * x + 2, 3) / 2);
	public static final Ease IN_QUART		= (x -> x * x * x * x);
	public static final Ease OUT_QUART		= (x -> 1 - Math.pow(1 - x, 4));
	public static final Ease IN_OUT_QUART	= (x -> x < 0.5 ? 8 * x * x * x * x : 1 - Math.pow(-2 * x + 2, 4) / 2);

	public double apply(double range);

	default int lerp(double delta, int start, int end) {
		return (int) this.lerp(delta, (double) start, end);
	}

	default float lerp(double delta, float start, float end) {
		return (float) this.lerp(delta, (double) start, end);
	}

	default double lerp(double delta, double start, double end) {
		return MathHelper.lerp(this.apply(delta), start, end);
	}



	default int getLerpProgress(double value, int start, int end) {
		return (int) this.getLerpProgress(value, (double) start, end);
	}

	default float getLerpProgress(double value, float start, float end) {
		return (float) this.getLerpProgress(value, (double) start, end);
	}

	default double getLerpProgress(double value, double start, double end) {
		return this.apply(
			MathHelper.clamp(MathHelper.getLerpProgress(value, start, end), 0, 1)
		);
	}



	default int clampedLerp(double delta, int start, int end) {
		return (int) this.clampedLerp(delta, (double) start, end);
	}
	
	default float clampedLerp(double delta, float start, float end) {
		return (float) this.clampedLerp(delta, (double) start, end);
	}

	default double clampedLerp(double delta, double start, double end) {
		return MathHelper.lerp(this.apply(MathHelper.clamp(delta, 0, 1)), start, end);
	}



	default int clampedLerpProgress(double value, int start, int end) {
		return (int) this.clampedLerpProgress(value, (double) start, end);
	}

	default float clampedLerpProgress(double value, float start, float end) {
		return (float) this.clampedLerpProgress(value, (double) start, end);
	}

	default double clampedLerpProgress(double value, double start, double end) {
		return this.apply(
			MathHelper.clamp(MathHelper.getLerpProgress(value, start, end), 0, 1)
		);
	}
}
