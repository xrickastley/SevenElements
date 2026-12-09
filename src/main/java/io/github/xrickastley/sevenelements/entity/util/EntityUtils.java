package io.github.xrickastley.sevenelements.entity.util;

import java.util.Set;
import java.util.SortedSet;
import java.util.UUID;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.mixin.WorldAccessor;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;

public final class EntityUtils {
	public static @Nullable UUID getUuidFromEntity(Entity entity) {
		return ClassInstanceUtil.mapOrNull(entity, Entity::getUuid);
	}

	public static @Nullable Entity getEntityFromUuid(World world, UUID uuid) {
		return ((WorldAccessor) world).invokeGetEntityLookup().get(uuid);
	}

	public static <T extends Entity> @Nullable T getEntityFromUuid(World world, UUID uuid, Class<T> instanceOf) {
		return ClassInstanceUtil.castOrNull(EntityUtils.getEntityFromUuid(world, uuid), instanceOf);
	}

	public static SortedSet<Entity> toEntitySet(World world, Set<UUID> uuids) {
		return EntityUtils.toEntitySet(world, uuids, Entity.class);
	}

	public static <T extends Entity> SortedSet<T> toEntitySet(World world, Set<UUID> uuids, Class<T> instanceOf) {
		return uuids
			.stream()
			.<T>mapMulti((e, consumer) -> ClassInstanceUtil.ifInstanceOf(EntityUtils.getEntityFromUuid(world, e), instanceOf, consumer))
			.collect(Collectors.toCollection(ObjectLinkedOpenHashSet::new));
	}

	public static SortedSet<UUID> toUuidSet(Set<? extends Entity> uuids) {
		return uuids
			.stream()
			.map(Entity::getUuid)
			.collect(Collectors.toCollection(ObjectLinkedOpenHashSet::new));
	}
}
