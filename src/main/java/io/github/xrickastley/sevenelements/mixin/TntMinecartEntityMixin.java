package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;

@Mixin(TntMinecartEntity.class)
public class TntMinecartEntityMixin {
	@ModifyExpressionValue(
		method = "damage",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/damage/DamageSources;explosion(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;)Lnet/minecraft/entity/damage/DamageSource;"
		)
	)
	private DamageSource considerCriticalArrows(DamageSource original, @Local ProjectileEntity projectileEntity) {
		if (projectileEntity instanceof final PersistentProjectileEntity persistentProjectileEntity)
			original.sevenelements$isCrit(persistentProjectileEntity.isCritical());

		return original;
	}
}
