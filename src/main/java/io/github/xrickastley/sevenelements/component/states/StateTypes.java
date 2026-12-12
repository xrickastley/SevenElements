package io.github.xrickastley.sevenelements.component.states;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.states.instances.FrozenState;
import io.github.xrickastley.sevenelements.component.states.instances.MoonlightPurificationState;
import io.github.xrickastley.sevenelements.component.states.instances.WildernessState;
import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;

import net.minecraft.core.Registry;
import net.minecraft.world.entity.LivingEntity;

public final class StateTypes {
	public static final StateType<FrozenState> FROZEN
		= StateType.builder(FrozenState.CODEC)
			.target(LivingEntity.class)
			.build();

	public static final StateType<MoonlightPurificationState> MOONLIGHT_PURIFICATION
		= StateType.builder(MoonlightPurificationState.CODEC)
			.target(LivingEntity.class)
			.build();

	public static final StateType<WildernessState> WILDERNESS
		= StateType.builder(WildernessState.CODEC)
			.target(LivingEntity.class)
			.build();

	public static void register() {
		register("frozen", StateTypes.FROZEN);
		register("moonlight_purification", StateTypes.MOONLIGHT_PURIFICATION);
		register("wilderness", StateTypes.WILDERNESS);
	}

	public static void register(String id, StateType<? extends BaseState<?>> stateType) {
		Registry.register(SevenElementsRegistries.STATE_TYPE, SevenElements.identifier(id), stateType);
	}
}
