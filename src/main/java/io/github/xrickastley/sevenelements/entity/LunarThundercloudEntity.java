package io.github.xrickastley.sevenelements.entity;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.function.Predicate;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import com.google.common.base.Predicates;

import io.github.xrickastley.sevenelements.component.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.element.reaction.base.TickingElementalReaction;
import io.github.xrickastley.sevenelements.factory.SevenElementsParticleTypes;
import io.github.xrickastley.sevenelements.util.DataHelper;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.MathHelper2;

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
	private static final int MAX_FOR_RADIUS = 32;
	private static final int DISTANCE_FROM_GROUND = 5;
	private static final double LENIENCY_MULTIPLIER = 0.2;
	private static final double MAX_SPEED = 0.5;

	private Vec3d targetPos;
	private int duration;
	private long createdAt;

	LunarThundercloudEntity(EntityType<? extends Entity> entityType, World world) {
		super(entityType, world);

		this.createdAt = world.getTime();
	}

	@ApiStatus.Internal
	public static final LunarThundercloudEntity createOrMove(ServerWorld world, LivingEntity target) {
		final List<LunarThundercloudEntity> thunderclouds = world.getNonSpectatingEntities(LunarThundercloudEntity.class, Box.of(target.getLerpedPos(1f), MAX_FOR_RADIUS * 2, MAX_FOR_RADIUS * 2, MAX_FOR_RADIUS * 2));
		final boolean forceRespawn = thunderclouds
			.stream()
			.allMatch(t -> t.distanceTo(target) > MAX_SUBRADIUS);

		if (thunderclouds.isEmpty() || forceRespawn) {
			thunderclouds.forEach(Entity::kill);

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

	private List<LivingEntity> getTargets(Predicate<? extends LivingEntity> targetPredicate) {
		return ElementalReaction.getEntitiesInAoE(this.getGroundPos(), this.getWorld(), 2.5, targetPredicate);
	}

	private void trigger() {
		this.getTargets(this::isValidTarget)
			.stream()
			.forEach(ElementalReactions.LUNAR_CHARGED::trigger);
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
		this.targetPos = DataHelper.getOptional(nbt, "TargetPos", Vec3d.CODEC).orElse(this.targetPos);
		this.duration = nbt.getInt("Duration");
		this.createdAt = nbt.getLong("CreatedAt");
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		DataHelper.putOptional(nbt, "TargetPos", Vec3d.CODEC, this.targetPos);
		nbt.putInt("Duration", this.duration);
		nbt.putLong("CreatedAt", this.createdAt);
	}

	@Override
	public Packet<ClientPlayPacketListener> createSpawnPacket(EntityTrackerEntry entityTrackerEntry) {
		return super.createSpawnPacket(entityTrackerEntry);
	}

	@Override
	public void tick() {
		super.tick();

		this.killOldThunderclouds();
		this.duration++;

		if (this.getWorld().isClient) {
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

				world.addParticle(SevenElementsParticleTypes.LUNAR_THUNDERCLOUDS.getType(), false, pos.x + randX, pos.y + randY, pos.z + randZ, velX, velY, velZ);
			}
			
			return;
		}

		if (this.duration > LunarThundercloudEntity.MAX_DURATION)
			this.kill();

		Vec3d targetPos = JavaScriptUtil.nullishCoalesing(this.targetPos, this.getPos());

		if (this.getTargets(Predicates.alwaysTrue()).isEmpty()) {
			final @Nullable Vec3d closestEntityPos = ElementalReaction
				.getEntitiesInAoE(this.getGroundPos(), this.getWorld(), LunarThundercloudEntity.MAX_SUBRADIUS, this::isValidTarget)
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
			this.setVelocity(new Vec3d(0, 0, 0));

		if ((this.getWorld().getTime() - this.createdAt) % ((TickingElementalReaction) ElementalReactions.LUNAR_CHARGED).getCooldown() == 0)
			this.trigger();
	}

	private void killOldThunderclouds() {
		if (!(this.getWorld() instanceof ServerWorld)) return;

		final Box box = Box.of(this.getLerpedPos(1f), LunarThundercloudEntity.MAX_FOR_RADIUS, LunarThundercloudEntity.MAX_FOR_RADIUS, LunarThundercloudEntity.MAX_FOR_RADIUS);
		final List<LunarThundercloudEntity> thunderclouds = this.getWorld().getEntitiesByClass(LunarThundercloudEntity.class, box, Predicates.alwaysTrue());

		if (thunderclouds.size() <= 1) return;

		thunderclouds.sort(Comparator.comparing(LunarThundercloudEntity::getAge).reversed());

		final Queue<LunarThundercloudEntity> queue = new LinkedList<>(thunderclouds);

		while (queue.peek() != null && queue.size() > 5)
			queue.remove().kill();
	}

	public void reset() {
		this.duration = 0;
	}

	@Override
	protected double getGravity() {
		return 0.5;
	}

	private void setBaseTargetPos(Vec3d pos) {
		this.targetPos = MathHelper2
			.scan(this.getWorld(), MathHelper2.asBlockPos(pos), new Vec3i(0, -1, 0), BlockState::isAir, s -> this.getWorld().getBottomY() <= s.getY())
			.map(blockPos -> new Vec3d(pos.x, blockPos.getY() + DISTANCE_FROM_GROUND + 1, pos.z))
			.orElse(pos);
	}

	private void setVelocityToTargetPos() {
		this.setVelocity(
			this.targetPos
				.subtract(this.getPos())
				.normalize()
				.multiply(LunarThundercloudEntity.MAX_SPEED)
		);
	}
}
