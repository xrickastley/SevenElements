package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

@Mixin(Entity.class)
public interface EntityInvoker {
	@Invoker
	private static Vec3d invokeMovementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
		throw new AssertionError("Implemented in mixin");
	}
}
