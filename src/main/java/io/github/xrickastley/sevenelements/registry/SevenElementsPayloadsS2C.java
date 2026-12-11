package io.github.xrickastley.sevenelements.registry;

import io.github.xrickastley.sevenelements.networking.FinishElementalInfusionS2CPayload;
import io.github.xrickastley.sevenelements.networking.ShowElectroChargeS2CPayload;
import io.github.xrickastley.sevenelements.networking.ShowElementalDamageS2CPayload;
import io.github.xrickastley.sevenelements.networking.ShowElementalReactionS2CPayload;
import io.github.xrickastley.sevenelements.networking.SyncBossBarEntityS2CPayload;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class SevenElementsPayloadsS2C {
	public static void register() {
		register(ShowElectroChargeS2CPayload.ID, ShowElectroChargeS2CPayload.CODEC);
		register(ShowElementalDamageS2CPayload.ID, ShowElementalDamageS2CPayload.CODEC);
		register(ShowElementalReactionS2CPayload.ID, ShowElementalReactionS2CPayload.CODEC);
		register(SyncBossBarEntityS2CPayload.ID, SyncBossBarEntityS2CPayload.CODEC);
		register(FinishElementalInfusionS2CPayload.ID, FinishElementalInfusionS2CPayload.CODEC);
	}

	public static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> id, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
		PayloadTypeRegistry.clientboundPlay().register(id, codec);
	}
}
