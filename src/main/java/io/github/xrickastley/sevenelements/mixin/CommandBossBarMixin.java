package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.codecs.WorldCodecs;
import io.github.xrickastley.sevenelements.util.serialization.DataReadView;
import io.github.xrickastley.sevenelements.util.serialization.DataSerializer;
import io.github.xrickastley.sevenelements.util.serialization.DataWriteView;
import io.github.xrickastley.sevenelements.util.serialization.SerializationContext;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.CommandBossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Uuids;

@Mixin(CommandBossBar.class)
public class CommandBossBarMixin extends ServerBossBar {
	public CommandBossBarMixin(Text displayName, Color color, Style style) {
		super(displayName, color, style);

		throw new AssertionError();
	}

	@Unique
	private UUID sevenelements$entityUuid;

	@ModifyReturnValue(
		method = "fromNbt",
		at = @At("RETURN")
	)
	private static CommandBossBar readEntityUuid(CommandBossBar bossBar, @Local NbtCompound nbt) {
		final DataReadView readView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.reader();

		((CommandBossBarMixin)(Object) bossBar).sevenelements$entityUuid = readView.getNullable("seven-elements:entity", Uuids.INT_STREAM_CODEC);

		return bossBar;
	}

	@ModifyReturnValue(
		method = "toNbt",
		at = @At("RETURN")
	)
	private NbtCompound writeEntityUuid(NbtCompound nbt) {
		final DataWriteView writeView = new DataSerializer<>(nbt, SerializationContext.NBT)
			.writer();

		writeView.putNullable("seven-elements:entity", this.sevenelements$getEntity(), WorldCodecs.ENTITY);

		return nbt;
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
