package io.github.xrickastley.sevenelements.events;

import io.github.xrickastley.sevenelements.annotation.ExpectedEnvironment;
import io.github.xrickastley.sevenelements.element.ElementalApplication;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@ExpectedEnvironment(EnvType.SERVER)
public final class ElementEvents {
	/**
	 * Called when an element is applied.
	 *
	 * <p>An element is "applied" when its corresponding Elemental Application is first applied to
	 * the entity.
	 */
	public static final Event<ElementApplied> APPLIED = EventFactory.createArrayBacked(ElementApplied.class,
		listeners -> application -> {
			for (final ElementApplied listener : listeners) listener.onElementApplied(application);
		}
	);

	/**
	 * Called when an element is reapplied. Not to be confused with {@link ElementEvents#REFRESHED}.
	 *
	 * <p>An element is "reapplied" when its corresponding Elemental Application is reapplied 
	 * through the {@link ElementalApplication#reapply(double) ElementalApplication#reapply()}
	 * method.
	 */
	public static final Event<ElementReapplied> REAPPLIED = EventFactory.createArrayBacked(ElementReapplied.class,
		listeners -> application -> {
			for (final ElementReapplied listener : listeners) listener.onElementReapplied(application);
		}
	);

	/**
	 * Called when an element is refreshed. Not to be confused with {@link ElementEvents#REAPPLIED}.
	 *
	 * <p>An element is "refreshed" when its corresponding Elemental Application is replaced with a
	 * new Elemental Application.
	 */
	public static final Event<ElementRefreshed> REFRESHED = EventFactory.createArrayBacked(ElementRefreshed.class,
		listeners -> (cur, prev) -> {
			for (final ElementRefreshed listener : listeners) listener.onElementRefreshed(cur, prev);
		}
	);

	/**
	 * Called when an element is removed.
	 *
	 * <p>An element is "removed" when its corresponding Elemental Application expires or is 
	 * removed.
	 */
	public static final Event<ElementRemoved> REMOVED = EventFactory.createArrayBacked(ElementRemoved.class,
		listeners -> application -> {
			for (final ElementRemoved listener : listeners) listener.onElementRemoved(application);
		}
	);

	@FunctionalInterface
	public interface ElementApplied {
		void onElementApplied(ElementalApplication application);
	}

	@FunctionalInterface
	public interface ElementReapplied {
		/**
		 * Event signature for {@link ElementEvents#REAPPLIED}
		 *
		 * @param application The resulting elemental application <b>after</b> reapplication.
		 */
		void onElementReapplied(ElementalApplication application);
	}

	@FunctionalInterface
	public interface ElementRefreshed {
		void onElementRefreshed(ElementalApplication current, ElementalApplication previous);
	}

	@FunctionalInterface
	public interface ElementRemoved {
		void onElementRemoved(ElementalApplication application);
	}
}
