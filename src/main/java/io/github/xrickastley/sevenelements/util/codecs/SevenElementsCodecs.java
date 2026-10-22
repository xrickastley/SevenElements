package io.github.xrickastley.sevenelements.util.codecs;

import com.mojang.serialization.Codec;

import net.minecraft.entity.EntityPose;

public final class SevenElementsCodecs {
	public static final Codec<EntityPose> ENTITY_POSE = Codec.withAlternative(
		Codec.INT.xmap(i -> EntityPose.INDEX_TO_VALUE.apply(i), EntityPose::getIndex),
		EnumCodec.byConstant(EntityPose.class)
	);
}
