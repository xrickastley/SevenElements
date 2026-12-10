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

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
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
	private Map<RegistryEntry<StatusEffect>, StatusEffectInstance> activeStatusEffects;

	@Shadow
	public abstract boolean isDead();

	@Shadow
	public abstract boolean hasStatusEffect(RegistryEntry<StatusEffect> effect);

	@Shadow
	public abstract boolean isInvulnerableTo(ServerWorld world, DamageSource source);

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
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen and Cryo **must** persist while their respective elements are applied.
	)
	private void forceElementEffects(StatusEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
		if (ElementalStatusEffect.isElementalEffect(effect.getEffectType())) cir.setReturnValue(true);
	}

	@Inject(
		method = "removeStatusEffectInternal",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen and Cryo **must** persist while their respective elements are applied.
	)
	private void preventElementEffectRemoval(RegistryEntry<StatusEffect> effect, CallbackInfoReturnable<StatusEffectInstance> cir) {
		if (this.isDead() || !ElementalStatusEffect.isElementalEffect(effect)) return;

		final ElementalStatusEffect elementEffect = (ElementalStatusEffect) effect.value();
		final ElementComponent component = ElementComponent.KEY.get(this);

		if (component.hasElementalApplication(elementEffect.getElement())) cir.setReturnValue(null);
	}

	@ModifyExpressionValue(
		method = "clearStatusEffects",
		at = @At(
			value = "INVOKE",
			target = "Lcom/google/common/collect/Maps;newHashMap(Ljava/util/Map;)Ljava/util/HashMap;",
			remap = false
		)
	)
	// Frozen and Cryo **must** persist while their respective elements are applied.
	private HashMap<RegistryEntry<StatusEffect>, StatusEffectInstance> persistElementEffectsOnClearStart(HashMap<RegistryEntry<StatusEffect>, StatusEffectInstance> value, @Share(value = "savedElements", namespace = "seven-elements") LocalRef<List<StatusEffectInstance>> savedEffects) {
		if (this.isDead()) return value;

		final ElementComponent component = ElementComponent.KEY.get(this);

		savedEffects.set(new ArrayList<>());

		final Iterator<RegistryEntry<StatusEffect>> iterator = value.keySet().iterator();

		while (iterator.hasNext()) {
			final RegistryEntry<StatusEffect> effect = iterator.next();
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
		method = "clearStatusEffects",
		at = @At(
			value = "RETURN",
			ordinal = 2
		),
		order = Integer.MIN_VALUE // Frozen and Cryo **must** persist while their respective elements are applied.
	)
	private void persistElementEffectsOnClearEnd(CallbackInfoReturnable<Boolean> cir, @Share(value = "savedElements", namespace = "seven-elements") LocalRef<List<StatusEffectInstance>> savedEffects) {
		for (final StatusEffectInstance effect : savedEffects.get())
			this.activeStatusEffects.put(effect.getEffectType(), effect);
	}

	@Inject(
		method = "damage",
		at = @At("HEAD"),
		order = Integer.MIN_VALUE // The planned attacker should be set as early as possible.
	)
	private void setPlannedAttacker(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		this.sevenelements$plannedAttacker = source.getAttacker();
		this.sevenelements$plannedDamageSource = source;
	}

	@Inject(
		method = "damage",
		at = @At("HEAD"),
		cancellable = true,
		order = Integer.MIN_VALUE // Frozen **must** prevent the entity from acting.
	)
	private void preventDamageWhenFrozen(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (source.getAttacker() instanceof final LivingEntity entity && entity.hasStatusEffect(SevenElementsStatusEffects.FROZEN))
			cir.setReturnValue(false);
	}

	@ModifyVariable(
		method = "damage",
		at = @At("HEAD"),
		argsOnly = true,
		order = Integer.MIN_VALUE // Infusions need to be considered before other DMG effects.
	)
	private DamageSource applyElementalInfusions(DamageSource source) {
		return ElementComponent.applyElementalInfusions(source);
	}

	@ModifyVariable(
		method = "damage",
		at = @At("HEAD"),
		argsOnly = true,
		order = Integer.MIN_VALUE // Additive DMG Bonus is a Base DMG multiplier, should be applied ASAP.
	)
	private float applyBaseDMGModifiers(float amount, @Local(argsOnly = true) ServerWorld world, @Local(argsOnly = true) DamageSource source) {
		// do **not** apply an element **if** DMG cannot be applied.
		if (
			this.isInvulnerableTo(world, source)
			|| this.getEntityWorld().isClient()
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
		amount = DamageModifyingReaction.applyModifiers(amount, world, source.getAttacker(), Phase.BASE, this.sevenelements$reactions);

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
	private float applyTotalDMGModifyingReactions(float amount, @Local(argsOnly = true) ServerWorld world, @Local(argsOnly = true) DamageSource source) {
		return DamageModifyingReaction.applyModifiers(amount, world, source.getAttacker(), Phase.TOTAL, this.sevenelements$reactions);
	}
}
