package io.github.xrickastley.sevenelements.util;

import org.joml.Matrix3x2fStack;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;

/**
 * A simple utility class that rescales coordinate components from a provided origin resolution to
 * the current scaled resolution as given by {@link MinecraftClient#getWindow()}.
 */
public class ScreenRescaler {
	private final int originalX;
	private final int originalY;

	public ScreenRescaler(int originalX, int originalY) {
		this.originalX = originalX;
		this.originalY = originalY;
	}

	private Window getClientWindow() {
		return MinecraftClient.getInstance().getWindow();
	}

	/**
	 * {@return the rescaled x coordinate value based on the current window width and origin x dimension length}
	 * @param x The coordinate to rescale.
	 */
	public float rescaleX(int x) {
		return (x / (float) this.originalX) * this.getClientWindow().getScaledWidth();
	}

	/**
	 * {@return the rescaled y coordinate value based on the current window width and origin y dimension length}
	 * @param y The coordinate to rescale.
	 */
	public float rescaleY(int y) {
		return (y / (float) this.originalY) * this.getClientWindow().getScaledHeight();
	}

	/**
	 * {@return the rescaled value based on the rescaling factor}
	 * @param value The value to rescale.
	 */
	public float rescale(float value) {
		return value * this.getRescaleFactor();
	}

	/**
	 * {@return the rescaling factor for whole elements}
	 *
	 * This is the maximum of either {@code windowX / originalX} or {@code windowY / originalY}.
	 */
	public float getRescaleFactor() {
		final Window window = this.getClientWindow();
		final double scaleFactor = window.getScaleFactor();

		return (float) Math.max(
			(window.getScaledWidth() * scaleFactor) / this.originalX,
			(window.getScaledHeight() * scaleFactor) / this.originalY
		);
	}

	/**
	 * Applies a matrix translation based on the rescaled values of {@code x} and {@code y}.
	 * @param matrices The matrix stack to apply a translation on.
	 * @param x The x coordinate based on the original x dimension.
	 * @param y The y coordinate based on the original y dimension.
	 */
	public void applyTranslate(MatrixStack matrices, int x, int y) {
		matrices.translate(this.rescaleX(x), this.rescaleY(y), 0);
	}

	/**
	 * Applies a matrix translation based on the rescaled values of {@code x} and {@code y}.
	 * @param matrices The matrix stack to apply a translation on.
	 * @param x The x coordinate based on the original x dimension.
	 * @param y The y coordinate based on the original y dimension.
	 */
	public void applyTranslate(Matrix3x2fStack matrices, int x, int y) {
		matrices.translate(this.rescaleX(x), this.rescaleY(y));
	}

	/**
	 * Applies a matrix scale based on the rescale factor.
	 * @param matrices The matrix stack to apply a scale on.
	 * @param scale The scale applied to the rescale factor.
	 */
	public void applyScale(MatrixStack matrices, float scale) {
		final float finalScale = scale * this.getRescaleFactor();

		matrices.scale(finalScale, finalScale, finalScale);
	}

	/**
	 * Applies a matrix scale based on the rescale factor.
	 * @param matrices The matrix stack to apply a scale on.
	 * @param scale The scale applied to the rescale factor.
	 */
	public void applyScale(Matrix3x2fStack matrices, float scale) {
		final float finalScale = scale * this.getRescaleFactor();

		matrices.scale(finalScale, finalScale);
	}
}
