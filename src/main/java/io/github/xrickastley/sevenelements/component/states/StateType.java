package io.github.xrickastley.sevenelements.component.states;

import com.mojang.serialization.Codec;

import org.jetbrains.annotations.Nullable;

import io.github.xrickastley.sevenelements.registry.SevenElementsRegistries;

import net.minecraft.entity.Entity;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.rule.GameRules;

public class StateType<T extends BaseState<? extends Entity>> {
	public static final Codec<RegistryEntry<StateType<? extends BaseState<?>>>> REGISTRY_CODEC
		 = SevenElementsRegistries.STATE_TYPE.getEntryCodec();

	public static final Codec<StateType<? extends BaseState<?>>> NON_ENTRY_REGISTRY_CODEC
		 = StateType.REGISTRY_CODEC.xmap(RegistryEntry::value, StateType::getEntry);

	private final Codec<T> entryCodec;
	private final Class<? extends Entity> target;
	private final CopyPersistence<T> copyPersistence;
	private final RegistryEntry<StateType<? extends BaseState<?>>> entry;

	@SuppressWarnings("unchecked")
	private StateType(StateType.Builder<? extends Entity, T> builder) {
		this.entryCodec = builder.entryCodec;
		this.target = builder.target;
		this.copyPersistence = (CopyPersistence<T>) builder.copyPersistence;
		this.entry = SevenElementsRegistries.STATE_TYPE.createEntry(this);
	}

	public static <E extends Entity, T extends BaseState<E>> StateType.Builder<E, T> builder(Codec<T> entryCodec) {
		return new StateType.Builder<>(entryCodec);
	}

	public Identifier getId() {
		return SevenElementsRegistries.STATE_TYPE.getId(this);
	}

	public Codec<T> getCodec() {
		return this.entryCodec;
	}

	public CopyPersistence<T> getCopyPersistence() {
		return this.copyPersistence;
	}

	public RegistryEntry<StateType<? extends BaseState<?>>> getEntry() {
		return entry;
	}

	public boolean canApplyTo(Entity target) {
		return this.target.isInstance(target);
	}

	public static final class Builder<E extends Entity, T extends BaseState<E>> {
		private final Codec<T> entryCodec;
		private Class<? extends E> target;
		private CopyPersistence<? super T> copyPersistence = CopyPersistence.IF_ALIVE;

		private Builder(Codec<T> entryCodec) {
			this.entryCodec = entryCodec;
		}

		public Builder<E, T> target(Class<? extends E> target) {
			this.target = target;

			return this;
		}

		public Builder<E, T> persistence(CopyPersistence<? super T> copyPersistence) {
			this.copyPersistence = copyPersistence;

			return this;
		}

		public StateType<T> build() {
			if (this.target == null)
				throw new IllegalStateException("You must supply the target class via Builder#target()!");

			return new StateType<>(this);
		}
	}

	public interface CopyPersistence<T extends BaseState<? extends Entity>> {
		/**
		 * Always copy a state, regardless of reason.
		 */
		public static final CopyPersistence<BaseState<?>> ALWAYS = (original, context) -> CopyResult.silent(original);

		/**
		 * Copy a state if the <b>player</b> is the <i>same character</i> alive prior to copying.
		 *
		 * <p>This copy persistence is effectively the same as {@link CopyPersistence#ALWAYS}
		 * unless other mods (that modify the entire player) are installed.
		 */
		public static final CopyPersistence<BaseState<?>> SAME_CHARACTER = (original, context) -> context.wasAlive() && !context.wasConverted() ? CopyResult.silent(original) : CopyResult.update();

		/**
		 * Copy a state if the <b>player</b> was alive prior to copying (e.g. moving between dimensions).
		 *
		 * <p>This copy persistence is the default option.
		 *
		 * @see {@link CopyPersistence#IF_ALIVE_OR_CONVERSION} to also consider mob conversions.
		 */
		public static final CopyPersistence<BaseState<?>> IF_ALIVE = (original, context) -> context.wasAlive() && !context.wasConverted() ? CopyResult.silent(original) : CopyResult.update();

		/**
		 * Copy a state if the <b>entity</b> was alive prior to copying (e.g. moving between dimensions, mob conversion).
		 */
		public static final CopyPersistence<BaseState<?>> IF_ALIVE_OR_CONVERSION = (original, context) -> context.wasAlive() && context.wasConverted() ? CopyResult.update(original) : CopyResult.update();

		/**
		 * Copy a state if {@link GameRules#KEEP_INVENTORY} is {@code true} or when a converted mob should keep its equipment.
		 */
		public static final CopyPersistence<BaseState<?>> KEEP_INVENTORY = (original, context) -> context.shouldKeepInventory() ? CopyResult.update(original) : CopyResult.update();

		/**
		 * Never copy states at all.
		 */
		public static final CopyPersistence<BaseState<?>> NEVER = (original, context) -> CopyResult.update();



		/**
		 * Copies data from one state to another as part of a player copy or mob conversion.
		 * @param original The original state to copy from.
		 * @param context The context of this state.
		 * @return A {@link CopyResult}.
		 */
		public CopyResult<T> attemptCopy(T original, CopyPersistence.Context context);

		/**
		 * The context for a player copy or mob conversion.
		 * @param wrapperLookup The registry wrapper.
		 * @param wasAlive Whether the player was alive prior to copying (e.g. moving between dimensions).
		 * @param wasConverted Whether the entity was alive prior to copying (e.g. mob conversion).
		 * @param shouldKeepInventory Whether {@link GameRules#KEEP_INVENTORY} is {@code true} or the converted mob should keep its equipment.
		 * @param isSameCharacter Whether the player was <i>the same character</i>. Will never be {@code true} unless other mods (that modify the player) are installed.
		 */
		public record Context(RegistryWrapper.WrapperLookup wrapperLookup, boolean wasAlive, boolean wasConverted, boolean shouldKeepInventory, boolean isSameCharacter) {}

		public class CopyResult<T extends BaseState<?>> {
			private final @Nullable T state;
			private final boolean doUpdate;

			private CopyResult(@Nullable T state, boolean update) {
				this.state = state;
				this.doUpdate = update;
			}

			public static CopyResult<BaseState<?>> update() {
				return new CopyResult<>(null, true);
			}

			public static <T extends BaseState<?>> CopyResult<T> update(T state) {
				return new CopyResult<>(state, true);
			}

			public static CopyResult<BaseState<?>> silent() {
				return new CopyResult<>(null, false);
			}

			public static <T extends BaseState<?>> CopyResult<T> silent(T state) {
				return new CopyResult<>(state, false);
			}

			public boolean hasSetState() {
				return this.state != null;
			}

			public @Nullable T getState() {
				return this.state;
			}

			public boolean shouldUpdate() {
				return this.doUpdate;
			}
		}
	}
}
