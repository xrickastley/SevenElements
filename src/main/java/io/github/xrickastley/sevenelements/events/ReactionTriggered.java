package io.github.xrickastley.sevenelements.events;

import io.github.xrickastley.sevenelements.annotation.ExpectedEnvironment;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@ExpectedEnvironment(EnvType.SERVER)
@FunctionalInterface
public interface ReactionTriggered {
	public static Event<ReactionTriggered> EVENT = EventFactory.createArrayBacked(ReactionTriggered.class,
		listeners -> context -> {
			for (final ReactionTriggered listener : listeners) listener.onReactionTriggered(context);
		}
	);

	public void onReactionTriggered(ReactionTriggerContext context);
}
