package io.github.xrickastley.sevenelements.networking;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.world.World;

public record PerformEntityBreakpointS2CPayload(int entityId) implements CustomPayload {
	public static final CustomPayload.Id<PerformEntityBreakpointS2CPayload> ID = new CustomPayload.Id<>(
		SevenElements.identifier("s2c/perform_breakpoint/entity")
	);

	public static final PacketCodec<RegistryByteBuf, PerformEntityBreakpointS2CPayload> CODEC = PacketCodec.tuple(
		PacketCodecs.INTEGER, PerformEntityBreakpointS2CPayload::entityId,
		PerformEntityBreakpointS2CPayload::new
	);

	public PerformEntityBreakpointS2CPayload(Entity entity) {
		this(entity.getId());
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}

	public Entity getEntity(World world) {
		return world.getEntityById(this.entityId);
	}
}
