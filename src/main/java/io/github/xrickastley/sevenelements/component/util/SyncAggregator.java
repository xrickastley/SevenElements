package io.github.xrickastley.sevenelements.component.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import java.util.HashMap;
import java.util.Map;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;

public final class SyncAggregator {
	private static final Map<ComponentKey<?>, Integer> SYNC_SETTINGS = new HashMap<>();
	private static final Multimap<ComponentKey<?>, Object> SYNC_AGGREGATE = HashMultimap.create();
	private static boolean hasPerformedSync;

	/**
	 * Whether late {@link #syncFor()} calls are forced instead of aggregated to the start of the
	 * next server tick.
	 */
	public static final int FORCE_LATE_SYNCS = 1 << 0;

	private SyncAggregator() {}

	private static boolean hasFlag(ComponentKey<?> componentKey, int bitflag) {
		return (SyncAggregator.SYNC_SETTINGS.getOrDefault(componentKey, 0) & bitflag) != 0;
	}

	public static void addSyncSettings(ComponentKey<?> componentKey, int settings) {
		SyncAggregator.SYNC_SETTINGS.put(componentKey, settings);
	}

	public static void syncFor(ComponentKey<?> componentKey, Object provider) {
		if (SyncAggregator.hasPerformedSync && SyncAggregator.hasFlag(componentKey, SyncAggregator.FORCE_LATE_SYNCS))
			componentKey.sync(provider);
		else
			SyncAggregator.SYNC_AGGREGATE.put(componentKey, provider);
	}

	private static void syncAll() {
		for (Map.Entry<ComponentKey<?>, Object> entry : SyncAggregator.SYNC_AGGREGATE.entries())
			entry.getKey().sync(entry.getValue());

		SyncAggregator.SYNC_AGGREGATE.clear();
	}

	private static void onStartServerTick(MinecraftServer server) {
		SyncAggregator.hasPerformedSync = false;
		// Aggregated sync calls after hasPerformedSync is true.
		SyncAggregator.syncAll();
	}

	private static void onEndServerTick(MinecraftServer server) {
		SyncAggregator.syncAll();
		SyncAggregator.hasPerformedSync = true;
	}

	static {
		ServerTickEvents.START_SERVER_TICK.register(SyncAggregator::onStartServerTick);
		ServerTickEvents.END_SERVER_TICK.register(SyncAggregator::onEndServerTick);
	}
}
