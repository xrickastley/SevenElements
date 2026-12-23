package io.github.xrickastley.sevenelements.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(ThrowableItemProjectile.class)
public abstract class ThrowableItemProjectileMixin
	extends ThrowableProjectile 
	implements ItemSupplier 
{
	public ThrowableItemProjectileMixin(final EntityType<? extends ThrowableItemProjectile> type, final Level level) {
		super(type, level);
	}

	@Override
	public @Nullable ItemStack sevenelements$getOriginStack() {
		return this.getItem();
	}

	@Override
	public @Nullable ItemStack sevenelements$getProjectileStack() {
		return this.getItem();
	}
}
