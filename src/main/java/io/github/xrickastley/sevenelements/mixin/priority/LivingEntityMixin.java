package io.github.xrickastley.sevenelements.mixin.priority;

import com.llamalad7.mixinextras.sugar.Local;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifierRegistry.DamagePhase;
import io.github.xrickastley.sevenelements.attribute.ElementalDamageModifierRegistry;
import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.effect.ElementalStatusEffect;
import io.github.xrickastley.sevenelements.effect.SevenElementsStatusEffects;
import io.github.xrickastley.sevenelements.element.ElementHolder;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.base.DamageModifyingReaction.Phase;
import io.github.xrickastley.sevenelements.element.reaction.base.DamageModifyingReaction;
import io.github.xrickastley.sevenelements.interfaces.ILivingEntity;
import io.github.xrickastley.sevenelements.interfaces.IPlayerEntity;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.FilteredIterator;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.Predicates;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Mixin(value = LivingEntity.class, priority = Integer.MIN_VALUE)
public abstract class LivingEntityMixin
	extends Entity
	implements ILivingEntity
{
	@Shadow
	protected float lastDamageTaken;
	@Shadow
	@Final
	private Map<StatusEffect, StatusEffectInstance> activeStatusEffects;
	@Shadow
	protected abstract void onStatusEffectRemoved(StatusEffectInstance effect);

	@Shadow
	public abstract boolean isDead();

	@Shadow
	public abstract boolean hasStatusEffect(StatusEffect effect);

	@Shadow
	public abstract boolean removeStatusEffect(StatusEffect effect);

	@Unique
	private List<ElementalReaction> sevenelements$reactions;
	@Unique
	private @Nullable Entity sevenelements$plannedAttacker;
	@Unique
	private @Nullable DamageSource sevenelements$plannedDamageSource;

	public LivingEntityMixin(final EntityType<? extends LivingEntity> entityType, final World world) {
		super(entityType, world);

		throw new AssertionError();
	}

	@Unique
	@Override
	public @Nullable Entity sevenelements$getPlannedAttacker() {
		return this.sevenelements$plannedAttacker;
	}

	@Unique
	@Override
	public @Nullable DamageSource sevenelements$getPlannedDamageSource() {
		return this.sevenelements$plannedDamageSource;
	}

	@Inject(
		method = "travelControlled",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen **must** disable movements and actions.
	)
	private void frozenPreventsEntityControl(PlayerEntity controllingPlayer, Vec3d movementInput, CallbackInfo ci) {
		if (this.hasStatusEffect(SevenElementsStatusEffects.FROZEN))
			ci.cancel();
	}

	@Inject(
		method = "canHaveStatusEffect",
		at = @At("HEAD"),
		cancellable = true
	)
	// Frozen and Cryo **must** persist while their respective elements are applied.
	private void forceElementEffects(StatusEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
		if (ElementalStatusEffect.isElementalEffect(effect.getEffectType())) cir.setReturnValue(true);
	}

	@Inject(
		method = "removeStatusEffectInternal",
		at = @At("HEAD"),
		cancellable = true
	)
	// Frozen and Cryo **must** persist while their respective elements are applied.
	private void preventElementEffectRemoval(StatusEffect effect, CallbackInfoReturnable<StatusEffectInstance> cir) {
		if (this.isDead() || !ElementalStatusEffect.isElementalEffect(effect)) return;

		final ElementalStatusEffect elementEffect = (ElementalStatusEffect) effect;
		final ElementComponent component = ElementComponent.KEY.get(this);

		if (component.hasElementalApplication(elementEffect.getElement())) cir.setReturnValue(null);
	}

	@Inject(
		method = "onDeath",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;setPose(Lnet/minecraft/entity/EntityPose;)V"
		)
	)
	private void applyOnDeathEffects(DamageSource damageSource, CallbackInfo ci) {
		ElementalStatusEffect
			.getElementEffects()
			.forEach(this::removeStatusEffect);

		final ElementComponent component = ElementComponent.KEY.get(this);

		component
			.getAppliedElements()
			.stream()
			.map(Functions.map(ElementalApplication::getElement, component::getElementHolder))
			.forEach(ElementHolder::reset);
	}

	@Inject(
		method = "tick",
		at = @At("HEAD")
	)
	private void removeExpiredElementEffects(CallbackInfo ci) {
		final ElementComponent component = ElementComponent.KEY.get(this);

		ElementalStatusEffect
			.getElementEffects()
			.stream()
			.filter(this::hasStatusEffect)
			.filter(Predicate.not(
				Predicates.map(ElementalStatusEffect::getElement, component::hasElementalApplication)
			))
			.forEach(this::removeStatusEffect);
	}

	@ModifyVariable(
		method = "clearStatusEffects",
		at = @At("STORE"),
		ordinal = 0
	)
	// Frozen and Cryo **must** persist while their respective elements are applied.
	private Iterator<StatusEffectInstance> persistElementEffectsOnClear(Iterator<StatusEffectInstance> value) {
		if (this.isDead()) return value;

		final ElementComponent component = ElementComponent.KEY.get(this);

		return FilteredIterator.of(value,
			v -> ElementalStatusEffect
				.asElementEffect(v.getEffectType())
				.map(Functions.map(ElementalStatusEffect::getElement, component::hasElementalApplication, b -> !b))
				.orElse(false)
		);
	}

	@Inject(
		method = "damage",
		at = @At("HEAD")
	)
	// The planned attacker should be set as early as possible.
	private void setPlannedAttacker(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		this.sevenelements$plannedAttacker = source.getAttacker();
		this.sevenelements$plannedDamageSource = source;
	}

	@Inject(
		method = "damage",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen **must** prevent the entity from acting.
	)
	private void preventDamageWhenFrozen(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (source.getAttacker() instanceof final LivingEntity entity && entity.hasStatusEffect(SevenElementsStatusEffects.FROZEN))
			cir.setReturnValue(false);
	}

	@ModifyVariable(
		method = "damage",
		at = @At("HEAD"),
		argsOnly = true
	)
	// Infusions need to be considered before other DMG effects.
	private DamageSource applyElementalInfusions(DamageSource source) {
		return ElementComponent.applyElementalInfusions(source);
	}

	@ModifyVariable(
		method = "damage",
		at = @At("HEAD"),
		argsOnly = true
	)
	private float applyBaseDMGModifiers(float amount, @Local(argsOnly = true) DamageSource source) {
		// do **not** apply an element **if** DMG cannot be applied.
		if (
			this.isInvulnerableTo(source)
			|| this.getWorld().isClient
			|| this.isDead()
			|| (source.isIn(DamageTypeTags.IS_FIRE) && this.hasStatusEffect(StatusEffects.FIRE_RESISTANCE))
			|| this.timeUntilRegen > 10.0F && !source.isIn(DamageTypeTags.BYPASSES_COOLDOWN) && amount <= this.lastDamageTaken
		) return amount;

		final float critMultiplier = source.getAttacker() instanceof final IPlayerEntity player && player.sevenelements$isCrit(source)
			? player.sevenelements$getCritDMGFor(source)
			: 1;

		// remove the crit multiplier from players to get the raw base dmg
		amount /= critMultiplier;

		final ElementalDamageSource eds = ElementalDamageSource.create(source);
		final ElementComponent component = ElementComponent.KEY.get(this);
		this.sevenelements$reactions = component.applyFromDamageSource(eds);

		final float curAmount = amount;

		amount = eds.getElementalApplication().getAttributes().stream().reduce(curAmount, (acc, attribute) -> acc + (attribute.modifyBaseDamage(eds, curAmount) - curAmount), Float::sum);

		// apply base elemental damage modifiers
		amount = ElementalDamageModifierRegistry.modifyDamage(DamagePhase.BASE, ClassInstanceUtil.cast(this), eds, amount);

		// apply base modifiers
		amount = DamageModifyingReaction.applyModifiers(amount, this.getWorld(), source.getAttacker(), Phase.BASE, this.sevenelements$reactions);

		// apply elemental damage modifiers
		amount = ElementalDamageModifierRegistry.modifyDamage(DamagePhase.INITIAL, ClassInstanceUtil.cast(this), eds, amount);

		// add back crit multiplier
		amount *= critMultiplier;

		return amount;
	}

	@ModifyVariable(
		method = "applyDamage",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;applyArmorToDamage(Lnet/minecraft/entity/damage/DamageSource;F)F"
		),
		argsOnly = true,
		order = Integer.MAX_VALUE // Total DMG Bonus is a Total DMG multiplier, should be applied as late as possible.
	)
	private float applyTotalDMGModifiers(float amount, @Local(argsOnly = true) DamageSource source) {
		return ElementalDamageModifierRegistry.modifyDamage(DamagePhase.TOTAL, ClassInstanceUtil.cast(this), ElementalDamageSource.create(source), amount);
	}

	@ModifyVariable(
		method = "applyDamage",
		at = @At(
			value = "INVOKE_ASSIGN",
			target = "Lnet/minecraft/entity/LivingEntity;modifyAppliedDamage(Lnet/minecraft/entity/damage/DamageSource;F)F"
		),
		argsOnly = true,
		order = Integer.MAX_VALUE // Amplifying DMG Bonus is an added multiplier, should be applied as truly late as possible. Here to keep sevenelements$reactions private.
	)
	private float applyTotalDMGModifyingReactions(float amount, @Local(argsOnly = true) DamageSource source) {
		return DamageModifyingReaction.applyModifiers(amount, this.getWorld(), source.getAttacker(), Phase.TOTAL, this.sevenelements$reactions);
	}
}
