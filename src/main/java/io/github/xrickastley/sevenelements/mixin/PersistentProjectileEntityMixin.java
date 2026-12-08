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

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

@Mixin(PersistentProjectileEntity.class)
public abstract class PersistentProjectileEntityMixin extends ProjectileEntity {
	private PersistentProjectileEntityMixin(EntityType<? extends ProjectileEntity> entityType, World world) {
		super(entityType, world);

		throw new AssertionError();
	}

	@Shadow
	private @Nullable ItemStack weapon = null;

	@Shadow
	protected abstract ItemStack asItemStack();

	@Shadow
	public abstract boolean isCritical();

	@Inject(
		method = "<init>(Lnet/minecraft/entity/EntityType;Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V",
		at = @At("CTOR_HEAD")
	)
	private void setElementalInfusion$1(EntityType<?> type, LivingEntity owner, World world, ItemStack stack, ItemStack shotFrom, CallbackInfo ci) {
		this.sevenelements$setOriginStack(shotFrom);
		this.sevenelements$setProjectileStack(stack);
	}

	@Inject(
		method = "<init>(Lnet/minecraft/entity/EntityType;DDDLnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V",
		at = @At("CTOR_HEAD")
	)
	private void setElementalInfusion$2(EntityType<?> type, double x, double y, double z, World world, ItemStack stack, ItemStack weapon, CallbackInfo ci) {
		this.sevenelements$setOriginStack(weapon);
		this.sevenelements$setProjectileStack(stack);
	}

	@Inject(
		method = "setStack(Lnet/minecraft/item/ItemStack;)V",
		at = @At("TAIL")
	)
	private void setElementalInfusion$3(ItemStack stack, CallbackInfo ci) {
		this.sevenelements$setProjectileStack(stack);
	}

	@ModifyExpressionValue(
		method = "onEntityHit",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/damage/DamageSources;arrow(Lnet/minecraft/entity/projectile/PersistentProjectileEntity;Lnet/minecraft/entity/Entity;)Lnet/minecraft/entity/damage/DamageSource;"
		)
	)
	private DamageSource setCritState(DamageSource original) {
		original.sevenelements$isCrit(this.isCritical());

		return original;
	}

	@Unique
	@Override
	public @Nullable ItemStack sevenelements$getOriginStack() {
		return JavaScriptUtil.nullishCoalesing(
			super.sevenelements$getOriginStack(),
			this.weapon
		);
	}

	@Unique
	@Override
	public @Nullable ItemStack sevenelements$getProjectileStack() {
		return JavaScriptUtil.nullishCoalesing(
			super.sevenelements$getProjectileStack(),
			this.asItemStack()
		);
	}
}
