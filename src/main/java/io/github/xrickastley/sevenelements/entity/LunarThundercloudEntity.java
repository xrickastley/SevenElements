package io.github.xrickastley.sevenelements.entity;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.element.reaction.base.TickingElementalReaction;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.util.Consumers;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.MathHelper2;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;

import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class LunarThundercloudEntity extends SevenElementsEntity {
	private static final int MAX_DURATION = 120;
	public static final int MAX_SUBRADIUS = 12;
	private static final int MAX_RADIUS = 32;
	private static final int MAX_FOR_RADIUS = 1;
	private static final int DISTANCE_FROM_GROUND = 5;
	private static final double LENIENCY_MULTIPLIER = 0.2;
	private static final double MAX_SPEED = 0.5;

	private Vec3 targetPos;
	private int duration;
	private long createdAt;

	LunarThundercloudEntity(EntityType<? extends Entity> entityType, Level world) {
		super(entityType, world);

		this.createdAt = world.getGameTime();
		this.affectedByExternalVelocity = false;
		this.ignoreFriction = true;
	}

	@ApiStatus.Internal
	public static final LunarThundercloudEntity createOrMove(ServerLevel world, LivingEntity target) {
		final List<LunarThundercloudEntity> thunderclouds = world.getEntitiesOfClass(LunarThundercloudEntity.class, AABB.ofSize(target.getPosition(1f), MAX_RADIUS * 2, MAX_RADIUS * 2, MAX_RADIUS * 2));
		final boolean forceRespawn = thunderclouds
			.stream()
			.allMatch(t -> t.distanceTo(target) > MAX_SUBRADIUS);

		if (thunderclouds.isEmpty() || forceRespawn) {
			thunderclouds.forEach(e -> e.kill(world));

			return SevenElementsEntityType.LUNAR_THUNDERCLOUD.spawn(world, MathHelper2.asBlockPos(target.getPosition(1f)), EntitySpawnReason.EVENT);
		}

		final LunarThundercloudEntity thundercloud = thunderclouds.getFirst();

		thundercloud.setBaseTargetPos(target.position());

		return thundercloud;
	}

	public Vec3 getGroundPos() {
		final Vec3 pos = this.position();

		return MathHelper2
			.scan(this.level(), this.blockPosition(), new Vec3i(0, -1, 0), BlockState::isAir, s -> this.level().getMinY() <= s.getY())
			.map(blockPos -> new Vec3(pos.x, blockPos.getY() + 1, pos.z))
			.orElse(pos);
	}

	@SafeVarargs
	private List<LivingEntity> getTargets(Predicate<? super LivingEntity>... targetPredicates) {
		return ElementalReaction.createAoEContext(LivingEntity.class)
			.of(this.getGroundPos(), this.level(), 2.5, targetPredicates)
			.get();
	}

	private void trigger() {
		this.getTargets(this::isValidTarget)
			.stream()
			.forEach(Consumers.ordered(
				e -> ElementComponent.KEY.get(e).getTickedReactionData(ElementalReactions.LUNAR_CHARGED).clearCooldown(),
				ElementalReactions.LUNAR_CHARGED::trigger,
				ElementComponent::sync
			));
	}

	private boolean isValidTarget(LivingEntity target) {
		final ElementComponent component = ElementComponent.KEY.get(target);

		return component.hasElementalApplication(Element.HYDRO) && component.hasElementalApplication(Element.ELECTRO);
	}

	@Override
	public int getMaxDuration() {
		return LunarThundercloudEntity.MAX_DURATION;
	}

	@Override
	protected void defineSynchedData(Builder builder) {}

	@Override
	protected void readAdditionalSaveData(ValueInput view) {
		final DataReadView readView = DataReadView.wrap(view);

		this.targetPos = readView.getOptional("TargetPos", Vec3.CODEC).orElse(this.targetPos);
		this.duration = readView.getInt("Duration");
		this.createdAt = readView.getLong("CreatedAt");
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput view) {
		final DataWriteView writeView = DataWriteView.wrap(view);

		writeView.putNullable("TargetPos", this.targetPos, Vec3.CODEC);
		writeView.putInt("Duration", this.duration);
		writeView.putLong("CreatedAt", this.createdAt);
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entityTrackerEntry) {
		return super.getAddEntityPacket(entityTrackerEntry);
	}

	@Override
	public void tick() {
		super.tick();

		this.killOldEntities(LunarThundercloudEntity.MAX_RADIUS, LunarThundercloudEntity.MAX_FOR_RADIUS);
		this.duration++;

		if (!(this.level() instanceof final ServerLevel world)) {
			final Level world = this.level();
			final Vec3 pos = this.position().add(0, 0.5, 0);
			final Vec3 delta = new Vec3(0.8, 0.25, 0.8);
			final float speed = 0f;

			for (int i = 0; i < 4; ++i) {
				double randX = random.nextGaussian() * delta.x;
				double randY = random.nextGaussian() * delta.y;
				double randZ = random.nextGaussian() * delta.z;
				double velX = random.nextGaussian() * speed;
				double velY = random.nextGaussian() * speed;
				double velZ = random.nextGaussian() * speed;

				world.addParticle(SevenElementsParticleTypes.LUNAR_THUNDERCLOUDS, false, true, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
			}

			return;
		}

		if (this.duration > LunarThundercloudEntity.MAX_DURATION)
			this.kill(world);

		Vec3 targetPos = JavaScriptUtil.nullishCoalesing(this.targetPos, this.position());

		if (this.getTargets().isEmpty()) {
			final @Nullable Vec3 closestEntityPos = ElementalReaction.createAoEContext(LivingEntity.class)
				.of(this.getGroundPos(), world, LunarThundercloudEntity.MAX_SUBRADIUS, this::isValidTarget)
				.stream()
				.min(Comparator.comparingDouble(e -> e.distanceTo(this)))
				.map(Entity::position)
				.orElse(null);

			targetPos = JavaScriptUtil.nullishCoalesing(closestEntityPos, targetPos);
		}

		this.setBaseTargetPos(targetPos);

		if (!AABB.ofSize(this.targetPos, LENIENCY_MULTIPLIER, LENIENCY_MULTIPLIER, LENIENCY_MULTIPLIER).contains(this.position()))
			this.setVelocityToTargetPos();
		else
			this.setVelocityInternal(new Vec3(0, 0, 0));

		if ((world.getGameTime() - this.createdAt) % ((TickingElementalReaction) ElementalReactions.LUNAR_CHARGED).getCooldown() == 0)
			this.trigger();
	}

	public void reset() {
		this.duration = 0;
	}

	@Override
	protected double getDefaultGravity() {
		return 0;
	}

	private void setBaseTargetPos(Vec3 pos) {
		this.targetPos = MathHelper2
			.scan(this.level(), MathHelper2.asBlockPos(pos), new Vec3i(0, -1, 0), BlockState::isAir, s -> this.level().getMinY() <= s.getY())
			.map(blockPos -> new Vec3(pos.x, blockPos.getY() + DISTANCE_FROM_GROUND + 1, pos.z))
			.orElse(pos);
	}

	private void setVelocityToTargetPos() {
		this.setVelocityInternal(
			this.targetPos
				.subtract(this.position())
				.normalize()
				.scale(LunarThundercloudEntity.MAX_SPEED)
		);
	}
}
