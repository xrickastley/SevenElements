package io.github.xrickastley.sevenelements.entity;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import com.google.common.base.Predicates;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Base class for all <i>special</i> entities for Seven Elements that don't need to be living 
 * entities.
 */
public abstract sealed class SevenElementsEntity
	extends Entity
	implements ISevenElementsEntity
	permits CrystallizeShardEntity, LunarThundercloudEntity, MoondriftFormationEntity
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

	protected void killOldEntities(int maxRadius, int maxForRadius) {
		if (!(this.getWorld() instanceof ServerWorld)) return;

		final Box box = Box.of(this.getLerpedPos(1f), maxRadius, maxRadius, maxRadius);
		final List<LunarThundercloudEntity> entities = this.getWorld().getEntitiesByClass(LunarThundercloudEntity.class, box, Predicates.alwaysTrue());

		if (entities.size() <= 1) return;

		entities.sort(Comparator.comparing(LunarThundercloudEntity::getAge).reversed());

		final Queue<LunarThundercloudEntity> queue = new LinkedList<>(entities);

		while (queue.peek() != null && queue.size() > maxForRadius)
			queue.remove().kill();
	}
}
