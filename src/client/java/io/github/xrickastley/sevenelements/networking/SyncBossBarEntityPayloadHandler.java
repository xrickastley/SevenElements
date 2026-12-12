package io.github.xrickastley.sevenelements.networking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.mixin.client.BossHealthOverlayAccessor;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public class SyncBossBarEntityPayloadHandler implements PayloadHandler<SyncBossBarEntityS2CPayload> {
	private final Map<Integer, LerpingBossEvent> unknownEntities = new Int2ObjectOpenHashMap<>();
	private final Map<UUID, LivingEntity> deferredEntities = new HashMap<>();

	@ApiStatus.Internal
	public void onClientWorldEntityLoad(Entity entity, ClientLevel clientWorld) {
		if (!this.unknownEntities.containsKey(entity.getId()))
			return;

		final LerpingBossEvent bossBar = this.unknownEntities.remove(entity.getId());

		if (entity instanceof final LivingEntity livingEntity)
			bossBar.sevenelements$setEntity(livingEntity);
	}

	@Override
	public Type<SyncBossBarEntityS2CPayload> getPayloadId() {
		return SyncBossBarEntityS2CPayload.ID;
	}

	@Override
	public void receive(SyncBossBarEntityS2CPayload packet, Context context) {
		final Minecraft client = Minecraft.getInstance();
		final Map<UUID, LerpingBossEvent> bossBarMap = ((BossHealthOverlayAccessor) client.gui.hud.getBossOverlay())
			.getEvents();

		final @Nullable LerpingBossEvent bossBar = bossBarMap.get(packet.uuid());
		final @Nullable LivingEntity entity = packet.hasEntity()
			? ClassInstanceUtil.castOrNull(client.level.getEntity(packet.entityId()), LivingEntity.class)
			: null;

		// set to map and call on add action (basically defer)
		if (bossBar == null) {
			if (entity == null)
				return;

			SevenElements
				.sublogger()
				.warn("Received packet for unknown boss bar but known entity! Deferring LivingEntity set for {}", packet.uuid());

			this.deferredEntities.put(packet.uuid(), entity);
		} else if (!packet.hasEntity()) {
			bossBar.sevenelements$setEntity(null);
		} else if (entity == null) {
			SevenElements
				.sublogger()
				.warn("Received packet for unknown entity but known boss bar! Deferring LivingEntity set for {}", packet.uuid());

			this.unknownEntities.put(packet.entityId(), bossBar);
		} else {
			bossBar.sevenelements$setEntity(entity);
		}
	}

	public LerpingBossEvent setPossibleEntity(LerpingBossEvent bossBar) {
		ClassInstanceUtil.ifPresentMapped(bossBar.getId(), this.deferredEntities::remove, bossBar::sevenelements$setEntity);

		return bossBar;
	}
}
