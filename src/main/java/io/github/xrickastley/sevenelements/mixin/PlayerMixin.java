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

import org.spongepowered.asm.mixin.Mixin;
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

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(Player.class)
public abstract class PlayerMixin
	extends LivingEntityMixin
	implements IPlayerEntity
{
	public PlayerMixin(Level world, BlockPos pos, float yaw, GameProfile gameProfile) {
		super(EntityTypes.PLAYER, world);
		throw new AssertionError();
	}

	@Unique
	private Map<DamageSource, Float> sevenelements$critDamageSources = new WeakHashMap<>();

	@ModifyVariable(
		method = "actuallyHurt",
		at = @At(
			value = "INVOKE_ASSIGN",
			target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"
		),
		ordinal = 0,
		argsOnly = true
	)
	private float applyCrystallizeShield$PlayerEntity(float amount, @Local(argsOnly = true) DamageSource source) {
		return this.sevenelements$applyCrystallizeShield(amount, source);
	}



	// why are there two separate knockbacks :sob:
	@ModifyExpressionValue(
		method = "attack",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Player;isSprinting()Z"
		)
	)
	private boolean preventKnockbackIfCrystallize(boolean original, @Local(argsOnly = true) Entity entity) {
		return this.sevenelements$modifyKnockback(original, entity);
	}

	@Definition(id = "criticalAttack", local = @Local(type = boolean.class, name = "criticalAttack"))
	@Expression("criticalAttack")
	@ModifyVariable(
		method = "attack",
		at = @At("MIXINEXTRAS:EXPRESSION"),
		name = "criticalAttack"
	)
	private boolean applyCriticalRateAttribute(boolean criticalAttack) {
		return criticalAttack || this.getRandom().nextDouble() < (this.getAttributeValue(SevenElementsAttributes.CRITICAL_RATE) / 100);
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
		),
		order = Integer.MAX_VALUE
	)
	private float retrieveCriticalDamageMultiplier(float original, @Local(ordinal = 0) float f, @Share("critDmg") LocalFloatRef critDmg) {
		critDmg.set(original / f);

		return original;
	}

	@ModifyArg(
		method = "attack",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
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
			target = "Lnet/minecraft/world/entity/player/Player;doSweepAttack(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;F)V"
		),
		index = 2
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
