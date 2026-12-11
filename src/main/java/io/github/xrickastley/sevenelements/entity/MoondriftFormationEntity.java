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
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;

public final class MoondriftFormationEntity extends SevenElementsEntity {
	private static final int MAX_SUBRADIUS = 12;
	private static final int MAX_DURATION = 200;
	private static final int MAX_RADIUS = 32;
	private static final int MAX_FOR_RADIUS = 1;
	private static final int ROCK_SPAWN_DELAY = 5;

	private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(MoondriftFormationEntity.class, EntityDataSerializers.INT);

	private final Scheduler scheduler;
	private int triggerCount;
	private Set<UUID> contributors;

	MoondriftFormationEntity(EntityType<? extends Entity> entityType, Level world) {
		super(entityType, world);

		this.scheduler = Scheduler.createManual(world);
		this.triggerCount = 0;
		this.contributors = new ObjectLinkedOpenHashSet<>();
		this.affectedByExternalVelocity = false;
	}

	@ApiStatus.Internal
	public static final MoondriftFormationEntity getOrCreate(ServerLevel world, LivingEntity target) {
		final List<MoondriftFormationEntity> moondrifts = world.getEntitiesOfClass(MoondriftFormationEntity.class, AABB.ofSize(target.getPosition(1f), MAX_RADIUS * 2, MAX_RADIUS * 2, MAX_RADIUS * 2));
		final boolean forceRespawn = moondrifts
			.stream()
			.allMatch(t -> t.distanceTo(target) > MAX_SUBRADIUS);

		if (moondrifts.isEmpty() || forceRespawn) {
			moondrifts.forEach(e -> e.kill(world));

			return SevenElementsEntityType.MOONDRIFT_FORMATION.spawn(world, MathHelper2.asBlockPos(target.getPosition(1f)), EntitySpawnReason.EVENT);
		}

		final MoondriftFormationEntity moondrift = moondrifts.getFirst();

		return moondrift;
	}

	public int getDuration() {
		return this.getEntityData().get(MoondriftFormationEntity.DURATION);
	}

	private void setDuration(int duration) {
		this.setDuration(duration, false);
	}

	private void setDuration(int duration, boolean force) {
		this.entityData.set(MoondriftFormationEntity.DURATION, duration, true);
	}

	@Override
	public int getMaxDuration() {
		return MoondriftFormationEntity.MAX_DURATION;
	}

	@Override
	protected void defineSynchedData(Builder builder) {
		builder.define(MoondriftFormationEntity.DURATION, 0);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput view) {
		final DataReadView readView = DataReadView.wrap(view);

		this.triggerCount = readView.getInt("TriggerCount");
		readView.overwrite("Contributors", UUIDUtil.CODEC_LINKED_SET, this.contributors);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput view) {
		final DataWriteView writeView = DataWriteView.wrap(view);

		writeView.putInt("TriggerCount", this.triggerCount);
		writeView.put("Contributors", this.contributors, UUIDUtil.CODEC_LINKED_SET);
	}

	@Override
	public void tick() {
		super.tick();

		this.scheduler.tick(this.level());

		this.killOldEntities(MoondriftFormationEntity.MAX_RADIUS, MoondriftFormationEntity.MAX_FOR_RADIUS);
		this.setDuration(this.getDuration() + 1);

		if (!(this.level() instanceof final ServerLevel world))
			return;

		if (this.getDuration() > MoondriftFormationEntity.MAX_DURATION)
			this.kill(world);
	}

	public void trigger(LivingEntity target, Set<LivingEntity> contributors) {
		if (!(this.level() instanceof final ServerLevel world)) return;

		this.setDuration(0, true);
		this.triggerCount += 1;
		this.contributors.addAll(contributors.stream().map(Entity::getUUID).toList());

		if (triggerCount < 3) return;

		final Set<LivingEntity> finalContributors = EntityUtils.toEntitySet(this.level(), this.contributors, LivingEntity.class);

		for (int i = 0; i < 3; i++) {
			final float yaw = i * 120f;
			final Vec2 clientRot = this.getRotationVector();
			final Vec2 rotation = new Vec2(0, clientRot.y + yaw);

			this.scheduler.addRelative(3 + i * MoondriftFormationEntity.ROCK_SPAWN_DELAY, () -> {
				final MoondriftRockEntity rock = new MoondriftRockEntity(SevenElementsEntityType.MOONDRIFT_ROCK, world, target, finalContributors);

				world.addFreshEntity(rock);

				rock.setPos(MathHelper2.absoluteFromLooking(this, new Vec3(0, 0, 5), rotation).add(0, 1, 0));
				rock.lookAtTarget();
				rock.setXRot(0);
				rock.xRotO = 0;
			});
		}

		this.triggerCount = 0;
		this.contributors = new HashSet<>();
	}
}
