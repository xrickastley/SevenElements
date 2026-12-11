package io.github.xrickastley.sevenelements.networking;

import io.github.xrickastley.sevenelements.SevenElements;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record ShowElementalDamageS2CPayload(Vec3 pos, float amount, boolean crit, Style style) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ShowElementalDamageS2CPayload> ID = new CustomPacketPayload.Type<>(
		SevenElements.identifier("s2c/show_elemental_damage")
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, ShowElementalDamageS2CPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.fromCodec(Vec3.CODEC), ShowElementalDamageS2CPayload::pos,
		ByteBufCodecs.FLOAT, ShowElementalDamageS2CPayload::amount,
		ByteBufCodecs.BOOL, ShowElementalDamageS2CPayload::crit,
		ByteBufCodecs.fromCodec(Style.Serializer.CODEC), ShowElementalDamageS2CPayload::style,
		ShowElementalDamageS2CPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return ID;
	}
}
