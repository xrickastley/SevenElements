package io.github.xrickastley.sevenelements.entity;

import org.jspecify.annotations.Nullable;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Base class for all <i>special</i> entities for Seven Elements that need to be living entities,
 * specifically, those participating in reactions.
 */
public sealed abstract class SevenElementsLivingEntity
	extends LivingEntity
	implements ISevenElementsEntity
	permits DendroCoreEntity
{
	protected SevenElementsLivingEntity(EntityType<? extends LivingEntity> entityType, Level world) {
		super(entityType, world);
	}

	@Override
	public int getAge() {
		return this.tickCount;
	}

	@Override
	public HumanoidArm getMainArm() {
		return HumanoidArm.LEFT;
	}

	@Override
	public void setPose(Pose pose) {
		super.setPose(Pose.STANDING);
	}

	@Override
	public Pose getPose() {
		return Pose.STANDING;
	}

	@Override
	public void setItemSlot(EquipmentSlot slot, ItemStack stack) {}

	@Override
	public ItemStack getItemBySlot(EquipmentSlot slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public void forceAddEffect(MobEffectInstance newEffect, @Nullable Entity source) {}

	@Override
	public boolean addEffect(MobEffectInstance effect, Entity source) {
		return false;
	}

	@Override
	public void kill(ServerLevel world) {
		this.remove(RemovalReason.KILLED);
	}

	@Override
	public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean canCollideWith(Entity other) {
		return false;
	}

	@Override
	public boolean canBeCollidedWith(Entity entity) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void push(Entity entity) {}

	@Override
	public void knockback(double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect) {}

	static {
		ElementComponent.denyElementsFor(SevenElementsLivingEntity.class);
	}
}
