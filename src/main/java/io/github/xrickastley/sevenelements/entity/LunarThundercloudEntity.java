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
import io.github.xrickastley.sevenelements.util.serialization.DataSerializer;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;
import io.github.xrickastley.sevenelements.util.serialization.SerializationContext;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.data.DataTracker.Builder;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.EntityTrackerEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class LunarThundercloudEntity extends SevenElementsEntity {
	private static final int MAX_DURATION = 120;
	public static final int MAX_SUBRADIUS = 12;
	private static final int MAX_RADIUS = 32;
	private static final int MAX_FOR_RADIUS = 1;
	private static final int DISTANCE_FROM_GROUND = 5;
	private static final double LENIENCY_MULTIPLIER = 0.2;
	private static final double MAX_SPEED = 0.5;

	private Vec3d targetPos;
	private int duration;
	private long createdAt;

	LunarThundercloudEntity(EntityType<? extends Entity> entityType, World world) {
		super(entityType, world);

		this.createdAt = world.getTime();
		this.affectedByExternalVelocity = false;
		this.ignoreFriction = true;
	}

	@ApiStatus.Internal
	public static final LunarThundercloudEntity createOrMove(ServerWorld world, LivingEntity target) {
		final List<LunarThundercloudEntity> thunderclouds = world.getNonSpectatingEntities(LunarThundercloudEntity.class, Box.of(target.getLerpedPos(1f), MAX_RADIUS * 2, MAX_RADIUS * 2, MAX_RADIUS * 2));
		final boolean forceRespawn = thunderclouds
			.stream()
			.allMatch(t -> t.distanceTo(target) > MAX_SUBRADIUS);

		if (thunderclouds.isEmpty() || forceRespawn) {
			thunderclouds.forEach(e -> e.kill(world));

			return SevenElementsEntityType.LUNAR_THUNDERCLOUD.spawn(world, MathHelper2.asBlockPos(target.getLerpedPos(1f)), SpawnReason.EVENT);
		}

		final LunarThundercloudEntity thundercloud = thunderclouds.getFirst();

		thundercloud.setBaseTargetPos(target.getPos());

		return thundercloud;
	}

	public Vec3d getGroundPos() {
		final Vec3d pos = this.getPos();

		return MathHelper2
			.scan(this.getWorld(), this.getBlockPos(), new Vec3i(0, -1, 0), BlockState::isAir, s -> this.getWorld().getBottomY() <= s.getY())
			.map(blockPos -> new Vec3d(pos.x, blockPos.getY() + 1, pos.z))
			.orElse(pos);
	}

	@SafeVarargs
	private List<LivingEntity> getTargets(Predicate<? super LivingEntity>... targetPredicates) {
		return ElementalReaction.createAoEContext(LivingEntity.class)
			.of(this.getGroundPos(), this.getWorld(), 2.5, targetPredicates)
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
	protected void initDataTracker(Builder builder) {}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		final DataReadView readView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.reader();

		this.targetPos = readView.getOptional("TargetPos", Vec3d.CODEC).orElse(this.targetPos);
		this.duration = readView.getInt("Duration");
		this.createdAt = readView.getLong("CreatedAt");
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		final DataWriteView writeView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.writer();

		writeView.putNullable("TargetPos", this.targetPos, Vec3d.CODEC);
		writeView.putInt("Duration", this.duration);
		writeView.putLong("CreatedAt", this.createdAt);
	}

	@Override
	public Packet<ClientPlayPacketListener> createSpawnPacket(EntityTrackerEntry entityTrackerEntry) {
		return super.createSpawnPacket(entityTrackerEntry);
	}

	@Override
	public void tick() {
		super.tick();

		this.killOldEntities(LunarThundercloudEntity.MAX_RADIUS, LunarThundercloudEntity.MAX_FOR_RADIUS);
		this.duration++;

		if (!(this.getWorld() instanceof final ServerWorld world)) {
			final World world = this.getWorld();
			final Vec3d pos = this.getPos().add(0, 0.5, 0);
			final Vec3d delta = new Vec3d(0.8, 0.25, 0.8);
			final float speed = 0f;

			for (int i = 0; i < 4; ++i) {
				double randX = random.nextGaussian() * delta.x;
				double randY = random.nextGaussian() * delta.y;
				double randZ = random.nextGaussian() * delta.z;
				double velX = random.nextGaussian() * speed;
				double velY = random.nextGaussian() * speed;
				double velZ = random.nextGaussian() * speed;

				world.addParticle(SevenElementsParticleTypes.LUNAR_THUNDERCLOUDS.getType(), false, true, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
			}

			return;
		}

		if (this.duration > LunarThundercloudEntity.MAX_DURATION)
			this.kill(world);

		Vec3d targetPos = JavaScriptUtil.nullishCoalesing(this.targetPos, this.getPos());

		if (this.getTargets().isEmpty()) {
			final @Nullable Vec3d closestEntityPos = ElementalReaction.createAoEContext(LivingEntity.class)
				.of(this.getGroundPos(), world, LunarThundercloudEntity.MAX_SUBRADIUS, this::isValidTarget)
				.stream()
				.min(Comparator.comparingDouble(e -> e.distanceTo(this)))
				.map(Entity::getPos)
				.orElse(null);

			targetPos = JavaScriptUtil.nullishCoalesing(closestEntityPos, targetPos);
		}

		this.setBaseTargetPos(targetPos);

		if (!Box.of(this.targetPos, LENIENCY_MULTIPLIER, LENIENCY_MULTIPLIER, LENIENCY_MULTIPLIER).contains(this.getPos()))
			this.setVelocityToTargetPos();
		else
			this.setVelocityInternal(new Vec3d(0, 0, 0));

		if ((world.getTime() - this.createdAt) % ((TickingElementalReaction) ElementalReactions.LUNAR_CHARGED).getCooldown() == 0)
			this.trigger();
	}

	public void reset() {
		this.duration = 0;
	}

	@Override
	protected double getGravity() {
		return 0;
	}

	private void setBaseTargetPos(Vec3d pos) {
		this.targetPos = MathHelper2
			.scan(this.getWorld(), MathHelper2.asBlockPos(pos), new Vec3i(0, -1, 0), BlockState::isAir, s -> this.getWorld().getBottomY() <= s.getY())
			.map(blockPos -> new Vec3d(pos.x, blockPos.getY() + DISTANCE_FROM_GROUND + 1, pos.z))
			.orElse(pos);
	}

	private void setVelocityToTargetPos() {
		this.setVelocityInternal(
			this.targetPos
				.subtract(this.getPos())
				.normalize()
				.multiply(LunarThundercloudEntity.MAX_SPEED)
		);
	}
}
