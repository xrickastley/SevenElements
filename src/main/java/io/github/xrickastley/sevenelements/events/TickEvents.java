package io.github.xrickastley.sevenelements.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.level.Level;

public class TickEvents {
	/**
	 * Called at the start of the world tick.
	 *
	 * <p>This event is called on both the client and server side.
	 */
	public static final Event<StartWorldTick> START_WORLD_TICK = EventFactory.createArrayBacked(StartWorldTick.class,
		listeners -> world -> {
			for (final StartWorldTick listener : listeners) listener.onStartTick(world);
		}
	);

	/**
	 * Called at the end of the world tick.
	 *
	 * <p>This event is called on both the client and server side.
	 */
	public static final Event<EndWorldTick> END_WORLD_TICK = EventFactory.createArrayBacked(EndWorldTick.class,
		listeners -> world -> {
			for (final EndWorldTick listener : listeners) listener.onEndTick(world);
		}
	);

	@FunctionalInterface
	public interface StartWorldTick {
		void onStartTick(Level world);
	}

	@FunctionalInterface
	public interface EndWorldTick {
		void onEndTick(Level world);
	}
}
