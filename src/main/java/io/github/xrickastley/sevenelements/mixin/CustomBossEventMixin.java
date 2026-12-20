package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

import java.util.Optional;
import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

@Mixin(CustomBossEvent.class)
public class CustomBossEventMixin extends ServerBossEvent {
	public CustomBossEventMixin(Component displayName, BossBarColor color, BossBarOverlay style) {
		super(null, displayName, color, style);

		throw new AssertionError();
	}

	@Unique
	private UUID sevenelements$entityUuid;

	@ModifyReturnValue(
		method = "load",
		at = @At("RETURN")
	)
	private static CustomBossEvent readEntityUuid(CustomBossEvent bossBar, @Local(argsOnly = true) CustomBossEvent.Packed serialized) {
		((CustomBossEventMixin)(Object) bossBar).sevenelements$entityUuid = serialized.sevenelements$entity().orElse(null);

		return bossBar;
	}

	@ModifyReturnValue(
		method = "pack",
		at = @At("RETURN")
	)
	private CustomBossEvent.Packed writeEntityUuid(CustomBossEvent.Packed original) {
		original.sevenelements$entity(Optional.ofNullable(this.sevenelements$entityUuid));

		return original;
	}

	@Inject(
		method = "addPlayer(Lnet/minecraft/server/level/ServerPlayer;)V",
		at = @At("TAIL")
	)
	// world is not provided, evaluate the entity uuid when we get an instance that has access to world
	private void updateEntityWithEntityUuid(ServerPlayer player, CallbackInfo ci) {
		ClassInstanceUtil.ifInstanceOf(
			ClassInstanceUtil.mapOrNull(this.sevenelements$entityUuid, player.level()::getEntity),
			LivingEntity.class,
			this::sevenelements$setEntity
		);
	}
}
