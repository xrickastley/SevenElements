package io.github.xrickastley.sevenelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.component.cca.ElementComponent;
import io.github.xrickastley.sevenelements.element.Element;
import io.github.xrickastley.sevenelements.element.InternalCooldownContext;
import io.github.xrickastley.sevenelements.element.InternalCooldownType;
import io.github.xrickastley.sevenelements.factory.SevenElementsGameRules;

import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Mixin(AbstractFireBlock.class)
public class AbstractFireBlockMixin {
	@Inject(
		method = "onEntityCollision",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/block/Block;onEntityCollision(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;)V",
			shift = At.Shift.BEFORE
		)
	)
	private void applyPyroOnCollision(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci) {
		if (world instanceof final ServerWorld serverWorld && serverWorld.getGameRules().getBoolean(SevenElementsGameRules.PYRO_FROM_FIRE) && entity instanceof final LivingEntity livingEntity) {
			final ElementComponent component = ElementComponent.KEY.get(livingEntity);

			component.addElementalApplication(
				Element.PYRO,
				InternalCooldownContext
					.ofType(null, "seven-elements:natural_environment", InternalCooldownType.INTERVAL_ONLY)
					.forced(),
				1.0
			);
		}
	}
}
