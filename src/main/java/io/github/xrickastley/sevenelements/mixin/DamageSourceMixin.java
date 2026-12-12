package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.xrickastley.sevenelements.interfaces.IDamageSource;

import net.minecraft.world.damagesource.DamageSource;

@Mixin(DamageSource.class)
public class DamageSourceMixin implements IDamageSource {
	@Unique
	private boolean sevenelements$displayDamage = true;
	@Unique
	private boolean sevenelements$isCrit = false;

	@Unique
	@Override
	public DamageSource sevenelements$shouldDisplayDamage(boolean display) {
		this.sevenelements$displayDamage = display;

		return (DamageSource)(Object) this;
	}

	@Unique
	@Override
	public DamageSource sevenelements$isCrit(boolean isCrit) {
		this.sevenelements$isCrit = isCrit;

		return (DamageSource)(Object) this;
	}

	@Unique
	@Override
	public boolean sevenelements$displayDamage() {
		return sevenelements$displayDamage;
	}

	@Unique
	@Override
	public boolean sevenelements$isCrit() {
		return this.sevenelements$isCrit;
	}
}
