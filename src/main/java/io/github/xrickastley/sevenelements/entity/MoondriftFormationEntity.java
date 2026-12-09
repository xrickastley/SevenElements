package io.github.xrickastley.sevenelements.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.ApiStatus;

import io.github.xrickastley.sevenelements.entity.util.EntityUtils;
import io.github.xrickastley.sevenelements.util.MathHelper2;
import io.github.xrickastley.sevenelements.util.Scheduler;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataSerializer;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;
import io.github.xrickastley.sevenelements.util.serialization.SerializationContext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.data.DataTracker.Builder;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;

public final class MoondriftFormationEntity extends SevenElementsEntity {
	private static final int MAX_SUBRADIUS = 12;
	private static final int MAX_DURATION = 200;
	private static final int MAX_RADIUS = 32;
	private static final int MAX_FOR_RADIUS = 1;
	private static final int ROCK_SPAWN_DELAY = 5;

	private static final TrackedData<Integer> DURATION = DataTracker.registerData(MoondriftFormationEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private final Scheduler scheduler;
	private int triggerCount;
	private Set<UUID> contributors;

	MoondriftFormationEntity(EntityType<? extends Entity> entityType, World world) {
		super(entityType, world);

		this.scheduler = Scheduler.createManual(world);
		this.triggerCount = 0;
		this.contributors = new ObjectLinkedOpenHashSet<>();
		this.affectedByExternalVelocity = false;
	}

	@ApiStatus.Internal
	public static final MoondriftFormationEntity getOrCreate(ServerWorld world, LivingEntity target) {
		final List<MoondriftFormationEntity> moondrifts = world.getNonSpectatingEntities(MoondriftFormationEntity.class, Box.of(target.getLerpedPos(1f), MAX_RADIUS * 2, MAX_RADIUS * 2, MAX_RADIUS * 2));
		final boolean forceRespawn = moondrifts
			.stream()
			.allMatch(t -> t.distanceTo(target) > MAX_SUBRADIUS);

		if (moondrifts.isEmpty() || forceRespawn) {
			moondrifts.forEach(e -> e.kill(world));

			return SevenElementsEntityType.MOONDRIFT_FORMATION.spawn(world, MathHelper2.asBlockPos(target.getLerpedPos(1f)), SpawnReason.EVENT);
		}

		final MoondriftFormationEntity moondrift = moondrifts.getFirst();

		return moondrift;
	}

	public int getDuration() {
		return this.getDataTracker().get(MoondriftFormationEntity.DURATION);
	}

	private void setDuration(int duration) {
		this.setDuration(duration, false);
	}

	private void setDuration(int duration, boolean force) {
		this.dataTracker.set(MoondriftFormationEntity.DURATION, duration, true);
	}

	@Override
	public int getMaxDuration() {
		return MoondriftFormationEntity.MAX_DURATION;
	}

	@Override
	protected void initDataTracker(Builder builder) {
		builder.add(MoondriftFormationEntity.DURATION, 0);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		final DataReadView readView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.reader();

		this.triggerCount = readView.getInt("TriggerCount");
		readView.overwrite("Contributors", Uuids.LINKED_SET_CODEC, this.contributors);
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		final DataWriteView writeView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.writer();

		writeView.putInt("TriggerCount", this.triggerCount);
		writeView.put("Contributors", this.contributors, Uuids.LINKED_SET_CODEC);
	}

	@Override
	public void tick() {
		super.tick();

		this.scheduler.tick(this.getWorld());

		this.killOldEntities(MoondriftFormationEntity.MAX_RADIUS, MoondriftFormationEntity.MAX_FOR_RADIUS);
		this.setDuration(this.getDuration() + 1);

		if (!(this.getWorld() instanceof final ServerWorld world))
			return;

		if (this.getDuration() > MoondriftFormationEntity.MAX_DURATION)
			this.kill(world);
	}

	public void trigger(LivingEntity target, Set<LivingEntity> contributors) {
		if (!(this.getWorld() instanceof final ServerWorld world)) return;

		this.setDuration(0, true);
		this.triggerCount += 1;
		this.contributors.addAll(contributors.stream().map(Entity::getUuid).toList());

		if (triggerCount < 3) return;

		final Set<LivingEntity> finalContributors = EntityUtils.toEntitySet(this.getWorld(), this.contributors, LivingEntity.class);

		for (int i = 0; i < 3; i++) {
			final float yaw = i * 120f;
			final Vec2f clientRot = this.getRotationClient();
			final Vec2f rotation = new Vec2f(0, clientRot.y + yaw);

			this.scheduler.addRelative(3 + i * MoondriftFormationEntity.ROCK_SPAWN_DELAY, () -> {
				final MoondriftRockEntity rock = new MoondriftRockEntity(SevenElementsEntityType.MOONDRIFT_ROCK, world, target, finalContributors);

				world.spawnEntity(rock);

				rock.setPosition(MathHelper2.absoluteFromLooking(this, new Vec3d(0, 0, 5), rotation).add(0, 1, 0));
				rock.lookAtTarget();
				rock.setPitch(0);
				rock.prevPitch = 0;
			});
		}

		this.triggerCount = 0;
		this.contributors = new HashSet<>();
	}
}
