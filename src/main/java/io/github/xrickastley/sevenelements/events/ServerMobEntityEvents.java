package io.github.xrickastley.sevenelements.events;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;

public final class ServerMobEntityEvents {
	public static final Event<ServerMobEntityEvents.Spawn> SPAWN = EventFactory.createArrayBacked(Spawn.class,
		listeners -> (mob, world, context) -> {
			for (final Spawn listener : listeners) listener.onSpawn(mob, world, context);
		}
	);

	@FunctionalInterface
	public interface Spawn {
		void onSpawn(Mob mob, ServerLevel world, Spawn.Context context);

		record Context(DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData entityData) {
			public final <D extends SpawnGroupData> @Nullable D entityData(Class<D> asEntityDataClass) {
				return ClassInstanceUtil.castOrNull(this.entityData, asEntityDataClass);
			}

			public final boolean isSpawnReason(EntitySpawnReason reason) {
				return this.spawnReason == reason;
			}
		}
	}
}
