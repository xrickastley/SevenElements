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
import io.github.xrickastley.sevenelements.util.serialization.DataSerializer;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;
import io.github.xrickastley.sevenelements.util.serialization.SerializationContext;

import net.minecraft.entity.AnimationState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Ownable;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.data.DataTracker.Builder;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class CrystallizeShardEntity
	extends SevenElementsEntity
	implements Ownable
{
	private static final int PICKUP_DELAY = 10;
	private static final int OWNER_PRIORITY_DURATION = 150;
	private static final int MAX_DURATION = 150;

	private static final TrackedData<Element> ELEMENT = DataTracker.registerData(CrystallizeShardEntity.class, SevenElementsTrackedDataHandlerRegistry.ELEMENT);

	public final AnimationState idleAnimationState = new AnimationState();
	private double shieldHealth;
	private @Nullable UUID owner;

	CrystallizeShardEntity(EntityType<? extends Entity> entityType, World world) {
		this(entityType, world, null, world instanceof final ServerWorld serverWorld ? ElementalReactions.PYRO_CRYSTALLIZE.getReactionStrength(serverWorld) : 1, null);
	}

	public CrystallizeShardEntity(EntityType<? extends Entity> entityType, World world, Element element, double shieldHealth) {
		this(entityType, world, element, shieldHealth, null);
	}

	public CrystallizeShardEntity(EntityType<? extends Entity> entityType, World world, Element element, double shieldHealth, @Nullable LivingEntity owner) {
		super(entityType, world);

		this.shieldHealth = shieldHealth;
		this.owner = ClassInstanceUtil.mapOrNull(owner, LivingEntity::getUuid);
		this.noClip = false;

		this.getDataTracker()
			.set(CrystallizeShardEntity.ELEMENT, JavaScriptUtil.nullishCoalesing(element, Element.GEO));
	}

	/**
	 * Gets the element of this {@code CrystallizeShardEntity}.
	 */
	public @Nullable Element getElement() {
		return this.getDataTracker().get(CrystallizeShardEntity.ELEMENT);
	}

	@Override
	public int getMaxDuration() {
		return CrystallizeShardEntity.MAX_DURATION;
	}

	@Override
	public @Nullable LivingEntity getOwner() {
		return EntityUtils.getEntityFromUuid(this.getWorld(), this.owner, LivingEntity.class);
	}

	@Override
	protected void initDataTracker(Builder builder) {
		builder.add(CrystallizeShardEntity.ELEMENT, Element.GEO);
	}

	public static CrystallizeShardEntity create(ServerWorld world, @Nullable LivingEntity owner, Element element, Vec3d pos, SpawnReason reason) {
		return SevenElementsEntityType.CRYSTALLIZE_SHARD.create(
			world,
			shard -> {
				shard.getDataTracker().set(ELEMENT, element);
				shard.owner = ClassInstanceUtil.mapOrNull(owner, LivingEntity::getUuid);
			},
			MathHelper2.asBlockPos(pos),
			reason,
			true,
			false
		);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		final DataWriteView writeView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.writer();

		writeView.putDouble("ShieldHealth", this.shieldHealth);
		writeView.putNullable("Element", this.dataTracker.get(CrystallizeShardEntity.ELEMENT), Element.CODEC);
		writeView.putNullable("Owner", this.owner, Uuids.INT_STREAM_CODEC);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		final DataReadView readView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.reader();

		this.shieldHealth = readView.getDouble("ShieldHealth");
		readView.overwrite("Element", Element.CODEC, this.getDataTracker(), CrystallizeShardEntity.ELEMENT);
		this.owner = readView.getNullable("Owner", Uuids.INT_STREAM_CODEC);
	}

	@Override
	public void tick() {
		super.tick();

		this.idleAnimationState.startIfNotRunning(this.age);
		this.checkCrystallizeShield();
	}

	@Override
	public boolean collidesWith(Entity other) {
		return other instanceof CrystallizeShardEntity;
	}

	private void checkCrystallizeShield() {
		if (this.getWorld().isClient || this.age < CrystallizeShardEntity.PICKUP_DELAY) return;

		final @Nullable LivingEntity owner = this.getOwner();
		final List<LivingEntity> entities = ElementalReaction.createAoEContext(LivingEntity.class)
			.of(this, 1.0)
			.onlyValid()
			.get();

		@Nullable LivingEntity target = null;

		if (this.age > CrystallizeShardEntity.MAX_DURATION) {
			this.remove(RemovalReason.KILLED);
		} else if (this.age <= CrystallizeShardEntity.OWNER_PRIORITY_DURATION && entities.contains(owner)) {
			target = owner;
		} else if (owner == null || this.age > CrystallizeShardEntity.OWNER_PRIORITY_DURATION) {
			target = entities
				.stream()
				.min(Comparator.comparingDouble(this::distanceTo))
				.orElse(null);
		}

		if (target == null) return;

		final ElementComponent component = ElementComponent.KEY.get(target);

		component.setCrystallizeShield(this.dataTracker.get(CrystallizeShardEntity.ELEMENT), this.shieldHealth);

		this.getWorld()
			.playSound(null, this.getBlockPos(), SevenElementsSoundEvents.CRYSTALLIZE_SHIELD, SoundCategory.PLAYERS, 1.0f, 1.0f);

		this.remove(RemovalReason.KILLED);
	}
}
