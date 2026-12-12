package io.github.xrickastley.sevenelements.networking;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public record PerformEntityBreakpointS2CPayload(int entityId) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<PerformEntityBreakpointS2CPayload> ID = new CustomPacketPayload.Type<>(
		SevenElements.identifier("s2c/perform_breakpoint/entity")
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, PerformEntityBreakpointS2CPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.INT, PerformEntityBreakpointS2CPayload::entityId,
		PerformEntityBreakpointS2CPayload::new
	);

	public PerformEntityBreakpointS2CPayload(Entity entity) {
		this(entity.getId());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}

	public Entity getEntity(Level world) {
		return world.getEntity(this.entityId);
	}
}
