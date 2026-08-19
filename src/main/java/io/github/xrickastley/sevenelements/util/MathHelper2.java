package io.github.xrickastley.sevenelements.util;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class MathHelper2 {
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
			.filter(Predicate.not(Functions.composePredicate(world::getBlockState, blockPredicate)))
			.findFirst();
	}

	public static boolean inRange(double value, double start, double end) {
		return start <= value && value <= end;
	}
}
