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

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.CommandBossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

@Mixin(CommandBossBar.class)
public class CommandBossBarMixin extends ServerBossBar {
	public CommandBossBarMixin(Text displayName, Color color, Style style) {
		super(displayName, color, style);

		throw new AssertionError();
	}

	@Unique
	private UUID sevenelements$entityUuid;

	@ModifyReturnValue(
		method = "fromSerialized",
		at = @At("RETURN")
	)
	private static CommandBossBar readEntityUuid(CommandBossBar bossBar, @Local(argsOnly = true) CommandBossBar.Serialized serialized) {
		((CommandBossBarMixin)(Object) bossBar).sevenelements$entityUuid = serialized.sevenelements$entity().orElse(null);

		return bossBar;
	}

	@ModifyReturnValue(
		method = "toSerialized",
		at = @At("RETURN")
	)
	private CommandBossBar.Serialized writeEntityUuid(CommandBossBar.Serialized original) {
		original.sevenelements$entity(Optional.ofNullable(this.sevenelements$entityUuid));

		return original;
	}

	@Inject(
		method = "addPlayer(Lnet/minecraft/server/network/ServerPlayerEntity;)V",
		at = @At("TAIL")
	)
	// world is not provided, evaluate the entity uuid when we get an instance that has access to world
	private void updateEntityWithEntityUuid(ServerPlayerEntity player, CallbackInfo ci) {
		ClassInstanceUtil.ifInstanceOf(
			ClassInstanceUtil.mapOrNull(this.sevenelements$entityUuid, player.getServerWorld()::getEntity),
			LivingEntity.class,
			this::sevenelements$setEntity
		);
	}
}
