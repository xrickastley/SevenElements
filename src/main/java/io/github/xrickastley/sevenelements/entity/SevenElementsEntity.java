package io.github.xrickastley.sevenelements.entity;

import com.google.common.base.Predicates;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Base class for all <i>special</i> entities for Seven Elements that don't need to be living
 * entities.
 */
public abstract sealed class SevenElementsEntity
	extends Entity
	implements ISevenElementsEntity
	permits CrystallizeShardEntity, LunarThundercloudEntity, MoondriftFormationEntity
{
	protected SevenElementsEntity(EntityType<? extends Entity> entityType, Level world) {
		super(entityType, world);
	}

	/**
	 * When {@code true}, <b>all</b> changes to velocity must be done via
	 * {@link #setVelocityInternal}, as all changes to velocity made through
	 * {@link Entity#setVelocity} are ignored.
	 */
	protected boolean affectedByExternalVelocity = true;
	protected boolean ignoreFriction = false;

	@Override
	public void tick() {
		super.tick();

		this.applyGravity();

		final BlockPos blockPos = this.getBlockPosBelowThatAffectsMyMovement();
		final float slipperiness = this.level().getBlockState(blockPos).getBlock().getFriction();
		final float friction = this.onGround() ? slipperiness * 0.91F : 0.91F;

		this.move(MoverType.SELF, this.getDeltaMovement());

		if (!this.ignoreFriction)
			this.setDeltaMovement(this.getDeltaMovement().multiply(friction, 0.98, friction));
	}

	@Override
	public int getAge() {
		return this.tickCount;
	}

	@Override
	protected double getDefaultGravity() {
		return Attributes.GRAVITY.value().getDefaultValue();
	}

	@Override
	protected void applyGravity() {
		double gravity = this.getGravity();

		if (gravity != 0.0)
			this.setDeltaMovement(this.getDeltaMovement().add(0.0, -gravity, 0.0));
	}

	protected void killOldEntities(int maxRadius, int maxForRadius) {
		if (!(this.level() instanceof final ServerLevel world)) return;

		final AABB box = AABB.ofSize(this.getPosition(1f), maxRadius, maxRadius, maxRadius);
		final List<LunarThundercloudEntity> entities = this.level().getEntitiesOfClass(LunarThundercloudEntity.class, box, Predicates.alwaysTrue());

		if (entities.size() <= 1) return;

		entities.sort(Comparator.comparing(LunarThundercloudEntity::getAge).reversed());

		final Queue<LunarThundercloudEntity> queue = new LinkedList<>(entities);

		while (queue.peek() != null && queue.size() > maxForRadius)
			queue.remove().kill(world);
	}

	@Override
	public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
		return false;
	}

	@Override
	public void setDeltaMovement(Vec3 velocity) {
		if (this.affectedByExternalVelocity)
			super.setDeltaMovement(velocity);
	}

	/**
	 * A protected version of {@link Entity#setDeltaMovement(double, double, double)}, to be mainly used
	 * by instances of the class.
	 *
	 * <p>This bypasses {@code setVelocity}, preventing external modifications to the velocity done
	 * by events such as explosions and knockback while permitting internal velocity modification.
	 *
	 * @param x The x-component of the velocity.
	 * @param y The y-component of the velocity.
	 * @param z The z-component of the velocity.
	 */
	protected void setVelocityInternal(double x, double y, double z) {
		this.setVelocityInternal(new Vec3(x, y, z));
	}

	/**
	 * A protected version of {@link Entity#setDeltaMovement(Vec3)}, to be mainly used by instances of
	 * the class.
	 *
	 * <p>This bypasses {@code setVelocity}, preventing external modifications to the velocity done
	 * by events such as explosions and knockback while permitting internal velocity modification.
	 *
	 * @param velocity The velocity as a {@link Vec3} instance.
	 */
	protected void setVelocityInternal(Vec3 velocity) {
		super.setDeltaMovement(velocity);
	}

	@Override
	public boolean canBeCollidedWith(Entity entity) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void push(Entity entity) {}
}
