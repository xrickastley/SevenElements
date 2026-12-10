package io.github.xrickastley.sevenelements.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import io.github.xrickastley.sevenelements.interfaces.SevenElementsCommandBossBarSerialized;
import io.github.xrickastley.sevenelements.util.codecs.FieldDispatchCodec;

import net.minecraft.entity.boss.CommandBossBar;
import net.minecraft.util.Uuids;

@Mixin(value = CommandBossBar.Serialized.class, priority = Integer.MIN_VALUE)
public class CommandBossBar$SerializedMixin implements SevenElementsCommandBossBarSerialized {
	@Unique
	private @Nullable UUID sevenelements$entity;

	@WrapOperation(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;create(Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;"
		)
	)
	// technically a redirect but given its applied first by Integer.MIN_VALUE AND it returns the Codec using the same operations, might as well
	private static Codec<CommandBossBar.Serialized> injectSevenElementsBossBarEntity(Function<RecordCodecBuilder.Instance<CommandBossBar.Serialized>, ? extends App<RecordCodecBuilder.Mu<CommandBossBar.Serialized>, CommandBossBar.Serialized>> builder, Operation<Codec<CommandBossBar.Serialized>> original) {
		return FieldDispatchCodec
			.withBase(
				RecordCodecBuilder.mapCodec(builder),
				() -> List.of(
					new FieldDispatchCodec.Field<>(
						Uuids.INT_STREAM_CODEC.optionalFieldOf("seven-elements:entity"),
						CommandBossBar.Serialized::sevenelements$entity,
						(i, e) -> {
							i.sevenelements$entity(e);

							return i;
						}
					)
				)
			)
			.codec();
	}

	@Unique
	@Override
	public Optional<UUID> sevenelements$entity() {
		return Optional.ofNullable(this.sevenelements$entity);
	}

	@Unique
	@Override
	public void sevenelements$entity(Optional<UUID> uuid) {
		this.sevenelements$entity = uuid.orElse(null);
	}
}
