package io.github.xrickastley.sevenelements.util;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public final class MathHelper2 {
	public static float clampedLerpProgress(float value, float start, float end) {
		return MathHelper.clamp(MathHelper.getLerpProgress(value, start, end), 0, 1);
	}

	public static double clampedLerpProgress(double value, double start, double end) {
		return MathHelper.clamp(MathHelper.getLerpProgress(value, start, end), 0, 1);
	}

	public static double endOffset(double value, double offset, double start, double end) {
		return Math.max(Math.max(value, start) - (end - offset), 0) / offset;
	}

	/**
	 * Rounds a value to the specified amount of significant figures.
	 * @param value The value to round.
	 * @param sigFigs The amount of significant figures.
	 */
	public static float roundTo(float value, int sigFigs) {
		if (sigFigs <= 0) throw new ArithmeticException("The amount of significant figures provided must be greater than 0!");

		if (value < 1) return (float) (Math.round(value * Math.pow(10, sigFigs)) / Math.pow(10, sigFigs));

		final int power = String.valueOf((int) value).length();
		final double decimal = value / Math.pow(10, power);

		return (float) (Math.round(decimal * Math.pow(10, sigFigs)) / Math.pow(10, sigFigs) * Math.pow(10, power));
	}

	/**
	 * Creates a {@code BlockPos} from the provided {@code Vec3d}.
	 *
	 * <p>This implementation ensures that the provided {@code Vec3d} relative to the world will
	 * point to the same {@code BlockPos} returned by this method.
	 *
	 * @param pos The position to turn into a {@code BlockPos}.
	 */
	public static BlockPos asBlockPos(Vec3d pos) {
		return new BlockPos((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
	}

	/**
	 * Starting from the specified {@code initialBlockPos}, continuously scan by shfiting the
	 * {@code initialBlockPos} by {@code shift} until the {@code Block} at the shifted pos
	 * fulfills the {@code blockPredicate} or until {@code posPredicate} returns {@code false}.
	 *
	 * <p>Returns either an {@code Optional} containing the {@code BlockPos} such that
	 * {@code blockPredicate.test(world.getBlockState(blockPos))} returns {@code false} or an empty
	 * {@code Optional} when {@code posPredicate.test(blockPos)} prematurely returns {@code false}.
	 *
	 * @param world The world.
	 * @param originPos The origin block pos.
	 * @param shift How much to shift by per iteration.
	 * @param blockPredicate The condition that must be fulfilled by the block at the specified position.
	 * @param posPredicate The condition that must be fulfilled for a next iteration to execute.
	 */
	public static Optional<BlockPos> scan(final World world, final BlockPos originPos, final Vec3i shift, final Predicate<BlockState> blockPredicate, final Predicate<BlockPos> posPredicate) {
		if (!blockPredicate.test(world.getBlockState(originPos)))
			return Optional.of(originPos);

		return Stream
			.iterate(
				originPos,
				posPredicate,
				blockPos -> blockPos.add(shift)
			)
			.filter(Predicate.not(Predicates.map(world::getBlockState, blockPredicate)))
			.findFirst();
	}

	public static boolean inRange(double value, double start, double end) {
		return start <= value && value <= end;
	}

	public static Vec3d absoluteFromLooking(final Entity entity, final Vec3d lookingPos) {
		return MathHelper2.absoluteFromLooking(entity, lookingPos, entity.getRotationClient());
	}

	// Taken from LookingPosArgument#toAbsolutePos
	public static Vec3d absoluteFromLooking(final Entity entity, final Vec3d lookingPos, final Vec2f rotation) {
		return MathHelper2.absoluteFromLooking(entity.getEntityPos(), lookingPos, rotation);
	}

	public static Vec3d absoluteFromLooking(final Vec3d origin, final Vec3d lookingPos, final Vec2f rotation) {
		final Vec2f vec2f = new Vec2f(MathHelper.wrapDegrees(rotation.x), MathHelper.wrapDegrees(rotation.y));

		float f = MathHelper.cos((vec2f.y + 90.0F) * 0.017453292F);
		float g = MathHelper.sin((vec2f.y + 90.0F) * 0.017453292F);
		float h = MathHelper.cos(-vec2f.x * 0.017453292F);
		float i = MathHelper.sin(-vec2f.x * 0.017453292F);
		float j = MathHelper.cos((-vec2f.x + 90.0F) * 0.017453292F);
		float k = MathHelper.sin((-vec2f.x + 90.0F) * 0.017453292F);
		Vec3d vec3d2 = new Vec3d(f * h, i, g * h);
		Vec3d vec3d3 = new Vec3d(f * j, k, g * j);
		Vec3d vec3d4 = vec3d2.crossProduct(vec3d3).multiply(-1.0);
		double d = vec3d2.x * lookingPos.z + vec3d3.x * lookingPos.y + vec3d4.x * lookingPos.x;
		double e = vec3d2.y * lookingPos.z + vec3d3.y * lookingPos.y + vec3d4.y * lookingPos.x;
		double l = vec3d2.z * lookingPos.z + vec3d3.z * lookingPos.y + vec3d4.z * lookingPos.x;
		return new Vec3d(origin.x + d, origin.y + e, origin.z + l);
	}

	/**
	 * Generates a Poisson random integer via Knuth's algorithm.
	 *
	 * <p>A "Poisson random integer" is a random non-negative integer whose probability follows
	 * the Poisson distribution with mean λ.
	 *
	 * <p>In other words, it generates random values close to the mean, which is λ.
	 *
	 * @param lambda The mean to generate a Poisson random integer from.
	 * @return A Poisson random integer.
	 */
	public static int randomPoissonInt(double lambda) {
		final double L = Math.exp(-lambda);

		int k = 0;
		double p = 1.0;
		do {
			k++;
			p *= Random.createLocal().nextDouble();
		} while (p > L);

		return k - 1;
	}
}
