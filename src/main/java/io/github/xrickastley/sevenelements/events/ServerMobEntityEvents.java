package io.github.xrickastley.sevenelements.events;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.LocalDifficulty;

public final class ServerMobEntityEvents {
	public static final Event<ServerMobEntityEvents.Spawn> SPAWN = EventFactory.createArrayBacked(Spawn.class,
		listeners -> (mob, world, context) -> {
			for (final Spawn listener : listeners) listener.onSpawn(mob, world, context);
		}
	);

	@FunctionalInterface
	public interface Spawn {
		void onSpawn(MobEntity mob, ServerWorld world, Spawn.Context context);

		record Context(LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
			public final <D extends EntityData> @Nullable D entityData(Class<D> asEntityDataClass) {
				return ClassInstanceUtil.castOrNull(this.entityData, asEntityDataClass);
			}

			public final boolean isSpawnReason(SpawnReason reason) {
				return this.spawnReason == reason;
			}
		}
	}
}
