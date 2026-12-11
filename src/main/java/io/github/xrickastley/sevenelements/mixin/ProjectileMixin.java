package io.github.xrickastley.sevenelements.mixin;

import java.util.Optional;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.component.ElementalInfusionComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.ElementalDamageSource;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;
import io.github.xrickastley.sevenelements.interfaces.InfusableProjectile;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.Functions;
import io.github.xrickastley.sevenelements.util.JavaScriptUtil;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

@Mixin(Projectile.class)
public abstract class ProjectileMixin
	extends EntityMixin
	implements TraceableEntity, InfusableProjectile
{
	@Unique
	private @Nullable ItemStack sevenelements$originStack;
	@Unique
	private @Nullable ItemStack sevenelements$projectileStack;

	@Inject(
		method = "readAdditionalSaveData",
		at = @At("TAIL")
	)
	public void readStacksFromData(ValueInput view, CallbackInfo ci) {
		final DataReadView readView = DataReadView.wrap(view);

		this.sevenelements$originStack = readView.getOptional("seven-elements:origin_stack", ItemStack.CODEC).orElseGet(this::sevenelements$getOriginStack);
		this.sevenelements$projectileStack = readView.getOptional("seven-elements:projectile_stack", ItemStack.CODEC).orElseGet(this::sevenelements$getProjectileStack);
	}

	@Inject(
		method = "addAdditionalSaveData",
		at = @At("TAIL")
	)
	public void writeStacksToNbt(ValueOutput view, CallbackInfo ci) {
		final DataWriteView writeView = DataWriteView.wrap(view);

		writeView.putNullable("seven-elements:origin_stack", this.sevenelements$getOriginStack(), ItemStack.CODEC);
		writeView.putNullable("seven-elements:projectile_stack", this.sevenelements$getProjectileStack(), ItemStack.CODEC);
	}

	@Unique
	@Override
	protected boolean sevenelements$modifyOnFire(boolean original) {
		return original
			|| (this.sevenelements$getElement() == Element.PYRO
				&& this.level() instanceof final ServerLevel world
				&& world.getGameRules().get(SevenElementsGameRules.PYRO_DOES_FIRE_EFFECTS)
			);
	}

	@Unique
	@Override
	public void sevenelements$setOriginStack(@Nullable ItemStack originStack) {
		this.sevenelements$originStack = ClassInstanceUtil.mapOrNull(originStack, ItemStack::copy);
	}

	@Unique
	@Override
	public void sevenelements$setProjectileStack(@Nullable ItemStack projectileStack) {
		this.sevenelements$projectileStack = ClassInstanceUtil.mapOrNull(projectileStack, ItemStack::copy);
	}

	@Unique
	@Override
	public @Nullable ItemStack sevenelements$getOriginStack() {
		return this.sevenelements$originStack;
	}

	@Unique
	@Override
	public @Nullable ItemStack sevenelements$getProjectileStack() {
		return this.sevenelements$projectileStack;
	}

	@Unique
	@Override
	public Optional<ElementalDamageSource> sevenelements$attemptInfusion(DamageSource source) {
		return Optional.ofNullable(
			JavaScriptUtil.nullishCoalesingFn(
				Functions.supplier(this.sevenelements$getInfusion(this.sevenelements$getOriginStack()), source),
				Functions.supplier(this.sevenelements$getInfusion(this.sevenelements$getProjectileStack()), source)
			)
		);
	}

	@Unique
	private Function<DamageSource, @Nullable ElementalDamageSource> sevenelements$getInfusion(ItemStack stack) {
		return source -> Optional.ofNullable(stack)
			.flatMap(Functions.with(ElementalInfusionComponent::getPossibleInfusion, source))
			.orElse(null);
	}

	@Unique
	private @Nullable Element sevenelements$getElement() {
		return JavaScriptUtil.nullishCoalesing(
			this.sevenelements$getElement(this.sevenelements$getOriginStack()),
			this.sevenelements$getElement(this.sevenelements$getProjectileStack())
		);
	}

	@Unique
	private @Nullable Element sevenelements$getElement(ItemStack stack) {
		return Optional.ofNullable(stack)
			.flatMap(ElementalInfusionComponent::getPossibleElement)
			.orElse(null);
	}
}
