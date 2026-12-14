package io.github.xrickastley.sevenelements.mixin.priority;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.element.reaction.ElementalReaction;
import io.github.xrickastley.sevenelements.element.reaction.base.DamageModifyingReaction.Phase;
import io.github.xrickastley.sevenelements.element.reaction.base.DamageModifyingReaction;
import io.github.xrickastley.sevenelements.interfaces.ILivingEntity;
import io.github.xrickastley.sevenelements.interfaces.IPlayerEntity;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@Mixin(value = LivingEntity.class, priority = Integer.MIN_VALUE)
public abstract class LivingEntityMixin
	extends Entity
	implements ILivingEntity
{
	@Shadow
	protected float lastHurt;
	@Shadow
	@Final
	private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;

	@Shadow
	public abstract boolean isDeadOrDying();

	@Shadow
	public abstract boolean hasEffect(Holder<MobEffect> effect);

	@Shadow
	public abstract boolean isInvulnerableTo(ServerLevel world, DamageSource source);

	@Unique
	private List<ElementalReaction> sevenelements$reactions;
	@Unique
	private @Nullable Entity sevenelements$plannedAttacker;
	@Unique
	private @Nullable DamageSource sevenelements$plannedDamageSource;

	public LivingEntityMixin(final EntityType<? extends LivingEntity> entityType, final Level world) {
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
		method = "travelRidden",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen **must** disable movements and actions.
	)
	private void frozenPreventsEntityControl(Player controllingPlayer, Vec3 movementInput, CallbackInfo ci) {
		if (this.hasEffect(SevenElementsStatusEffects.FROZEN))
			ci.cancel();
	}

	@Inject(
		method = "canBeAffected",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen and Cryo **must** persist while their respective elements are applied.
	)
	private void forceElementEffects(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
		if (ElementalStatusEffect.isElementalEffect(effect.getEffect())) cir.setReturnValue(true);
	}

	@Inject(
		method = "removeEffectNoUpdate",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen and Cryo **must** persist while their respective elements are applied.
	)
	private void preventElementEffectRemoval(Holder<MobEffect> effect, CallbackInfoReturnable<MobEffectInstance> cir) {
		if (this.isDeadOrDying() || !ElementalStatusEffect.isElementalEffect(effect)) return;

		final ElementalStatusEffect elementEffect = (ElementalStatusEffect) effect.value();
		final ElementComponent component = ElementComponent.KEY.get(this);

		if (component.hasElementalApplication(elementEffect.getElement())) cir.setReturnValue(null);
	}

	@ModifyExpressionValue(
		method = "removeAllEffects",
		at = @At(
			value = "INVOKE",
			target = "Lcom/google/common/collect/Maps;newHashMap(Ljava/util/Map;)Ljava/util/HashMap;",
			remap = false
		)
	)
	// Frozen and Cryo **must** persist while their respective elements are applied.
	private HashMap<Holder<MobEffect>, MobEffectInstance> persistElementEffectsOnClearStart(HashMap<Holder<MobEffect>, MobEffectInstance> value, @Share(value = "savedElements", namespace = "seven-elements") LocalRef<List<MobEffectInstance>> savedEffects) {
		if (this.isDeadOrDying()) return value;

		final ElementComponent component = ElementComponent.KEY.get(this);

		savedEffects.set(new ArrayList<>());

		final Iterator<Holder<MobEffect>> iterator = value.keySet().iterator();

		while (iterator.hasNext()) {
			final Holder<MobEffect> effect = iterator.next();
			final Optional<ElementalStatusEffect> elementalEffect = ElementalStatusEffect.asElementEffect(effect);

			if (elementalEffect.isEmpty())
				continue;

			final Element element = elementalEffect.get().getElement();

			if (!component.hasElementalApplication(element))
				continue;

			savedEffects.get().add(value.get(effect));
			iterator.remove();
		}

		return value;
	}

	@Inject(
		method = "removeAllEffects",
		at = @At(
			value = "RETURN",
			ordinal = 2
		),
		order = Integer.MIN_VALUE // Frozen and Cryo **must** persist while their respective elements are applied.
	)
	private void persistElementEffectsOnClearEnd(CallbackInfoReturnable<Boolean> cir, @Share(value = "savedElements", namespace = "seven-elements") LocalRef<List<MobEffectInstance>> savedEffects) {
		for (final MobEffectInstance effect : savedEffects.get())
			this.activeEffects.put(effect.getEffect(), effect);
	}

	@Inject(
		method = "hurtServer",
		at = @At("HEAD"),
		order = Integer.MIN_VALUE // The planned attacker should be set as early as possible.
	)
	private void setPlannedAttacker(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		this.sevenelements$plannedAttacker = source.getEntity();
		this.sevenelements$plannedDamageSource = source;
	}

	@Inject(
		method = "hurtServer",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen **must** prevent the entity from acting.
	)
	private void preventDamageWhenFrozen(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (source.getEntity() instanceof final LivingEntity entity && entity.hasEffect(SevenElementsStatusEffects.FROZEN))
			cir.setReturnValue(false);
	}

	@ModifyVariable(
		method = "hurtServer",
		at = @At("HEAD"),
		argsOnly = true,
		order = Integer.MIN_VALUE // Infusions need to be considered before other DMG effects.
	)
	private DamageSource applyElementalInfusions(DamageSource source) {
		return ElementComponent.applyElementalInfusions(source);
	}

	@ModifyVariable(
		method = "hurtServer",
		at = @At("HEAD"),
		argsOnly = true,
		order = Integer.MIN_VALUE // Additive DMG Bonus is a Base DMG multiplier, should be applied ASAP.
	)
	private float applyBaseDMGModifiers(float amount, @Local(argsOnly = true) ServerLevel world, @Local(argsOnly = true) DamageSource source) {
		// do **not** apply an element **if** DMG cannot be applied.
		if (
			this.isInvulnerableTo(world, source)
			|| this.level().isClientSide()
			|| this.isDeadOrDying()
			|| (source.is(DamageTypeTags.IS_FIRE) && this.hasEffect(MobEffects.FIRE_RESISTANCE))
			|| this.getInvulnerableTime() > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN) && amount <= this.lastHurt
		) return amount;

		final float critMultiplier = source.getEntity() instanceof final IPlayerEntity player && player.sevenelements$isCrit(source)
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
		amount = DamageModifyingReaction.applyModifiers(amount, world, source.getEntity(), Phase.BASE, this.sevenelements$reactions);

		// apply elemental damage modifiers
		amount = ElementalDamageModifierRegistry.modifyDamage(DamagePhase.INITIAL, ClassInstanceUtil.cast(this), eds, amount);

		// add back crit multiplier
		amount *= critMultiplier;

		return amount;
	}

	@ModifyVariable(
		method = "actuallyHurt",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterArmorAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"
		),
		argsOnly = true,
		order = Integer.MAX_VALUE // Total DMG Bonus is a Total DMG multiplier, should be applied as late as possible.
	)
	private float applyTotalDMGModifiers(float amount, @Local(argsOnly = true) DamageSource source) {
		return ElementalDamageModifierRegistry.modifyDamage(DamagePhase.TOTAL, ClassInstanceUtil.cast(this), ElementalDamageSource.create(source), amount);
	}

	@ModifyVariable(
		method = "actuallyHurt",
		at = @At(
			value = "INVOKE_ASSIGN",
			target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"
		),
		argsOnly = true,
		order = Integer.MAX_VALUE // Amplifying DMG Bonus is an added multiplier, should be applied as truly late as possible. Here to keep sevenelements$reactions private.
	)
	private float applyTotalDMGModifyingReactions(float amount, @Local(argsOnly = true) ServerLevel world, @Local(argsOnly = true) DamageSource source) {
		return DamageModifyingReaction.applyModifiers(amount, world, source.getEntity(), Phase.TOTAL, this.sevenelements$reactions);
	}
}
