package io.github.xrickastley.sevenelements.entity;

import com.google.common.base.Predicates;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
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

		final BlockPos blockPos = this.getVelocityAffectingPos();
		final float slipperiness = this.getEntityWorld().getBlockState(blockPos).getBlock().getSlipperiness();
		final float friction = this.isOnGround() ? slipperiness * 0.91F : 0.91F;

		this.move(MovementType.SELF, this.getVelocity());

		if (!this.ignoreFriction)
			this.setVelocity(this.getVelocity().multiply(friction, 0.98, friction));
	}

	@Override
	public int getAge() {
		return this.age;
	}

	@Override
	protected double getGravity() {
		return EntityAttributes.GRAVITY.value().getDefaultValue();
	}

	@Override
	protected void applyGravity() {
		double gravity = this.getFinalGravity();

		if (gravity != 0.0)
			this.setVelocity(this.getVelocity().add(0.0, -gravity, 0.0));
	}

	protected void killOldEntities(int maxRadius, int maxForRadius) {
		if (!(this.getEntityWorld() instanceof final ServerWorld world)) return;

		final Box box = Box.of(this.getLerpedPos(1f), maxRadius, maxRadius, maxRadius);
		final List<LunarThundercloudEntity> entities = this.getEntityWorld().getEntitiesByClass(LunarThundercloudEntity.class, box, Predicates.alwaysTrue());

		if (entities.size() <= 1) return;

		entities.sort(Comparator.comparing(LunarThundercloudEntity::getAge).reversed());

		final Queue<LunarThundercloudEntity> queue = new LinkedList<>(entities);

		while (queue.peek() != null && queue.size() > maxForRadius)
			queue.remove().kill(world);
	}

	@Override
	public boolean damage(ServerWorld world, DamageSource source, float amount) {
		return false;
	}

	@Override
	public void setVelocity(Vec3d velocity) {
		if (this.affectedByExternalVelocity)
			super.setVelocity(velocity);
	}

	/**
	 * A protected version of {@link Entity#setVelocity(double, double, double)}, to be mainly used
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
		this.setVelocityInternal(new Vec3d(x, y, z));
	}

	/**
	 * A protected version of {@link Entity#setVelocity(Vec3d)}, to be mainly used by instances of
	 * the class.
	 *
	 * <p>This bypasses {@code setVelocity}, preventing external modifications to the velocity done
	 * by events such as explosions and knockback while permitting internal velocity modification.
	 *
	 * @param velocity The velocity as a {@link Vec3d} instance.
	 */
	protected void setVelocityInternal(Vec3d velocity) {
		super.setVelocity(velocity);
	}

	@Override
	public boolean isCollidable(Entity entity) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void pushAwayFrom(Entity entity) {}
}
