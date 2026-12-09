package io.github.xrickastley.sevenelements.networking;

import com.mojang.serialization.Codec;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public record PerformEntityBreakpointS2CPayload(int entityId) implements SevenElementsPayload {
	public static final Codec<PerformEntityBreakpointS2CPayload> CODEC = Codec.INT.xmap(PerformEntityBreakpointS2CPayload::new, PerformEntityBreakpointS2CPayload::entityId);

	public static final SevenElementsPayload.Id<PerformEntityBreakpointS2CPayload> ID = new SevenElementsPayload.Id<>(
		SevenElements.identifier("s2c/perform_breakpoint/entity"),
		PerformEntityBreakpointS2CPayload.CODEC
	);

	public PerformEntityBreakpointS2CPayload(Entity entity) {
		this(entity.getId());
	}

	@Override
	public Id<? extends SevenElementsPayload> getId() {
		return ID;
	}

	@Override
	public Codec<? extends SevenElementsPayload> getCodec() {
		return CODEC;
	}

	public Entity getEntity(World world) {
		return world.getEntityById(this.entityId);
	}
}
