package io.github.xrickastley.sevenelements.entity;

import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifier.ModifierType;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalAttributes;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction.SpecialReactionStrengthContext;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.entity.util.EntityUtils;
import io.github.xrickastley.sevenelements.registry.SevenElementsDamageTypes;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class MoondriftRockEntity extends Projectile {
	private static final double VELOCITY_MAGNITUDE = 0.75;
	private static final double REFERENCE_DISTANCE = 5;
	private static final double STEER_RESPONSIVENESS = 0.5;

	private final Set<UUID> owners;
	private @Nullable UUID target;

	MoondriftRockEntity(EntityType<? extends Projectile> entityType, Level world) {
		this(entityType, world, null, Set.of());
	}

	MoondriftRockEntity(EntityType<? extends Projectile> entityType, Level world, LivingEntity target, Set<LivingEntity> owners) {
		super(entityType, world);

		this.noPhysics = true;
		this.target = EntityUtils.getUuidFromEntity(target);
		this.owners = EntityUtils.toUuidSet(owners);
	}

	@Override
	protected void defineSynchedData(Builder builder) {}

	@Override
	protected void readAdditionalSaveData(ValueInput view) {
		super.readAdditionalSaveData(view);

		final DataReadView readView = DataReadView.wrap(view);

		this.target = readView.getNullable("Target", UUIDUtil.CODEC);
		readView.overwrite("Owners", UUIDUtil.CODEC_LINKED_SET, this.owners);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput view) {
		super.addAdditionalSaveData(view);

		final DataWriteView writeView = DataWriteView.wrap(view);

		writeView.putNullable("Target", this.target, UUIDUtil.CODEC);
		writeView.putNullable("Owners", this.owners, UUIDUtil.CODEC_LINKED_SET);
	}

	@Override
	public void tick() {
		super.tick();

		if (this.getTarget() == null && !this.level().isClientSide())
			this.target = ElementalReaction.createAoEContext()
				.of(this, 12)
				.onlyValid()
				.ignored(this.getOwner(), EntityUtils.toEntitySet(this.level(), this.owners))
				.stream()
				.findFirst()
				.map(Entity::getUUID)
				.orElse(null);

		final Vec3 v = this.calculateVelocity();

		if (v.length() <= 0)
			return;

		final Vec3 newPos = this.position().add(v);

		this.setPosRaw(newPos.x, newPos.y, newPos.z);
		this.lookAtTarget();

		if (this.getTarget() == null)
			return;

		if (!this.getTarget().getBoundingBox().inflate(0.3).contains(this.position()))
			return;

		this.hitTargetOrDeflectSelf(new EntityHitResult(this.getTarget(), this.position()));
	}

	@Override
	protected void onHitBlock(BlockHitResult blockHitResult) {}

	@Override
	protected void onHitEntity(EntityHitResult entityHitResult) {
		final Entity target = entityHitResult.getEntity();

		if (target != this.getTarget() || !(this.level() instanceof final ServerLevel world)) return;

		final SpecialReactionStrengthContext strengthContext = ElementalReactions.LUNAR_CRYSTALLIZE.getIndirectSpecialReactionStrength(this.getContributors(world), world);

		final ElementalDamageSource source = new ElementalDamageSource(
			this.level()
				.damageSources()
				.source(SevenElementsDamageTypes.MOONDRIFT_ROCK, this),
			ElementalApplication.builder()
				.element(Element.GEO)
				.gaugeUnits(0.0)
				.attributes(ElementalAttributes.MOONSIGN),
			InternalCooldownContext.ofNone(this)
		).disableModifierTypes(ModifierType.DMG_BONUS, ModifierType.BASE_REACTION_COEFFICIENT, ModifierType.REACTION_DMG_BONUS);
		source.sevenelements$isCrit(strengthContext.isCrit());

		target.hurtServer(world, source, strengthContext.strength());

		this.kill(world);
	}

	@Override
	protected boolean canHitEntity(Entity entity) {
		return super.canHitEntity(entity) && entity == this.getTarget();
	}

	private Vec3 calculateVelocity() {
		final LivingEntity target = this.getTarget();

		if (target == null) {
			if (this.getDeltaMovement().equals(Vec3.ZERO)) {
				final double pitch = this.getXRot() * (Math.PI / 180.0);
				final double yaw = this.getYRot() * (Math.PI / 180.0);
				final Vec3 direction = new Vec3(
					-Math.sin(yaw) * Math.cos(pitch),
					-Math.sin(pitch),
					Math.cos(yaw) * Math.cos(pitch)
				);

				this.setDeltaMovement(direction.scale(MoondriftRockEntity.VELOCITY_MAGNITUDE));
			}

			return this.getDeltaMovement();
		}

		final Vec3 d = target.position()
			.add(0, target.getBbHeight() * 0.5, 0)
			.subtract(this.position());

		final Vec3 v = d.normalize();

		Vec3 newVelocity;

		if (this.getDeltaMovement().length() == 0) {
			newVelocity = v.scale(MoondriftRockEntity.VELOCITY_MAGNITUDE);
		} else {
			final Vec3 u = this.getDeltaMovement().normalize();
			final double theta = Math.acos(Math.clamp(u.dot(v), -1.0, 1.0));
			final double alpha = MoondriftRockEntity.STEER_RESPONSIVENESS * (MoondriftRockEntity.REFERENCE_DISTANCE / (d.length() + MoondriftRockEntity.REFERENCE_DISTANCE)) * theta;

			final Vec3 n = u.cross(v).normalize();
			final Vec3 uNew = u.scale(Math.cos(alpha)).add(n.cross(u).scale(Math.sin(alpha)));

			newVelocity = uNew.scale(MoondriftRockEntity.VELOCITY_MAGNITUDE);
		}

		this.setDeltaMovement(newVelocity);
		this.needsSync = true;

		return newVelocity;
	}

	private @Nullable LivingEntity getTarget() {
		return EntityUtils.getEntityFromUuid(this.level(), this.target, LivingEntity.class);
	}

	@Override
	protected double getDefaultGravity() {
		return 0;
	}

	public Set<LivingEntity> getContributors(ServerLevel world) {
		return EntityUtils.toEntitySet(world, owners, LivingEntity.class);
	}

	void lookAtTarget() {
		if (this.getTarget() == null)
			return;

		final Vec3 velocity = this.getDeltaMovement();

		this.setYRot((float) Mth.wrapDegrees(Mth.atan2(velocity.x, velocity.z) * 180.0f / Math.PI));
		this.setXRot((float) Mth.wrapDegrees(Mth.atan2(velocity.y, velocity.length()) * 180.0f / Math.PI));

		if (this.yRotO == 0)
			this.yRotO = this.getYRot();

		if (this.xRotO == 0)
			this.xRotO = this.getXRot();
	}
}
