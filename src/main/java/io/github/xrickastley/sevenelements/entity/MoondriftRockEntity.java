package io.github.xrickastley.sevenelements.entity;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction.SpecialReactionStrengthContext;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.DataHelper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker.Builder;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Uuids;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class MoondriftRockEntity extends ProjectileEntity {
	private static final double VELOCITY_MAGNITUDE = 0.75;
	private static final double REFERENCE_DISTANCE = 5;
	private static final double STEER_RESPONSIVENESS = 0.5;

	private final Set<UUID> owners;
	private @Nullable LivingEntity target;
	private @Nullable UUID targetUuid;

	MoondriftRockEntity(EntityType<? extends ProjectileEntity> entityType, World world) {
		this(entityType, world, null, Set.of());
	}

	MoondriftRockEntity(EntityType<? extends ProjectileEntity> entityType, World world, LivingEntity target, Set<LivingEntity> owners) {
		super(entityType, world);

		this.noClip = true;
		this.target = target;
		this.targetUuid = ClassInstanceUtil.mapOrNull(target, Entity::getUuid);
		this.owners = owners
			.stream()
			.map(LivingEntity::getUuid)
			.collect(Collectors.toCollection(HashSet::new));
	}

	@Override
	protected void initDataTracker(Builder builder) {}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);

		this.targetUuid = DataHelper.getOptional(nbt, "Target", Uuids.INT_STREAM_CODEC).orElse(null);
		DataHelper.overwrite(nbt, "Owners", Uuids.SET_CODEC, this.owners);
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);

		DataHelper.putOptional(nbt, "Target", Uuids.INT_STREAM_CODEC, this.targetUuid);
		DataHelper.putOptional(nbt, "Owners", Uuids.SET_CODEC, this.owners);
	}

	@Override
	public void tick() {
		super.tick();

		if (this.getTarget() == null && !this.getWorld().isClient)
			this.target = ElementalReaction
				.getEntitiesInAoE(this, 12)
				.stream()
				.filter(e -> e != this.getOwner() && !this.owners.contains(e.getUuid()) && ElementalReaction.isValidTarget(e))
				.min(Comparator.comparingDouble(e -> e.distanceTo(this)))
				.orElse(null);

		final Vec3d v = this.calculateVelocity();

		if (v.length() <= 0)
			return;
		
		final Vec3d newPos = this.getPos().add(v);

		this.setPos(newPos.x, newPos.y, newPos.z);
		this.lookAtTarget();

		if (this.getTarget() == null)
			return;

		if (!this.getTarget().getBoundingBox().expand(0.3).contains(this.getPos()))
			return;
		
		this.hitOrDeflect(new EntityHitResult(this.getTarget(), this.getPos()));
	}

	@Override
	protected void onBlockHit(BlockHitResult blockHitResult) {}

	@Override
	protected void onEntityHit(EntityHitResult entityHitResult) {
		final Entity target = entityHitResult.getEntity();

		if (target != this.getTarget() || !(this.getWorld() instanceof final ServerWorld world)) return;

		final SpecialReactionStrengthContext strengthContext = ElementalReactions.LUNAR_CRYSTALLIZE.getIndirectSpecialReactionStrength(this.getOriginEntities(world), world);

		final ElementalDamageSource source = new ElementalDamageSource(
			this.getWorld()
				.getDamageSources()
				.create(SevenElementsDamageTypes.MOONDRIFT_ROCK, this),
			ElementalApplication.builder()
				.element(Element.GEO)
				.gaugeUnits(0.0)
				.attributes(ElementalAttributes.MOONSIGN),
			InternalCooldownContext.ofNone(this)
		).disableModifierTypes(ModifierType.DMG_BONUS, ModifierType.BASE_REACTION_COEFFICIENT, ModifierType.REACTION_DMG_BONUS);
		source.sevenelements$isCrit(strengthContext.isCrit());

		target.damage(source, strengthContext.strength());

		this.kill();
	}

	@Override
	protected boolean canHit(Entity entity) {
		return super.canHit(entity) && entity == this.getTarget();
	}

	private Vec3d calculateVelocity() {
		if (this.target == null) {
			if (this.getVelocity().equals(Vec3d.ZERO)) {
				final double pitch = this.getPitch() * (Math.PI / 180.0);
				final double yaw = this.getYaw() * (Math.PI / 180.0);
				final Vec3d direction = new Vec3d(
					-Math.sin(yaw) * Math.cos(pitch),
					-Math.sin(pitch),
					Math.cos(yaw) * Math.cos(pitch)
				);

				this.setVelocity(direction.multiply(MoondriftRockEntity.VELOCITY_MAGNITUDE));
			}

			return this.getVelocity();
		}

		final Vec3d d = this.target.getPos()
			.add(0, this.target.getHeight() * 0.5, 0)
			.subtract(this.getPos());

		final Vec3d v = d.normalize();

		Vec3d newVelocity;

		if (this.getVelocity().length() == 0) {
			newVelocity = v.multiply(MoondriftRockEntity.VELOCITY_MAGNITUDE);
		} else {
			final Vec3d u = this.getVelocity().normalize();
			final double theta = Math.acos(MathHelper.clamp(u.dotProduct(v), -1.0, 1.0));
			final double alpha = MoondriftRockEntity.STEER_RESPONSIVENESS * (MoondriftRockEntity.REFERENCE_DISTANCE / (d.length() + MoondriftRockEntity.REFERENCE_DISTANCE)) * theta;

			final Vec3d n = u.crossProduct(v).normalize();
			final Vec3d uNew = u.multiply(Math.cos(alpha)).add(n.crossProduct(u).multiply(Math.sin(alpha)));

			newVelocity = uNew.multiply(MoondriftRockEntity.VELOCITY_MAGNITUDE);
		}

		this.setVelocity(newVelocity);
		this.velocityDirty = true;

		return newVelocity;
	}

	private LivingEntity getTarget() {
		if (this.target != null)
			return this.target;
		
		return this.target = (this.getWorld() instanceof final ServerWorld world && this.targetUuid != null
			? ClassInstanceUtil.castOrNull(world.getEntity(this.targetUuid), LivingEntity.class)
			: null);
	}

	@Override
	protected double getGravity() {
		return 0;
	}

	public Set<LivingEntity> getOriginEntities(ServerWorld world) {
		return owners
			.stream()
			.<LivingEntity>mapMulti((uuid, consumer) -> ClassInstanceUtil.ifInstanceOf(world.getEntity(uuid), LivingEntity.class, consumer))
			.collect(Collectors.toCollection(HashSet::new));
	}

	void lookAtTarget() {
		if (this.getTarget() == null)
			return;

		final Vec3d velocity = this.getVelocity();

		this.setYaw((float) MathHelper.wrapDegrees(MathHelper.atan2(velocity.x, velocity.z) * 180.0f / Math.PI));
		this.setPitch((float) MathHelper.wrapDegrees(MathHelper.atan2(velocity.y, velocity.length()) * 180.0f / Math.PI));

		if (this.prevYaw == 0)
			this.prevYaw = this.getYaw();

		if (this.prevPitch == 0)
			this.prevPitch = this.getPitch();
	}
}
