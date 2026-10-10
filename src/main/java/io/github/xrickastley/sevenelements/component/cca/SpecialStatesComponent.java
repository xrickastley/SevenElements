package io.github.xrickastley.sevenelements.component.cca;

import java.util.Iterator;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ClientTickingComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;
import org.ladysnake.cca.api.v3.entity.RespawnableComponent;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.states.BaseState;
import io.github.xrickastley.sevenelements.component.states.StateType;

public sealed interface SpecialStatesComponent 
	extends Iterable<BaseState<?>>, AutoSyncedComponent, ClientTickingComponent, ServerTickingComponent, RespawnableComponent<SpecialStatesComponentImpl>
	permits SpecialStatesComponentImpl
{
	public static final ComponentKey<SpecialStatesComponent> KEY = ComponentRegistry.getOrCreate(SevenElements.identifier("special_states"), SpecialStatesComponent.class);

	public <T extends BaseState<?>> boolean contains(StateType<T> type);

	public <T extends BaseState<?>> @Nullable T get(StateType<T> type);

	public <T extends BaseState<?>> @Nullable T getOrDefault(StateType<T> type, T fallback);

	public <T extends BaseState<?>, R> R mapPresentState(StateType<T> type, Function<T, R> mapper, R fallback);

	public <T extends BaseState<?>> SpecialStatesComponent set(StateType<T> type, @Nullable T component);

	public Set<StateType<? extends BaseState<?>>> getTypes();

	public Iterator<BaseState<?>> iterator();

	public Stream<BaseState<?>> stream();

	default int size() {
		return this.getTypes().size();
	}

	default boolean isEmpty() {
		return this.size() == 0;
	}
}
