package io.github.xrickastley.sevenelements.util.codecs.dynamic;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import io.github.xrickastley.sevenelements.mixin.LevelAccessor;

import net.minecraft.resources.DelegatingOps;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class WorldOps<T> extends DelegatingOps<T> {
	private final Level world;

	private WorldOps(DynamicOps<T> delegate, Level world) {
		super(delegate);
		this.world = world;
	}

	public static <T> WorldOps<T> of(DynamicOps<T> delegate, Level world) {
		return new WorldOps<>(delegate, world);
	}

	@SuppressWarnings("unchecked")
	public <U> WorldOps<U> withDelegate(DynamicOps<U> delegate) {
		return delegate == this.delegate
			? (WorldOps<U>) this
			: new WorldOps<>(delegate, this.world);
	}

	public Optional<DataResult<Entity>> getEntityByUuid(UUID entityUuid) {
		return Optional
			.ofNullable(((LevelAccessor) this.world).invokeGetEntities().get(entityUuid))
			.map(DataResult::success)
			.or(() -> Optional.of(DataResult.error(() -> "Unknown entity UUID: " + entityUuid)));
	}

	public boolean equals(Object o) {
		if (this == o) {
			return true;
		} else if (o != null && this.getClass() == o.getClass()) {
			final WorldOps<?> worldOps = (WorldOps<?>) o;
			return this.delegate.equals(worldOps.delegate) && this.world.equals(worldOps.world);
		} else {
			return false;
		}
	}

	public int hashCode() {
		return Objects.hash(this.delegate, this.world);
	}
}
