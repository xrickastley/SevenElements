package io.github.xrickastley.sevenelements.component.cca;

import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import org.ladysnake.cca.internal.entity.SwitchablePlayerEntity;
import org.slf4j.Logger;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.component.states.BaseState;
import io.github.xrickastley.sevenelements.component.states.StateType.CopyPersistence.CopyResult;
import io.github.xrickastley.sevenelements.component.states.StateType.CopyPersistence;
import io.github.xrickastley.sevenelements.component.states.StateType;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.conversion.EntityConversionContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;

import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

public final class SpecialStatesComponentImpl implements SpecialStatesComponent {
	public static final Identifier EVENT_PHASE = SevenElements.identifier("component-copy/special_states");
	private static final Logger LOGGER = SevenElements.sublogger();
	private static final Codec<Map<StateType<? extends BaseState<?>>, BaseState<?>>> CODEC
		= Codec.dispatchedMap(StateType.NON_ENTRY_REGISTRY_CODEC, StateType::getCodec);

	private final Reference2ObjectMap<StateType<? extends BaseState<?>>, BaseState<?>> states = new Reference2ObjectOpenHashMap<>();
	private final Entity owner;
	private int prevHash;

	public SpecialStatesComponentImpl(Entity owner) {
		this.owner = owner;
	}

	private static void onPlayerCopy(ServerPlayerEntity oldEntity, ServerPlayerEntity newEntity, boolean wasAlive) {
		SpecialStatesComponentImpl.onEntityCopy(oldEntity, newEntity, wasAlive, false, newEntity.getServerWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY), !((SwitchablePlayerEntity) oldEntity).cca$isSwitchingCharacter());
	}

	private static void onMobConversion(LivingEntity oldEntity, LivingEntity newEntity, EntityConversionContext conversionContext) {
		SpecialStatesComponentImpl.onEntityCopy(oldEntity, newEntity, true, true, conversionContext.keepEquipment(), true);
	}

	private static void onEntityCopy(LivingEntity oldEntity, LivingEntity newEntity, boolean wasAlive, boolean wasConverted, boolean keepInventory, boolean sameCharacter) {
		final SpecialStatesComponent oldStates = oldEntity.sevenelements$getSpecialStates();
		final SpecialStatesComponentImpl newStates = (SpecialStatesComponentImpl) newEntity.sevenelements$getSpecialStates();

		for (final StateType<? extends BaseState<?>> type : oldStates.getTypes()) {
			final CopyResult<? extends BaseState<?>> result = type.getCopyPersistence().attemptCopy(
				ClassInstanceUtil.cast(oldStates.get(type)),
				new CopyPersistence.Context(oldEntity.getRegistryManager(), wasAlive, wasConverted, keepInventory, sameCharacter)
			);

			if (result.shouldUpdate())
				oldStates.get(type).onRemove(ClassInstanceUtil.cast(oldEntity));

			if (result.hasSetState())
				newStates.states.put(type, result.getState());

			if (result.shouldUpdate() && result.hasSetState())
				newStates.get(type).onSet(ClassInstanceUtil.cast(newEntity));
		}
	}

	@Override
	public <T extends BaseState<?>> boolean contains(StateType<T> type) {
		return this.states.containsKey(type);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BaseState<?>> @Nullable T get(StateType<T> type) {
		return (T) this.states.get(type);
	}

	@Override
	public <T extends BaseState<?>> @Nullable T getOrDefault(StateType<T> type, T fallback) {
		final T object = this.get(type);

		return object != null ? object : fallback;
	}

	@Override
	public <T extends BaseState<?>, R> R mapPresentState(StateType<T> type, Function<T, R> mapper, R fallback) {
		return ClassInstanceUtil.compute(this.get(type), mapper, fallback);
	}

	@Override
	public <T extends BaseState<?>> SpecialStatesComponent set(StateType<T> type, @Nullable T state) {
		if (type.canApplyTo(this.owner)) {
			if (state != null) {
				this.states.put(type, state);
				state.onSet(ClassInstanceUtil.cast(this.owner));
			} else {
				final BaseState<?> setState = this.states.remove(type);
				if (setState != null) setState.onRemove(ClassInstanceUtil.cast(this.owner));
			}
		}

		return this;
	}

	@Override
	public Set<StateType<? extends BaseState<?>>> getTypes() {
		return Set.copyOf(this.states.keySet());
	}

	@Override
	public Iterator<BaseState<?>> iterator() {
		return Iterators.transform(this.getTypes().iterator(), type -> Objects.requireNonNull(this.get(type)));
	}

	@Override
	public Spliterator<BaseState<?>> spliterator() {
		return Spliterators.spliterator(this.iterator(), this.size(), Spliterator.SIZED | Spliterator.NONNULL);
	}

	@Override
	public Stream<BaseState<?>> stream() {
		return StreamSupport.stream(this.spliterator(), false);
	}

	@Override
	public void readFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
		final Optional<Map<StateType<? extends BaseState<?>>, BaseState<?>>> optional = SpecialStatesComponentImpl.CODEC
			.parse(registryLookup.getOps(NbtOps.INSTANCE), tag)
			.resultOrPartial(LOGGER::error);

		if (optional.isEmpty())
			return;

		this.states.clear();
		this.states.putAll(optional.get());
	}

	@Override
	public void writeToNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
		final Optional<NbtCompound> optional = SpecialStatesComponentImpl.CODEC
			.encodeStart(registryLookup.getOps(NbtOps.INSTANCE), this.states)
			.resultOrPartial(LOGGER::error)
			.map(nbt -> ClassInstanceUtil.castOrNull(nbt, NbtCompound.class));

		if (optional.isEmpty())
			return;

		final NbtCompound nbt = optional.get();
		final Set<String> keysToRemove = Sets.difference(nbt.getKeys(), tag.getKeys());

		keysToRemove.forEach(tag::remove);

		for (final String key : nbt.getKeys())
			tag.put(key, nbt.get(key));
	}

	@Override
	public void clientTick() {
		new ArrayList<>(this.states.values())
			.forEach(state -> state.clientTick(ClassInstanceUtil.cast(this.owner)));
	}

	@Override
	public void serverTick() {
		new ArrayList<>(this.states.values())
			.forEach(state -> state.serverTick(ClassInstanceUtil.cast(this.owner)));

		if (prevHash != this.states.hashCode())
			SpecialStatesComponent.KEY.sync(this.owner);

		this.prevHash = this.states.hashCode();
	}

	@Override
	public boolean shouldCopyForRespawn(boolean lossless, boolean keepInventory, boolean sameCharacter) {
		return false;
	}

	static {
		ServerPlayerEvents.COPY_FROM.register(SpecialStatesComponentImpl.EVENT_PHASE, SpecialStatesComponentImpl::onPlayerCopy);
		ServerLivingEntityEvents.MOB_CONVERSION.register(SpecialStatesComponentImpl.EVENT_PHASE, SpecialStatesComponentImpl::onMobConversion);

		ServerPlayerEvents.COPY_FROM.addPhaseOrdering(RespawnCopyStrategy.EVENT_PHASE, SpecialStatesComponentImpl.EVENT_PHASE);
		ServerLivingEntityEvents.MOB_CONVERSION.addPhaseOrdering(RespawnCopyStrategy.EVENT_PHASE, SpecialStatesComponentImpl.EVENT_PHASE);
	}
}
