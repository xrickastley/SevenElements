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
import io.github.xrickastley.sevenelements.util.DataHelper;

import net.minecraft.entity.Ownable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;

@Mixin(ProjectileEntity.class)
public abstract class ProjectileEntityMixin
	extends EntityMixin
	implements Ownable, InfusableProjectile
{
	@Unique
	private @Nullable ItemStack sevenelements$originStack;
	@Unique
	private @Nullable ItemStack sevenelements$projectileStack;

	@Inject(
		method = "writeCustomDataToNbt",
		at = @At("TAIL")
	)
	public void writeStacksToNbt(NbtCompound nbt, CallbackInfo ci) {
		final DynamicRegistryManager registries = this.getWorld().getRegistryManager();

		DataHelper.putOptional(nbt, "seven-elements:origin_stack", ItemStack.CODEC, this.sevenelements$getOriginStack(), registries);
		DataHelper.putOptional(nbt, "seven-elements:projectile_stack", ItemStack.CODEC, this.sevenelements$getProjectileStack(), registries);
	}

	@Inject(
		method = "readCustomDataFromNbt",
		at = @At("TAIL")
	)
	public void readStacksFromNbt(NbtCompound nbt, CallbackInfo ci) {
		final DynamicRegistryManager registries = this.getWorld().getRegistryManager();

		this.sevenelements$originStack = DataHelper
			.getOptional(nbt, "seven-elements:origin_stack", ItemStack.CODEC, registries)
			.orElse(this.sevenelements$getOriginStack());

		this.sevenelements$projectileStack = DataHelper
			.getOptional(nbt, "seven-elements:projectile_stack", ItemStack.CODEC, registries)
			.orElse(this.sevenelements$getProjectileStack());
	}

	@Override
	protected boolean sevenelements$modifyOnFire(boolean original) {
		return original
			|| (this.sevenelements$getElement() == Element.PYRO
				&& this.getWorld().getGameRules().getBoolean(SevenElementsGameRules.PYRO_DOES_FIRE_EFFECTS)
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

	@Override
	public @Nullable ItemStack sevenelements$getOriginStack() {
		return this.sevenelements$originStack;
	}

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
			.flatMap(Functions.withArgument(ElementalInfusionComponent::getPossibleInfusion, source))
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
