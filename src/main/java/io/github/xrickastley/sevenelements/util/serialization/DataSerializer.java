package io.github.xrickastley.sevenelements.util.serialization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.slf4j.Logger;

import io.github.xrickastley.sevenelements.SevenElements;
import io.github.xrickastley.sevenelements.util.ClassInstanceUtil;
import io.github.xrickastley.sevenelements.util.DataHelper;
import io.github.xrickastley.sevenelements.util.serialization.parser.DynamicParser;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps.RegistryInfo;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

/**
 * An abstraction over reading and writing values to and from various serialization formats.
 * Should be used in place of {@link DataHelper}.
 *
 * @param <T> The serialization format abstracted over.
 */
public final class DataSerializer<T> {
	/**
	 * A registry info getter instance for static registries.
	 *
	 * <p>Use this along with {@link OpsContext#REGISTRY_INFO} to apply a dynamic ops instance that can
	 * serialize and deserialize entries of static registries.
	 */
	public static final RegistryInfoLookup STATIC_REGISTRY_LOOKUP = new StaticRegistryInfoGetter();

	private static final Logger LOGGER = SevenElements.sublogger();

	private final List<OpsContext<?>.ContextedCreator> contextedCreators = new ArrayList<>();
	private final T data;
	private final DynamicOps<T> ops;
	private final DynamicParser<T> parser;

	public DataSerializer(final T data, final SerializationContext<T> context) {
		this(data, context.ops, context.parser);
	}

	public DataSerializer(final T data, final DynamicOps<T> ops, final DynamicParser<T> parser) {
		this.data = data;
		this.ops = ops;
		this.parser = parser;
	}

	/**
	 * Adds an {@link OpsContext} to be merged with the {@link DynamicOps} used in this
	 * {@code DataSerializer}.
	 *
	 * @param <C> The type required by the {@code OpsContext}.
	 *
	 * @param opsContext The {@code OpsContext} to be merged with the {@link DynamicOps}.
	 * @param context The context required by the {@code OpsContext}.
	 * @return This object.
	 */
	public <C> DataSerializer<T> addOpsContext(final OpsContext<C> opsContext, final C context) {
		this.contextedCreators.add(opsContext.contexted(context));

		return this;
	}

	/**
	 * {@return a readable view of the data stored in this data serializer}
	 */
	public SerializerReadView<T> reader() {
		return new SerializerReadView<>(this.data, this.createAppliedOps(), this.parser);
	}

	/**
	 * {@return a writable view of the data stored in this data serializer}
	 */
	public SerializerWriteView<T> writer() {
		return new SerializerWriteView<>(this.data, this.createAppliedOps(), this.parser);
	}

	private DynamicOps<T> createAppliedOps() {
		DynamicOps<T> ops = this.ops;

		for (final OpsContext<?>.ContextedCreator creator : this.contextedCreators)
			ops = creator.create(ops);

		return ops;
	}

	public static final class SerializerReadView<T> implements DataReadView {
		private final T data;
		private final DynamicOps<T> ops;
		private final DynamicParser<T> parser;

		private SerializerReadView(T data, DynamicOps<T> ops, DynamicParser<T> parser) {
			this.data = data;
			this.ops = ops;
			this.parser = parser;
		}

		private <A> Optional<A> baseGet(String key, Codec<A> codec) {
			return codec
				.parse(this.ops, this.get(key))
				.resultOrPartial(LOGGER::error);
		}

		@Override
		public boolean contains(String key) {
			return this.parser.contains(this.data, this.ops.createString(key));
		}

		public T get(String key) {
			return this.ops.get(this.data, key).getOrThrow();
		}

		@Override
		public <A> A get(String key, Codec<A> codec) {
			return this
				.baseGet(key, codec)
				.orElseThrow(() -> new DataException("Expected valid value for required field: " + key));
		}

		@Override
		public <A> Optional<A> getOptional(String key, Codec<A> codec) {
			return this.contains(key)
				? this.baseGet(key, codec)
				: Optional.empty();
		}

		@Override
		public ListView<DataReadView> getList(String key) {
			return ListView.ofStream(
				() -> this.ops
					.getStream(this.ops.createString(key))
					.resultOrPartial(LOGGER::error)
					.orElseGet(Stream::empty)
					.map(e -> new SerializerReadView<>(e, this.ops, this.parser))
			);
		}

		@Override
		public <A> ListView<A> getTypedList(String key, Codec<A> codec) {
			return ListView.ofStream(
				() -> this.ops
					.getStream(this.ops.createString(key))
					.resultOrPartial(LOGGER::error)
					.orElseGet(Stream::empty)
					.map(e ->
						codec
							.parse(this.ops, e)
							.resultOrPartial(LOGGER::error)
							.orElseThrow()
					)
			);
		}

		@Override
		public SerializerReadView<T> getObject(String key) {
			return new SerializerReadView<T>(this.get(key), this.ops, this.parser);
		}
	}

	public static final class SerializerWriteView<T> implements DataWriteView {
		private final T data;
		private final DynamicOps<T> ops;
		private final DynamicParser<T> parser;

		private SerializerWriteView(T data, DynamicOps<T> ops, DynamicParser<T> parser) {
			this.data = data;
			this.ops = ops;
			this.parser = parser;
		}

		public <A> void put(String key, T value) {
			this.parser.set(this.data, this.ops.createString(key), value);
		}

		@Override
		public <A> void put(String key, A value, Codec<A> codec) {
			this.put(
				key,
				codec
					.encodeStart(this.ops, value)
					.resultOrPartial(LOGGER::error)
					.orElseThrow()
			);
		}

		@Override
		public <A> void putOptional(String key, Optional<A> value, Codec<A> codec) {
			value.ifPresent(v -> this.put(key, v, codec));
		}

		@Override
		public ListView createList(String key) {
			final T list = this.ops.emptyList();

			this.put(key, list);

			return DataWriteView.ListView.create(list, this.ops, this.parser, SerializerWriteView::new);
		}

		@Override
		public <A> TypedListView<A> createTypedList(String key, Codec<A> codec) {
			final T list = this.ops.emptyList();

			this.put(key, list);

			return DataWriteView.TypedListView.create(list, codec, this.ops, this.parser, SerializerWriteView::new);
		}

		@Override
		public SerializerWriteView<T> createObject(String key) {
			final T object = this.ops.emptyMap();

			this.parser.set(this.data, this.ops.createString(key), object);

			return new SerializerWriteView<T>(object, this.ops, this.parser);
		}

		@Override
		public void remove(String key) {
			this.parser.remove(this.data, this.ops.createString(key));
		}
	}

	private static final class StaticRegistryInfoGetter implements RegistryOps.RegistryInfoLookup {
		private final Map<ResourceKey<? extends Registry<?>>, Optional<? extends RegistryOps.RegistryInfo<?>>> cache = new HashMap<>();

		@Override
		@SuppressWarnings("unchecked")
		public <T> Optional<RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> registryRef) {
			return (Optional<RegistryInfo<T>>) cache.computeIfAbsent(
				registryRef,
				ref -> Optional
					.ofNullable((Registry<T>) BuiltInRegistries.REGISTRY.getValue(ClassInstanceUtil.castOrNull(ref, ResourceKey.class)))
					.map(registry -> new RegistryInfo<T>(registry, BuiltInRegistries.acquireBootstrapRegistrationLookup(registry), registry.registryLifecycle()))
			);
		}
	}
}
