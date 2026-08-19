package io.github.xrickastley.sevenelements.entity;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Base class for all <i>special</i> entities for Seven Elements that don't need to be living 
 * entities.
 */
public abstract sealed class SevenElementsEntity
	extends Entity
	implements ISevenElementsEntity
	permits CrystallizeShardEntity, LunarThundercloudEntity
{
	protected SevenElementsEntity(EntityType<? extends Entity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	public void tick() {
		super.tick();

		final Vec3d newPos = this.getPos().add(this.getVelocity());

		this.setPos(newPos.x, newPos.y, newPos.z);
	}

	@Override
	public int getAge() {
		return this.age;
	}

	@Override
	protected double getGravity() {
		return EntityAttributes.GENERIC_GRAVITY.value().getDefaultValue();
	}

	protected final @Nullable Entity getEntityFromUuid(UUID uuid) {
		return this.getWorld() instanceof final ServerWorld world
			? world.getEntity(uuid)
			: null;
	}

	protected final <T extends Entity> @Nullable T getEntityFromUuid(UUID uuid, Class<T> instanceOf) {
		return this.getWorld() instanceof final ServerWorld world
			? ClassInstanceUtil.castOrNull(world.getEntity(uuid), instanceOf)
			: null;
	}
}
