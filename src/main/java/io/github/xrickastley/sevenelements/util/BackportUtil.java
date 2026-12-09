package io.github.xrickastley.sevenelements.util;

import com.mojang.serialization.Codec;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import io.github.xrickastley.sevenelements.util.codecs.backport.DispatchedMapCodec;

import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public class BackportUtil {
	public static UUID uuidFromId(Identifier id) {
		return BackportUtil.uuidFromString(id.toString());
	}

	public static UUID uuidFromString(String string) {
		return UUID.nameUUIDFromBytes(string.getBytes(StandardCharsets.UTF_8));
	}

	public static EntityAttributeModifier attributeModifier(Identifier id, double amount, Operation operation) {
		return new EntityAttributeModifier(BackportUtil.uuidFromId(id), id.toString(), amount, operation);
	}

	public static class Codecs {
		public static final Codec<Set<UUID>> UUID_LINKED_SET = Codec.list(Uuids.INT_STREAM_CODEC).xmap(LinkedHashSet::new, ArrayList::new);

	    public static <K, V> Codec<Map<K, V>> dispatchedMap(final Codec<K> keyCodec, final Function<K, Codec<? extends V>> valueCodecFunction) {
	        return new DispatchedMapCodec<>(keyCodec, valueCodecFunction);
	    }
	}
}
