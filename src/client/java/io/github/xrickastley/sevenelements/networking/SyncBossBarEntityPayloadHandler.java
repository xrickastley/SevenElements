package io.github.xrickastley.sevenelements.networking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.mixin.client.BossBarHudAccessor;
import io.github.xrickastley.sevenelements.networking.SevenElementsPayload.Id;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public class SyncBossBarEntityPayloadHandler implements PayloadHandler<SyncBossBarEntityS2CPayload> {
	private final Map<Integer, ClientBossBar> unknownEntities = new Int2ObjectOpenHashMap<>();
	private final Map<UUID, LivingEntity> deferredEntities = new HashMap<>();

	@ApiStatus.Internal
	public void onClientWorldEntityLoad(Entity entity, ClientWorld clientWorld) {
		if (!this.unknownEntities.containsKey(entity.getId()))
			return;

		final ClientBossBar bossBar = this.unknownEntities.remove(entity.getId());

		if (entity instanceof final LivingEntity livingEntity)
			bossBar.sevenelements$setEntity(livingEntity);
	}

	@Override
	public Id<SyncBossBarEntityS2CPayload> getPayloadId() {
		return SyncBossBarEntityS2CPayload.ID;
	}

	@Override
	public void receive(SyncBossBarEntityS2CPayload packet, ClientPlayerEntity player, PacketSender sender) {
		final MinecraftClient client = MinecraftClient.getInstance();
		final Map<UUID, ClientBossBar> bossBarMap = ((BossBarHudAccessor) client.inGameHud.getBossBarHud())
			.getBossBars();

		final @Nullable ClientBossBar bossBar = bossBarMap.get(packet.uuid());
		final @Nullable LivingEntity entity = packet.hasEntity()
			? ClassInstanceUtil.castOrNull(client.world.getEntityById(packet.entityId()), LivingEntity.class)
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

	public ClientBossBar setPossibleEntity(ClientBossBar bossBar) {
		ClassInstanceUtil.ifPresentMapped(bossBar.getUuid(), this.deferredEntities::remove, bossBar::sevenelements$setEntity);

		return bossBar;
	}
}
