package io.github.xrickastley.sevenelements.entity;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Arm;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/**
 * Base class for all <i>special</i> entities for Seven Elements that need to be living entities,
 * specifically, those participating in reactions.
 */
public sealed abstract class SevenElementsLivingEntity
	extends LivingEntity
	implements ISevenElementsEntity
	permits DendroCoreEntity
{
	protected SevenElementsLivingEntity(EntityType<? extends LivingEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	public int getAge() {
		return this.age;
	}

	@Override
	public Arm getMainArm() {
		return Arm.LEFT;
	}

	@Override
	public void setPose(EntityPose pose) {
		super.setPose(EntityPose.STANDING);
	}

	@Override
	public EntityPose getPose() {
		return EntityPose.STANDING;
	}

	@Override
	public Iterable<ItemStack> getArmorItems() {
		return DefaultedList.of();
	}

	@Override
	public void equipStack(EquipmentSlot slot, ItemStack stack) {}

	@Override
	public ItemStack getEquippedStack(EquipmentSlot slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canHaveStatusEffect(StatusEffectInstance effect) {
		return false;
	}

	@Override
	public boolean addStatusEffect(StatusEffectInstance effect, Entity source) {
		return false;
	}

	@Override
	public void kill() {
		this.remove(RemovalReason.KILLED);
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean collidesWith(Entity other) {
		return false;
	}

	@Override
	public boolean isCollidable() {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void pushAwayFrom(Entity entity) {}

	@Override
	public void takeKnockback(double strength, double x, double z) {}

	protected final @Nullable Entity getEntityFromUuid(UUID uuid) {
		return this.getWorld() instanceof final ServerWorld world
			? world.getEntity(uuid)
			: null;
	}

	protected final <T extends Entity> @Nullable T getEntityFromUuid(UUID uuid, Class<T> instanceOf) {
		return this.getWorld() instanceof final ServerWorld world
			? ClassInstanceUtil.castOrNull(world.getEntity(uuid), instanceOf)
			: null;
	}

	static {
		ElementComponent.denyElementsFor(SevenElementsLivingEntity.class);
	}
}
