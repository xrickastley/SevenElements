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
import io.github.xrickastley.sevenelements.factory.SevenElementsSoundEvents;
import io.github.xrickastley.sevenelements.registry.SevenElementsEntityTypeTags;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.DataHelper;

import net.minecraft.entity.AnimationState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Ownable;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.DataTracker.Builder;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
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
	private @Nullable LivingEntity owner;
	private @Nullable UUID ownerUuid;

	CrystallizeShardEntity(EntityType<? extends Entity> entityType, World world) {
		this(entityType, world, null, ElementalReactions.PYRO_CRYSTALLIZE.getReactionStrength(world), null);
	}

	public CrystallizeShardEntity(EntityType<? extends Entity> entityType, World world, Element element, double shieldHealth) {
		this(entityType, world, element, shieldHealth, null);
	}

	public CrystallizeShardEntity(EntityType<? extends Entity> entityType, World world, Element element, double shieldHealth, @Nullable LivingEntity owner) {
		super(entityType, world);

		this.shieldHealth = shieldHealth;
		this.owner = owner;
		this.ownerUuid = ClassInstanceUtil.mapOrNull(owner, LivingEntity::getUuid);

		this.getDataTracker()
			.set(ELEMENT, JavaScriptUtil.nullishCoalesing(element, Element.GEO));
	}

	/**
	 * Gets the element of this {@code CrystallizeShardEntity}.
	 */
	public @Nullable Element getElement() {
		return this.getDataTracker().get(ELEMENT);
	}

	@Override
	public int getMaxDuration() {
		return CrystallizeShardEntity.MAX_DURATION;
	}

	@Override
	public @Nullable LivingEntity getOwner() {
		if (this.owner == null)
			this.owner = this.getEntityFromUuid(this.ownerUuid, LivingEntity.class);
		
		return this.owner;
	}

	@Override
	protected void initDataTracker(Builder builder) {
		builder.add(ELEMENT, Element.GEO);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putDouble("ShieldHealth", this.shieldHealth);
		DataHelper.putOptional(nbt, "Element", Element.CODEC, this.dataTracker.get(ELEMENT));
		DataHelper.putOptional(nbt, NbtCompound::putUuid, "Owner", this.ownerUuid);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		this.shieldHealth = nbt.getDouble("ShieldHealth");

		DataHelper.getOptional(nbt, "Element", Element.CODEC)
			.ifPresent(e -> this.dataTracker.set(ELEMENT, e));

		this.ownerUuid = DataHelper.getOptional(nbt, NbtCompound::getUuid, "Owner");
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
		if (this.getWorld().isClient || this.age < PICKUP_DELAY) return;

		final List<LivingEntity> entities = ElementalReaction.getEntitiesInAoE(this, 1.0, e -> !e.getType().isIn(SevenElementsEntityTypeTags.IGNORED_TARGETS));
		final @Nullable LivingEntity owner = this.getOwner();

		@Nullable LivingEntity target = null;

		if (this.age > MAX_DURATION) {
			this.remove(RemovalReason.KILLED);
		} else if (this.age <= OWNER_PRIORITY_DURATION && entities.contains(owner)) {
			target = owner;
		} else if (this.owner == null || this.age > OWNER_PRIORITY_DURATION) {
			target = entities
				.stream()
				.min(Comparator.comparingDouble(this::distanceTo))
				.orElse(null);
		}

		if (target == null) return;

		final ElementComponent component = ElementComponent.KEY.get(target);

		component.setCrystallizeShield(this.dataTracker.get(ELEMENT), this.shieldHealth);

		this.getWorld()
			.playSound(null, this.getBlockPos(), SevenElementsSoundEvents.CRYSTALLIZE_SHIELD, SoundCategory.PLAYERS, 1.0f, 1.0f);

		this.remove(RemovalReason.KILLED);
	}
}
