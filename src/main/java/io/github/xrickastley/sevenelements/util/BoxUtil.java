package io.github.xrickastley.sevenelements.util;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public final class BoxUtil {
	public static Box multiply(Box box, double factor) {
		return BoxUtil.multiply(box, factor, factor, factor);
	}

	public static Box multiply(Box box, double x, double y, double z) {
		final double centerX = (box.minX + box.maxX) / 2;
		final double centerY = (box.minY + box.maxY) / 2;
		final double centerZ = (box.minZ + box.maxZ) / 2;

		final double halfExtentX = ((box.maxX - box.minX) / 2) * x;
		final double halfExtentY = ((box.maxY - box.minY) / 2) * y;
		final double halfExtentZ = ((box.maxZ - box.minZ) / 2) * z;

		return new Box(centerX - halfExtentX, centerY - halfExtentY, centerZ - halfExtentZ, centerX + halfExtentX, centerY + halfExtentY, centerZ + halfExtentZ);
	}

	public static boolean isColliding(Box box, Box other) {
		return box.minX <= other.maxX && box.maxX >= other.minX
			&& box.minY <= other.maxY && box.maxY >= other.minY
			&& box.minZ <= other.maxZ && box.maxZ >= other.minZ;
	}

	public static Vec3d randomPos(final Box box) {
		final Random RANDOM = Random.create();

		return new Vec3d(
			MathHelper.nextDouble(RANDOM, box.minX, box.maxX),
			MathHelper.nextDouble(RANDOM, box.minY, box.maxY),
			MathHelper.nextDouble(RANDOM, box.minZ, box.maxZ)
		);
	}
}
