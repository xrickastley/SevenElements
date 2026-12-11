package io.github.xrickastley.sevenelements.entity;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReactions;
import io.github.xrickastley.sevenelements.entity.data.SevenElementsTrackedDataHandlerRegistry;
import io.github.xrickastley.sevenelements.entity.util.EntityUtils;
import io.github.xrickastley.sevenelements.factory.SevenElementsSoundEvents;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.MathHelper2;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public final class CrystallizeShardEntity
	extends SevenElementsEntity
	implements TraceableEntity
{
	private static final int PICKUP_DELAY = 10;
	private static final int OWNER_PRIORITY_DURATION = 150;
	private static final int MAX_DURATION = 150;

	private static final EntityDataAccessor<Element> ELEMENT = SynchedEntityData.defineId(CrystallizeShardEntity.class, SevenElementsTrackedDataHandlerRegistry.ELEMENT);

	public final AnimationState idleAnimationState = new AnimationState();
	private double shieldHealth;
	private @Nullable UUID owner;

	CrystallizeShardEntity(EntityType<? extends Entity> entityType, Level world) {
		this(entityType, world, null, world instanceof final ServerLevel serverWorld ? ElementalReactions.PYRO_CRYSTALLIZE.getReactionStrength(serverWorld) : 1, null);
	}

	public CrystallizeShardEntity(EntityType<? extends Entity> entityType, Level world, Element element, double shieldHealth) {
		this(entityType, world, element, shieldHealth, null);
	}

	public CrystallizeShardEntity(EntityType<? extends Entity> entityType, Level world, Element element, double shieldHealth, @Nullable LivingEntity owner) {
		super(entityType, world);

		this.shieldHealth = shieldHealth;
		this.owner = ClassInstanceUtil.mapOrNull(owner, LivingEntity::getUUID);
		this.noPhysics = false;

		this.getEntityData()
			.set(CrystallizeShardEntity.ELEMENT, JavaScriptUtil.nullishCoalesing(element, Element.GEO));
	}

	/**
	 * Gets the element of this {@code CrystallizeShardEntity}.
	 */
	public @Nullable Element getElement() {
		return this.getEntityData().get(CrystallizeShardEntity.ELEMENT);
	}

	@Override
	public int getMaxDuration() {
		return CrystallizeShardEntity.MAX_DURATION;
	}

	@Override
	public @Nullable LivingEntity getOwner() {
		return EntityUtils.getEntityFromUuid(this.level(), this.owner, LivingEntity.class);
	}

	@Override
	protected void defineSynchedData(Builder builder) {
		builder.define(CrystallizeShardEntity.ELEMENT, Element.GEO);
	}

	public static CrystallizeShardEntity create(ServerLevel world, @Nullable LivingEntity owner, Element element, Vec3 pos, EntitySpawnReason reason) {
		return SevenElementsEntityType.CRYSTALLIZE_SHARD.create(
			world,
			shard -> {
				shard.getEntityData().set(ELEMENT, element);
				shard.owner = ClassInstanceUtil.mapOrNull(owner, LivingEntity::getUUID);
			},
			MathHelper2.asBlockPos(pos),
			reason,
			true,
			false
		);
	}

	@Override
	public void addAdditionalSaveData(ValueOutput view) {
		final DataWriteView writeView = DataWriteView.wrap(view);

		writeView.putDouble("ShieldHealth", this.shieldHealth);
		writeView.putNullable("Element", this.entityData.get(CrystallizeShardEntity.ELEMENT), Element.CODEC);
		writeView.putNullable("Owner", this.owner, UUIDUtil.CODEC);
	}

	@Override
	public void readAdditionalSaveData(ValueInput view) {
		final DataReadView readView = DataReadView.wrap(view);

		this.shieldHealth = readView.getDouble("ShieldHealth");
		readView.overwrite("Element", Element.CODEC, this.getEntityData(), CrystallizeShardEntity.ELEMENT);
		this.owner = readView.getNullable("Owner", UUIDUtil.CODEC);
	}

	@Override
	public void tick() {
		super.tick();

		this.idleAnimationState.startIfStopped(this.tickCount);
		this.checkCrystallizeShield();
	}

	@Override
	public boolean canCollideWith(Entity other) {
		return other instanceof CrystallizeShardEntity;
	}

	private void checkCrystallizeShield() {
		if (this.level().isClientSide() || this.tickCount < CrystallizeShardEntity.PICKUP_DELAY) return;

		final @Nullable LivingEntity owner = this.getOwner();
		final List<LivingEntity> entities = ElementalReaction.createAoEContext(LivingEntity.class)
			.of(this, 1.0)
			.onlyValid()
			.get();

		@Nullable LivingEntity target = null;

		if (this.tickCount > CrystallizeShardEntity.MAX_DURATION) {
			this.remove(RemovalReason.KILLED);
		} else if (this.tickCount <= CrystallizeShardEntity.OWNER_PRIORITY_DURATION && entities.contains(owner)) {
			target = owner;
		} else if (owner == null || this.tickCount > CrystallizeShardEntity.OWNER_PRIORITY_DURATION) {
			target = entities
				.stream()
				.min(Comparator.comparingDouble(this::distanceTo))
				.orElse(null);
		}

		if (target == null) return;

		final ElementComponent component = ElementComponent.KEY.get(target);

		component.setCrystallizeShield(this.entityData.get(CrystallizeShardEntity.ELEMENT), this.shieldHealth);

		this.level()
			.playSound(null, this.blockPosition(), SevenElementsSoundEvents.CRYSTALLIZE_SHIELD, SoundSource.PLAYERS, 1.0f, 1.0f);

		this.remove(RemovalReason.KILLED);
	}
}
