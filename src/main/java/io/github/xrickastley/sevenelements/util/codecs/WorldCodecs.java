package io.github.xrickastley.sevenelements.util.codecs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

import java.util.Optional;
import java.util.SortedSet;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.github.xrickastley.sevenelements.util.codecs.FlatXMapOpsCodec.MappingFunction;
import io.github.xrickastley.sevenelements.util.codecs.dynamic.WorldOps;

import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;

public class WorldCodecs {
	public static final Codec<Entity> ENTITY
		= new FlatXMapOpsCodec<>(
			UUIDUtil.CODEC,
			new MappingFunction<>() {
				public <U extends Object> DataResult<Entity> to(DynamicOps<U> ops, UUID input) {
					return ops instanceof final WorldOps<?> worldOps
						? worldOps
							.getEntityByUuid(input)
							.orElse(DataResult.error(() -> "Non existent entity UUID"))
						: DataResult.error(() -> "Not a world ops");
				}

				public <U extends Object> DataResult<UUID> from(DynamicOps<U> ops, Entity input) {
					return DataResult.success(input.getUUID());
				}
			}
		);

	public static final Codec<LivingEntity> LIVING_ENTITY
		= WorldCodecs.ENTITY.comapFlatMap(
			entity -> entity instanceof final LivingEntity livingEntity
				? DataResult.success(livingEntity)
				: DataResult.error(() -> "Not a living entity"),
			Function.identity()
		);

	public static final Codec<SortedSet<LivingEntity>> LIVING_ENTITY_SET
		= Codec
			.list(LenientCodec.of(WorldCodecs.LIVING_ENTITY))
			.xmap(
				list -> list
					.stream()
					.filter(Optional::isPresent)
					.map(Optional::get)
					.collect(Collectors.toCollection(ObjectLinkedOpenHashSet::new)),
				set -> set
					.stream()
					.map(Optional::ofNullable)
					.collect(Collectors.toCollection(ObjectArrayList::new))
			);
}
