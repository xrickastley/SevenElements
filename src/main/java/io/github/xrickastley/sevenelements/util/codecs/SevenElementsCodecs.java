package io.github.xrickastley.sevenelements.util.codecs;

import com.mojang.serialization.Codec;

import java.util.List;
import java.util.Set;
import java.util.SortedSet;

import net.minecraft.world.entity.Pose;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public final class SevenElementsCodecs {
	public static final Codec<Pose> ENTITY_POSE = Codec.withAlternative(
		Codec.INT.xmap(i -> Pose.BY_ID.apply(i), Pose::id),
		EnumCodec.byConstant(Pose.class)
	);

	public static <T> Codec<Set<T>> set(Codec<T> elementCodec) {
		return Codec
			.list(elementCodec)
			.xmap(ObjectOpenHashSet::new, List::copyOf);
	}

	public static <T> Codec<SortedSet<T>> linkedSet(Codec<T> elementCodec) {
		return Codec
			.list(elementCodec)
			.xmap(ObjectLinkedOpenHashSet::new, List::copyOf);
	}
}
