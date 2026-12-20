package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.mojang.authlib.GameProfile;

import java.util.Map;
import java.util.WeakHashMap;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.attribute.SevenElementsAttributes;
import io.github.xrickastley.sevenelements.interfaces.DamageSourceWrapper;
import io.github.xrickastley.sevenelements.interfaces.IPlayerEntity;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin
	extends LivingEntityMixin
	implements IPlayerEntity
{
	public PlayerEntityMixin(World world, BlockPos pos, float yaw, GameProfile gameProfile) {
		super(EntityType.PLAYER, world);
		throw new AssertionError();
	}

	@Shadow
	@Final
	private PlayerAbilities abilities;

	@Unique
	private Map<DamageSource, Float> sevenelements$critDamageSources = new WeakHashMap<>();

	@ModifyVariable(
		method = "applyDamage",
		at = @At(
			value = "INVOKE_ASSIGN",
			target = "Lnet/minecraft/entity/player/PlayerEntity;modifyAppliedDamage(Lnet/minecraft/entity/damage/DamageSource;F)F"
		),
		ordinal = 0,
		argsOnly = true
	)
	private float applyCrystallizeShield$PlayerEntity(float amount, @Local(argsOnly = true) DamageSource source) {
		return this.sevenelements$applyCrystallizeShield(amount, source);
	}



	// why are there two separate knockbacks :sob:
	@Definition(id = "i", local = @Local(type = int.class, ordinal = 0))
	@Expression("i > 0")
	@ModifyExpressionValue(
		method = "attack",
		at = @At("MIXINEXTRAS:EXPRESSION")
	)
	private boolean preventKnockbackIfCrystallize(boolean original, @Local(argsOnly = true) Entity entity) {
		return this.sevenelements$modifyKnockback(original, entity);
	}

	@ModifyVariable(
		method = "attack",
		at = @At("STORE"),
		ordinal = 2
	)
	private boolean applyCriticalRateAttribute(boolean bl3) {
		return bl3 || this.random.nextDouble() < (this.getAttributeValue(SevenElementsAttributes.CRITICAL_RATE) / 100);
	}

	@ModifyExpressionValue(
		method = "attack",
		at = @At(
			value = "CONSTANT",
			args = "floatValue=1.5"
		)
	)
	private float applyCriticalDamageAttribute(float original) {
		return original + (float) (this.getAttributeValue(SevenElementsAttributes.CRITICAL_DAMAGE) / 100);
	}

	// done this way to allow other mods that modify CRIT DMG to have their modifications accounted for
	@Definition(id = "f", local = @Local(type = float.class, ordinal = 0))
	@Expression("f = @(?)")
	@ModifyExpressionValue(
		method = "attack",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION",
			ordinal = 2
		)
	)
	private float retrieveCriticalDamageMultiplier(float original, @Local(ordinal = 0) float f, @Share("critDmg") LocalFloatRef critDmg) {
		critDmg.set(original / f);

		return original;
	}

	@ModifyVariable(
		method = "damageShield",
		at = @At("HEAD"),
		argsOnly = true
	)
	private float applyShieldStrengthAttributeToNormalShield(float amount) {
		return (float) (amount / (1 + (this.getAttributeValue(SevenElementsAttributes.SHIELD_STRENGTH) / 100)));
	}

	@ModifyArg(
		method = "attack",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/Entity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"
		),
		index = 0
	)
	private DamageSource checkForCritMain(DamageSource source, @Local(ordinal = 2) boolean crit, @Share("critDmg") LocalFloatRef critDmg) {
		return this.sevenelements$addCritDamageSource(source, crit, critDmg.get());
	}

	@ModifyArg(
		method = "attack",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"
		),
		index = 0
	)
	private DamageSource checkForCritSweep(DamageSource source, @Local(ordinal = 2) boolean crit, @Share("critDmg") LocalFloatRef critDmg) {
		return this.sevenelements$addCritDamageSource(source, crit, critDmg.get());
	}

	@Inject(
		method = "tick",
		at = @At("HEAD")
	)
	private void removeCritDamageSource(CallbackInfo ci) {
		if (sevenelements$critDamageSources != null)
			sevenelements$critDamageSources.clear();
		else
			sevenelements$critDamageSources = new WeakHashMap<>();
	}

	private DamageSource sevenelements$addCritDamageSource(DamageSource source, boolean crit, float critDmg) {
		if (sevenelements$critDamageSources == null)
			sevenelements$critDamageSources = new WeakHashMap<>();

		if (crit)
			sevenelements$critDamageSources.put(source, critDmg);

		return source;
	}

	@Unique
	@Override
	public boolean sevenelements$isInCreativeMode() {
		return this.abilities.creativeMode;
	}

	@Unique
	@Override
	public boolean sevenelements$isCrit(DamageSource source) {
		return this.sevenelements$critDamageSources != null
			&& DamageSourceWrapper.getDamageSources(source)
				.anyMatch(this.sevenelements$critDamageSources::containsKey);
	}

	@Unique
	@Override
	public float sevenelements$getCritDMGFor(DamageSource source) {
		return this.sevenelements$critDamageSources != null
			? DamageSourceWrapper.getDamageSources(source)
				.<Float>mapMulti((s, consumer) -> ClassInstanceUtil.ifPresentMapped(s, this.sevenelements$critDamageSources::get, consumer))
				.findFirst()
				.orElse(0f)
			: 0f;
	}
}
