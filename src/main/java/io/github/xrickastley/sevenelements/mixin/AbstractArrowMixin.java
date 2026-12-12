package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.util.JavaScriptUtil;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin extends Projectile {
	private AbstractArrowMixin(EntityType<? extends Projectile> entityType, Level world) {
		super(entityType, world);

		throw new AssertionError();
	}

	@Shadow
	private @Nullable ItemStack firedFromWeapon = null;

	@Shadow
	protected abstract ItemStack getPickupItem();

	@Shadow
	public abstract boolean isCritArrow();

	@Inject(
		method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V",
		at = @At("CTOR_HEAD")
	)
	private void setElementalInfusion$1(EntityType<?> type, LivingEntity owner, Level world, ItemStack stack, ItemStack shotFrom, CallbackInfo ci) {
		this.sevenelements$setOriginStack(shotFrom);
		this.sevenelements$setProjectileStack(stack);
	}

	@Inject(
		method = "<init>(Lnet/minecraft/world/entity/EntityType;DDDLnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V",
		at = @At("CTOR_HEAD")
	)
	private void setElementalInfusion$2(EntityType<?> type, double x, double y, double z, Level world, ItemStack stack, ItemStack weapon, CallbackInfo ci) {
		this.sevenelements$setOriginStack(weapon);
		this.sevenelements$setProjectileStack(stack);
	}

	@Inject(
		method = "setPickupItemStack(Lnet/minecraft/world/item/ItemStack;)V",
		at = @At("TAIL")
	)
	private void setElementalInfusion$3(ItemStack stack, CallbackInfo ci) {
		this.sevenelements$setProjectileStack(stack);
	}

	@ModifyExpressionValue(
		method = "onHitEntity",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/damagesource/DamageSources;arrow(Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/damagesource/DamageSource;"
		)
	)
	private DamageSource setCritState(DamageSource original) {
		original.sevenelements$isCrit(this.isCritArrow());

		return original;
	}

	@Unique
	@Override
	public @Nullable ItemStack sevenelements$getOriginStack() {
		return JavaScriptUtil.nullishCoalesing(
			super.sevenelements$getOriginStack(),
			this.firedFromWeapon
		);
	}

	@Unique
	@Override
	public @Nullable ItemStack sevenelements$getProjectileStack() {
		return JavaScriptUtil.nullishCoalesing(
			super.sevenelements$getProjectileStack(),
			this.getPickupItem()
		);
	}
}
